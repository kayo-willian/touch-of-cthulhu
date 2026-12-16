// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import java.nio.ByteBuffer
import org.junit.Assert.*
import org.junit.Test

class MouseTest {
    private val layout = PadLayout(2340, 1080, false)
    private val input = PadInput(true)
    private fun toggle() = input.down(layout, 7, layout.centerX, 28f)

    @Test fun manualToggleAndBagStayIndependent() {
        val old = PadInput()
        old.down(layout, 1, layout.centerX, 28f)
        assertFalse(old.navigation)
        toggle()
        assertEquals(PadState(), input.state())
        val bag = layout.controls.single { it.action == Action.BAG }
        input.down(layout, 1, bag.x, bag.y)
        input.down(layout, 2, 70f, 204f)
        assertEquals(PadState(buttons = Action.BAG.mask), input.state())
        input.release(1)
        assertTrue(input.navigation)
        input.down(layout, 3, 70f, 302f)
        input.down(layout, 4, bag.x, bag.y)
        assertEquals(PadState(mouse = 2), input.state())
    }

    @Test fun shutdownReleasesClickWithoutReversingMotion() {
        val queue = InputBuffer { 0L }
        val press = PadState(mouseX = -9, mouse = 1)
        queue.publish(press)
        val sent = mutableListOf<PadState>()
        queue.transmitWhile({ sent.isEmpty() }, { 1L }) { sent.add(it) }
        assertEquals(listOf(press) + List(3) { PadState(mouseX = -9) }, sent)
    }

    @Test fun sharedPacketAndModeBoundaries() {
        val key = ByteArray(32) { it.toByte() }
        val encoder = PINEncoder(key, true, true)
        val buffer = ByteBuffer.allocate(encoder.packetSize)
        val state = PadState(mouseX = -17, mouseY = 42, mouse = 3)
        encoder.encode(buffer, 0x0102030405060708L, state)
        val expected = checkNotNull(javaClass.getResource("/mouse-state.hex")).readText().trim()
        assertEquals(expected, buffer.array().joinToString("") { "%02x".format(it.toInt() and 255) })
        for (bad in listOf(state.copy(mouse = 4), state.copy(buttons = 1), state.copy(rx = 1))) {
            assertThrows(IllegalArgumentException::class.java) { encoder.encode(buffer, 1, bad) }
        }
        val old = PINEncoder(key, true)
        assertThrows(IllegalArgumentException::class.java) {
            old.encode(ByteBuffer.allocate(old.packetSize), 1, state)
        }
    }

    @Test fun dragRepositionAndIndependentButtons() {
        val aim = layout.controls[1]
        input.down(layout, 4, aim.x + 35, aim.y)
        assertTrue(input.using)
        toggle()
        input.move(4, 500f, 200f)
        assertEquals(PadState(), input.state())
        input.down(layout, 1, 70f, 204f)
        input.down(layout, 2, 420f, 150f)
        input.move(2, 421f, 148f)
        assertEquals(PadState(mouse = 1, mouseX = 3, mouseY = -6), input.state())
        input.release(2)
        input.down(layout, 2, 250f, 200f)
        input.down(layout, 3, 70f, 302f)
        assertEquals(PadState(mouse = 3), input.state())
        input.release(1)
        assertEquals(PadState(mouse = 2), input.state())
        toggle()
        input.move(2, 200f, 230f)
        assertEquals(PadState(), input.state())
        assertFalse(input.navigation)
    }

    @Test fun fractionalTravelAndCancellation() {
        toggle()
        input.down(layout, 0, 400f, 200f)
        var total = 0
        for (i in 1..100) {
            input.move(0, 400f + i / 10f, 200f)
            total += input.state().mouseX
        }
        assertEquals(30, total)
        input.down(layout, 1, 70f, 204f)
        input.move(0, 430f, 220f)
        input.reset()
        assertEquals(PadState(), input.state())
    }

    @Test fun clickAckAndTimeoutPreserveOnlyTransmittedMotion() {
        var now = 0L
        val queue = InputBuffer { now }
        val press = PadState(mouseX = 5, mouse = 1)
        queue.publish(press)
        queue.publish(PadState(mouseX = 4))
        assertEquals(press, queue.next(1, 0))
        assertEquals(press, queue.next(2, 0))
        assertEquals(PadState(mouseX = 9), queue.next(3, 1))
        assertEquals(PadState(mouseX = 9), queue.next(4, 3))
        queue.publish(press)
        queue.publish(press)
        assertEquals(PadState(mouseX = 14, mouse = 1), queue.next(5, 3))
        now = InputBuffer.MAX_AGE_MS
        assertEquals(PadState(mouseX = 14), queue.next(6, 3))
        queue.reset()
        assertEquals(PadState(mouseX = 14), queue.next())
        assertEquals(PadState(), InputBuffer { now }.next())
    }
}
