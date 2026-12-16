// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import kotlin.math.hypot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PadLayoutTest {
    @Test fun controlsStayInsideSafeAreaAndApart() {
        for (width in listOf(960, 1440, 1920, 2340, 2800)) {
            val layout = PadLayout(width, 1080, false, 94, 36, 22, 60)
            val (move, aim, jump, bag) = layout.controls
            assertTrue(jump.x > aim.x && jump.y < aim.y)
            assertTrue(bag.x < move.x && bag.y < move.y)
            for ((index, control) in layout.controls.withIndex()) {
                val (x, y, radius) = control
                assertTrue(layout.offsetX + (x - radius) * layout.scale >= 94)
                assertTrue(layout.offsetX + (x + radius) * layout.scale <= width - 22)
                assertTrue(layout.offsetY + (y - radius) * layout.scale >= 36)
                assertTrue(layout.offsetY + (y + radius) * layout.scale <= 1020)
                for (other in layout.controls.take(index)) {
                    assertTrue(hypot(x - other.x, y - other.y) > radius + other.radius)
                }
                assertEquals(listOf(control), layout.controls.filter { it.contains(x, y) })
            }
            assertFalse(layout.controls.any { it.contains(layout.centerX, 180f) })
        }
    }

    @Test fun circularTargetsAcceptTheirEdgeButNotTheCorners() {
        val layout = PadLayout(2340, 1080, false)
        for (control in layout.controls) {
            val (x, y, radius) = control
            assertTrue(control.contains(x + radius, y))
            assertEquals(control.slot != 0, control.contains(x + radius, y + radius))
        }
    }

    @Test fun wideScreensKeepThumbAnchorsAndTravelRelativeToHeight() {
        val layout = PadLayout(2340, 1080, false)
        val wider = PadLayout(2800, 1080, false)
        assertEquals(3f, layout.scale)
        assertEquals(layout.scale, wider.scale)
        assertEquals(layout.controls[0], wider.controls[0])
        assertEquals(460f, (wider.controls[1].x - layout.controls[1].x) * layout.scale, 0.001f)
        assertEquals(390f, layout.centerX)
    }

    @Test fun classicKeepsOriginalLetterboxAndTouchTargets() {
        val layout = PadLayout(2560, 1080, true)
        assertEquals(3f, layout.scale)
        assertEquals(80f, layout.offsetX)
        assertEquals(0f, layout.offsetY)
        assertEquals(listOf(
            Control(145f, 230f, 105f, Action.MOVE), Control(655f, 230f, 105f, Action.AIM),
            Control(545f, 95f, 44f, Action.JUMP), Control(755f, 95f, 44f, Action.BAG)
        ), layout.controls)
    }

    @Test fun noUsableSpaceDisablesTouch() {
        assertEquals(0f, PadLayout(100, 100, false, 70, 0, 70, 0).scale)
        assertEquals(0f, PadLayout(0, 0, false).scale)
    }
}
