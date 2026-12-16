// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import org.junit.Assert.*
import org.junit.Test

class PadInputTest {
    private val layout = PadLayout(2340, 1080, false)
    private val input = PadInput()
    private val aim = layout.controls.single { it.action == Action.AIM }

    private fun press(action: Action, id: Int) {
        val c = layout.controls.single { it.action == action }
        input.down(layout, id, c.x, c.y)
    }

    @Test fun slotsHaveOneOwnerAndPreserveBriefTaps() {
        val buffer = InputBuffer { 0L }
        val slots = layout.controls.filter { it.slot != 0 }
        assertEquals((1..10).toList(), slots.map { it.slot })

        for (c in slots) {
            input.down(layout, 7, c.x, c.y)
            input.down(layout, 9, slots.last().x, slots.last().y)
            input.release(9)
            assertTrue(buffer.publish(input.state()))
            input.release(7)
            assertTrue(buffer.publish(input.state()))
            assertEquals(c.slot, input.selectedSlot)
        }
        for (i in 1..10) {
            assertEquals(PadState(slot = i), buffer.next())
            assertEquals(PadState(), buffer.next())
        }
    }

    @Test fun aimModeAndIndependentUseShareTriggerSafely() {
        press(Action.AIM, 0)
        input.move(0, aim.x + 14, aim.y)
        assertEquals(2, input.state().buttons)
        press(Action.USE, 1)
        input.release(1)
        assertEquals(2, input.state().buttons)
        press(Action.AIM_MODE, 2)
        input.move(2, aim.x, aim.y)
        input.release(2)
        assertTrue(input.aimOnly)
        input.move(0, aim.x - 100, aim.y)
        assertEquals(PadState(rx = -32767), input.state())
        press(Action.USE, 1)
        input.release(0)
        assertEquals(PadState(buttons = 2), input.state())
        input.release(1)
        press(Action.AIM_MODE, 2)
        assertFalse(input.aimOnly)
        assertEquals(PadState(), input.state())
    }

    @Test fun slotAndHeldActionsAreNeutralAfterCancellationOrStall() {
        var now = 0L
        val buffer = InputBuffer { now }
        val slot = layout.controls.last()
        input.down(layout, 4, slot.x, slot.y)
        press(Action.GRAPPLE, 5)
        press(Action.JUMP, 6)
        val held = PadState(buttons = 1025, slot = 10)
        assertEquals(held, input.state())
        assertTrue(buffer.publish(held))
        assertEquals(held, buffer.next())
        repeat(10) {
            now += InputBuffer.HEARTBEAT_MS
            assertTrue(buffer.heartbeat())
            assertEquals(held, buffer.next())
        }
        now += InputBuffer.UI_TIMEOUT_MS
        assertEquals(PadState(), buffer.next())
        assertFalse(buffer.publish(held))
        input.reset()
        assertEquals(0, input.selectedSlot)
        buffer.reset()
        assertEquals(PadState(), input.state())
        assertEquals(PadState(), buffer.next())
    }

    @Test fun everyDigitalControlAndReset() {
        val actions = listOf(Action.JUMP, Action.USE, Action.BAG, Action.MOUNT, Action.INTERACT,
            Action.LOCK, Action.CURSOR, Action.SELECT, Action.MAP, Action.MINIMAP, Action.GRAPPLE,
            Action.HEAL, Action.MANA, Action.BUFF, Action.ZOOM_IN, Action.ZOOM_OUT)
        for ((i, action) in actions.withIndex()) {
            press(action, i)
            assertEquals((1 shl (i + 1)) - 1, input.state().buttons)
        }
        input.reset()
        assertEquals(PadState(), input.state())
        assertTrue(input.held.isEmpty())
    }

    @Test fun oppositeAxesAndStationaryHoldSurviveOtherPointers() {
        val move = layout.controls.first()
        press(Action.MOVE, 8)
        press(Action.AIM, 3)
        input.move(8, move.x - 70, move.y)
        input.move(3, aim.x + 70, aim.y)
        press(Action.JUMP, 2)
        press(Action.HEAL, 6)
        press(Action.JUMP, 5)
        input.release(5)
        input.release(6)
        assertEquals(PadState(lx = -32767, rx = 32767, buttons = 3), input.state())
        input.reset()
        input.move(8, 133f, 200f)
        assertEquals(PadState(), input.state())
    }

    @Test fun jumpFromChevronsAllowsTwoThumbFlightAndIndependentRelease() {
        val move = layout.controls.first()
        input.down(layout, 1, move.x, move.y - 20)
        assertFalse(input.flying)
        input.move(1, move.x, move.y - 31)
        assertFalse(input.flying)
        input.release(1)
        input.down(layout, 1, move.x, move.y - 31)
        input.move(1, move.x - 70, move.y)
        press(Action.AIM, 2)
        input.move(2, aim.x + 70, aim.y)
        assertEquals(PadState(lx = -32767, rx = 32767, buttons = 3), input.state())
        press(Action.JUMP, 3)
        input.release(1)
        assertEquals(PadState(rx = 32767, buttons = 3), input.state())
        input.release(3)
        assertEquals(PadState(rx = 32767, buttons = 2), input.state())
        input.down(layout, 1, move.x, move.y - 31)
        input.reset()
        assertFalse(input.flying)
        assertEquals(PadState(), input.state())
    }

    @Test fun legacyAndClassicExposeOnlyOriginalActions() {
        for (classic in listOf(false, true)) {
            val base = PadLayout(2340, 1080, classic, extended = false)
            assertEquals(listOf(Action.MOVE, Action.AIM, Action.JUMP, Action.BAG),
                base.controls.map { it.action })
            if (!classic) assertEquals(base.controls, layout.controls.take(4))
        }
    }
}
