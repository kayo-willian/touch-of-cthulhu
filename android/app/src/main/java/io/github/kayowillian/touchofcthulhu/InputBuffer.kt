// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.ArrayDeque
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit

internal data class PadState(
    val lx: Int = 0, val ly: Int = 0, val rx: Int = 0, val ry: Int = 0,
    val buttons: Int = 0, val slot: Int = 0
)

// Hysteresis relative to 70 units of nominal right stick travel.
internal fun useActive(distance: Float, wasActive: Boolean): Boolean =
    if (wasActive) distance > 10.5f else distance >= 14f

internal const val PACKET_SIZE = 30

internal fun encode(buffer: ByteBuffer, token: ByteArray, sequence: Int, state: PadState) {
    require(state.buttons in 0..7 && state.slot == 0)
    buffer.clear()
    buffer.order(ByteOrder.BIG_ENDIAN)
    buffer.put(token)
    buffer.putInt(sequence)
    buffer.putShort(state.lx.toShort())
    buffer.putShort(state.ly.toShort())
    buffer.putShort(state.rx.toShort())
    buffer.putShort(state.ry.toShort())
    buffer.putShort(state.buttons.toShort())
}

// One UI producer and one UDP consumer. No lock is held during socket I/O.
internal class InputBuffer(private val nowMs: () -> Long) {
    companion object {
        const val HEARTBEAT_MS = 32L
        const val UI_TIMEOUT_MS = 150L
        const val MAX_TRANSITIONS = 32
        const val MAX_AGE_MS = 100L
    }

    private data class Transition(val state: PadState, val time: Long)

    private val wake = Semaphore(0)
    private val neutral = PadState()
    private val pending = ArrayDeque<Transition>()
    private var latest = neutral
    private var lastHeartbeat = nowMs()
    private var resetRequired = false
    private var neutralPending = false

    private fun notifySender() {
        if (wake.availablePermits() == 0) wake.release()
    }

    private fun invalidate() {
        pending.clear()
        latest = neutral
        neutralPending = true
        resetRequired = true
        notifySender()
    }

    // Check on both threads, including before a late heartbeat can hide a stall.
    private fun healthy(now: Long): Boolean {
        if (resetRequired) return false
        if (now - lastHeartbeat >= UI_TIMEOUT_MS ||
            (pending.isNotEmpty() && now - pending.first.time >= MAX_AGE_MS)
        ) {
            invalidate()
            return false
        }
        return true
    }

    @Synchronized
    fun heartbeat(): Boolean {
        val now = nowMs()
        if (!healthy(now)) return false
        lastHeartbeat = now
        return true
    }

    @Synchronized
    fun publish(state: PadState): Boolean {
        val now = nowMs()
        if (!healthy(now)) return false
        if (state.buttons != latest.buttons || state.slot != latest.slot) {
            if (pending.size == MAX_TRANSITIONS) {
                invalidate()
                return false
            }
            pending.addLast(Transition(state, now))
        }
        latest = state
        notifySender()
        return true
    }

    // Called only after discarding UI pointer ownership, or on session stop.
    // Cancellation must precede even an immediately following fresh gesture.
    @Synchronized
    fun reset() {
        invalidate()
        lastHeartbeat = nowMs()
        resetRequired = false
    }

    @Synchronized
    fun next(): PadState {
        healthy(nowMs())
        if (neutralPending) {
            neutralPending = false
            return neutral
        }
        val edge = pending.pollFirst() ?: return latest
        // Keep the associated aim for a completed press. For the current
        // digital state, use the freshest axes instead of replaying motion.
        return if (pending.isEmpty()) latest else edge.state
    }

    @Synchronized
    fun hasPending(): Boolean = neutralPending || pending.isNotEmpty()

    fun transmitWhile(running: () -> Boolean, send: (PadState) -> Unit) {
        try {
            while (running()) {
                wake.drainPermits()
                send(next())
                if (!hasPending()) wake.tryAcquire(8, TimeUnit.MILLISECONDS)
            }
        } finally {
            // A transient socket error must not skip the remaining attempts.
            repeat(3) {
                try {
                    send(neutral)
                } catch (_: IOException) {
                    // Persistent loss leaves the receiver watchdog as fallback.
                }
            }
        }
    }
}
