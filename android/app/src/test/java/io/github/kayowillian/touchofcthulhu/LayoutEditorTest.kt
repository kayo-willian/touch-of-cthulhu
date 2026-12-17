// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import org.junit.Assert.*
import org.junit.Test

class LayoutEditorTest {
    private val phone = PadLayout(2340, 1080, false, left = 75, mouse = true)

    @Test fun a34CutoutAndHiddenBarsKeepReferenceCenters() {
        val centers = listOf(221 to 434, 990 to 434, 1096 to 361, 63 to 25)
        for ((index, center) in centers.withIndex()) {
            val c = phone.controls[index]
            assertEquals(center.first * 2f, phone.offsetX + c.x * phone.scale, 1.1f)
            assertEquals(center.second * 2f, phone.offsetY + c.y * phone.scale, 1.1f)
            assertEquals(c, phone.hit(phone.logicalX(center.first * 2f), phone.logicalY(center.second * 2f)))
        }
        for (layout in listOf(phone, phone.copy(left = 0, right = 75), phone.copy(width = 1600))) {
            assertTrue(layout.conflicts(false).isEmpty())
            assertTrue(layout.conflicts(true).isEmpty())
        }
    }

    @Test fun relativePlacementRoundTripsAndLimitsSizeAndPosition() {
        val jump = phone.controls[2]
        val draft = phone.change(jump, false, phone.centerX, 120f, 1.4f)
        val stored = draft.positions.mapValues { Placement.decode(it.value.encode())!! }
        val restored = phone.copy(width = 1850, positions = stored)
        val moved = restored.controls[2]
        assertEquals(restored.centerX, moved.x, 0.001f)
        assertEquals(120f, moved.y, 0.001f)
        assertEquals(moved, restored.hit(moved.x + 28, moved.y))
        assertFalse(moved.contains(moved.x + 30, moved.y))
        assertFalse(moved.contains(jump.x, jump.y))
        assertEquals(jump, draft.copy(positions = emptyMap()).controls[2])
        val edge = phone.change(jump, false, -100f, 500f, 10f).controls[2]
        assertEquals(1.6f, edge.size)
        assertEquals(edge.radius, edge.x)
        assertEquals(360f - edge.radius, edge.y)
        for (value in listOf("NaN,1,1", "1,2,1", "1,1,-1", "0,0", "0,0,Infinity", "")) {
            assertNull(Placement.decode(value))
        }
    }

    @Test fun slotsAndSettingsCannotHideOneAnother() {
        val slot = phone.controls.last()
        val draft = phone.change(slot, false, phone.gear.x, phone.gear.y, 1f)
        assertEquals(phone, draft)
        assertEquals(phone.controls.dropLast(1), draft.controls.dropLast(1))
        val stacked = phone.change(slot, false, phone.controls[2].x, phone.controls[2].y, 1f)
        assertEquals(2, stacked.conflicts(false).size)
    }

    @Test fun saveAndResetAreLocalToTheVisiblePanel() {
        val fight = phone.change(phone.controls[2], false, phone.centerX, 28f, 1f)
        val mouse = fight.change(phone.navigationControls[1], true, 60f, 140f, 1f)
        val restored = phone.restored(mouse.positions)
        assertEquals(phone.controls, restored.controls)
        assertEquals(mouse.navigationControls, restored.navigationControls)
        val reset = restored.resetPanel(true)
        assertEquals(phone.navigationControls, reset.navigationControls)
        assertEquals(fight.positions, reset.mergePanel(mouse.positions, true))
        assertEquals(restored.positions, mouse.resetPanel(false).positions)
    }

    @Test fun resizedStickScalesFlightAndAxisTravel() {
        val layout = phone.change(phone.controls.first(), false, 240f, 130f, 1.5f)
        val stick = layout.controls.first()
        val input = PadInput()
        input.down(layout, 1, stick.x, stick.y - 31 * stick.size)
        assertTrue(input.flying)
        input.move(1, stick.x + 35 * stick.size, stick.y)
        assertEquals(0.5f, input.state().lx / 32767f, 1f / 32767f)
        input.release(1)
        assertEquals(PadState(), input.state())
    }

    @Test fun customizedMouseControlsSwitchAndTrackWithinTheirNewBounds() {
        val input = PadInput(true)
        val mode = phone.change(phone.mode, false, 300f, 110f, 1.2f)
        val mouse = mode.change(mode.navigationControls.last(), true, 165f, 28f, 0.8f)
        val layout = mouse.change(mouse.navigationControls.first(), true, 400f, 180f, 0.7f)
        assertTrue(layout.conflicts(false).isEmpty())
        assertTrue(layout.conflicts(true).isEmpty())
        input.down(layout, 0, 300f, 110f)
        assertTrue(input.navigation)
        val pad = layout.navigationControls.first()
        input.down(layout, 1, pad.x + pad.halfWidth + 1, pad.y)
        input.move(1, pad.x, pad.y)
        assertEquals(PadState(), input.state())
        input.down(layout, 2, pad.x, pad.y)
        input.move(2, pad.x + 2, pad.y - 2)
        assertEquals(PadState(mouseX = 6, mouseY = -6), input.state())
        input.down(layout, 3, 165f, 28f)
        assertFalse(input.navigation)
        assertEquals(PadState(), input.state())
    }

    @Test fun menuAndEditorDiscardHeldButtonsClicksAndQueuedEdges() {
        val input = PadInput(true)
        val queue = InputBuffer { 0L }
        val click = phone.navigationControls.single { it.action == Action.LEFT_CLICK }
        val layout = phone.change(click, true, 60f, 130f, 0.8f)
        for (mouse in listOf(false, true)) {
            if (mouse) input.down(layout, 1, layout.mode.x, layout.mode.y)
            val target = if (mouse) layout.navigationControls[1] else layout.controls[2]
            input.down(layout, 2, target.x, target.y)
            assertNotEquals(PadState(), input.state())
            assertTrue(queue.publish(input.state()))
            for (screen in PadInput.Screen.entries.drop(1)) {
                input.switchTo(screen)
                queue.reset()
                input.down(layout, 3, target.x, target.y)
                input.move(2, 300f, 100f)
                assertEquals(PadState(), input.state())
                assertEquals(PadState(), queue.next())
                assertEquals(PadState(), queue.next())
            }
            input.switchTo(PadInput.Screen.PLAY)
            assertEquals(mouse, input.navigation)
            input.move(2, target.x, target.y)
            assertEquals(PadState(), input.state())
            input.down(layout, 4, target.x, target.y)
            assertNotEquals(PadState(), input.state())
            input.reset()
        }
    }
}
