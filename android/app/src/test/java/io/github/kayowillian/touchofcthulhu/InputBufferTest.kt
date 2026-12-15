// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import java.io.IOException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class InputBufferTest {
    private var now = 0L
    private val input = InputBuffer { now }
    private val neutral = PadState()
    private val flying = PadState(lx = -32000, buttons = 1)
    private val attacking = flying.copy(rx = 30000, ry = 8000, buttons = 3)

    @Test fun aimAndUsePreservesHysteresisAtBothBoundaries() {
        assertFalse(useActive(10.5f, true))
        assertTrue(useActive(10.51f, true))
        assertFalse(useActive(13.99f, false))
        assertTrue(useActive(14f, false))
        assertFalse(useActive(0f, true))
    }

    @Test fun transmitLoopSendsQueuedTapThenThreeNeutralsOnStop() {
        input.publish(attacking)
        input.publish(flying)
        val sent = mutableListOf<PadState>()
        input.transmitWhile({ sent.size < 2 }) { sent.add(it) }
        assertEquals(listOf(attacking, flying, neutral, neutral, neutral), sent)
    }

    @Test fun sendFailureStillAttemptsEveryReleaseAndPropagatesOriginalError() {
        input.publish(attacking)
        val sent = mutableListOf<PadState>()
        val failure = assertThrows(IOException::class.java) {
            input.transmitWhile({ true }) {
                sent.add(it)
                if (sent.size <= 2) throw IOException("send " + sent.size)
            }
        }
        assertEquals("send 1", failure.message)
        assertEquals(listOf(attacking, neutral, neutral, neutral), sent)
    }

    @Test fun preservesPressAndReleaseBetweenSenderReads() {
        for (mask in listOf(1, 2, 4)) {
            val pressed = PadState(buttons = mask)
            assertTrue(input.publish(pressed))
            assertTrue(input.publish(neutral))
            assertEquals(pressed, input.next())
            assertTrue(input.hasPending())
            assertEquals(neutral, input.next())
            assertFalse(input.hasPending())
        }
    }

    @Test fun combiningControlsKeepsAimAndDoesNotReleaseHeldJump() {
        val frames = listOf(flying, attacking, attacking.copy(buttons = 7), attacking, flying)
        frames.forEach { assertTrue(input.publish(it)) }
        frames.forEach { assertEquals(it, input.next()) }
        assertEquals(flying, input.next())
    }

    @Test fun motionDoesNotFillTheQueueOrReplayOldAxes() {
        repeat(2000) { assertTrue(input.publish(attacking.copy(rx = it))) }
        assertEquals(attacking.copy(rx = 1999), input.next())
        assertFalse(input.hasPending())
        input.publish(attacking)
        assertFalse(input.hasPending())
        assertEquals(attacking, input.next())
    }

    @Test fun stationaryHoldSurvivesWithUiHeartbeat() {
        input.publish(attacking)
        assertEquals(attacking, input.next())
        repeat(1000) {
            now += InputBuffer.HEARTBEAT_MS
            assertTrue(input.heartbeat())
            assertEquals(attacking, input.next())
        }
    }

    @Test fun senderNeutralizesStalledUiUntilPointerReset() {
        input.publish(attacking)
        assertEquals(attacking, input.next())
        now = InputBuffer.UI_TIMEOUT_MS - 1
        assertEquals(attacking, input.next())
        now++
        assertEquals(neutral, input.next())
        assertFalse(input.heartbeat())
        assertFalse(input.publish(attacking))
        assertEquals(neutral, input.next())
        input.reset()
        assertTrue(input.publish(flying))
        assertEquals(neutral, input.next())
        assertEquals(flying, input.next())
    }

    @Test fun lateHeartbeatCannotHideStallWhenBothThreadsWerePaused() {
        input.publish(flying)
        input.next()
        now += 2000
        assertFalse(input.heartbeat())
        assertEquals(neutral, input.next())
    }

    @Test fun staleQueuedTapIsDiscardedEvenIfUiIsResponsive() {
        input.publish(attacking)
        input.publish(flying)
        now = InputBuffer.MAX_AGE_MS - 1
        assertTrue(input.heartbeat())
        now++
        assertEquals(neutral, input.next())
        assertFalse(input.hasPending())
        assertFalse(input.publish(flying))
    }

    @Test fun overflowFailsNeutralInsteadOfLosingOnlyTheRelease() {
        repeat(InputBuffer.MAX_TRANSITIONS) {
            assertTrue(input.publish(if (it % 2 == 0) attacking else flying))
        }
        assertFalse(input.publish(neutral))
        assertEquals(neutral, input.next())
        assertFalse(input.hasPending())
        assertFalse(input.heartbeat())
    }

    @Test fun cancellationPreemptsQueuedPressAndImmediateNewGesture() {
        input.publish(flying)
        input.next()
        input.publish(attacking)
        input.publish(flying)
        input.reset()
        input.reset()
        input.publish(PadState(buttons = 4))
        assertEquals(neutral, input.next())
        assertEquals(PadState(buttons = 4), input.next())
        assertFalse(input.hasPending())
    }

    @Test fun matchesSharedManualPacketAndOverwritesReusedBuffer() {
        val hex = checkNotNull(javaClass.getResource("/manual-state.hex")).readText().trim()
        val expected = hex.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val buffer = ByteBuffer.allocate(PACKET_SIZE).order(ByteOrder.LITTLE_ENDIAN)
        encode(buffer, ByteArray(16) { it.toByte() }, -1, PadState(-32768, 32767, -1, 0x1234, 7))
        assertEquals(30, buffer.position())
        assertArrayEquals(expected, buffer.array())
        encode(buffer, ByteArray(16), 0, neutral)
        assertArrayEquals(ByteArray(30), buffer.array())
    }
}
