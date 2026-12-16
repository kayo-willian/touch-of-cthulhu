// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import kotlin.math.abs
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
                    val dx = abs(x - other.x)
                    val dy = abs(y - other.y)
                    val separated = when {
                        control.square && other.square -> dx > radius + other.radius || dy > radius + other.radius
                        control.square || other.square -> {
                            val square = if (control.square) control else other
                            val circle = if (control.square) other else control
                            hypot(maxOf(0f, dx - square.radius), maxOf(0f, dy - square.radius)) > circle.radius
                        }
                        else -> hypot(dx, dy) > radius + other.radius
                    }
                    assertTrue("${control.action} overlaps ${other.action} at width $width", separated)
                }
                assertEquals(listOf(control), layout.controls.filter { it.contains(x, y) })
            }
            assertFalse(layout.controls.any { it.contains(layout.centerX, 180f) })
        }
    }

    @Test fun pairedSlotsAndSymmetricZoom() {
        val layout = PadLayout(1170, 540, false)
        val slots = layout.controls.filter { it.slot != 0 }.sortedWith(compareBy({ it.y }, { it.x }))
        assertEquals((10 downTo 1).toList(), slots.map { it.slot })
        assertEquals(2, slots.map { it.x }.distinct().size)
        assertEquals(5, slots.map { it.y }.distinct().size)
        val out = layout.controls.single { it.action == Action.ZOOM_OUT }
        val zoomIn = layout.controls.single { it.action == Action.ZOOM_IN }
        assertEquals(385.5f, out.x * layout.scale)
        assertEquals(825f, zoomIn.x * layout.scale)
        assertEquals(out.y, zoomIn.y)
        assertEquals(502.5f, out.y * layout.scale)
    }

    @Test fun hiddenBarsRestoreAnchorsWhileCutoutStillReservesSpace() {
        val visible = PadLayout(1170, 540, false, 36, 42, 67, 0)
        val hidden = PadLayout(1170, 540, false, 36, 0, 0, 0)
        fun PadLayout.pixelX(action: Action) = offsetX + scale * controls.single { it.action == action }.x
        fun PadLayout.pixelY(action: Action) = offsetY + scale * controls.single { it.action == action }.y
        assertEquals(937f, visible.pixelX(Action.AIM), 1f)
        assertEquals(64f, visible.pixelY(Action.BAG), 1f)
        assertEquals(990f, hidden.pixelX(Action.AIM), 0.1f)
        assertEquals(25f, hidden.pixelY(Action.BAG), 0.5f)
        assertEquals(221f, hidden.pixelX(Action.MOVE), 0.5f)
        for (layout in listOf(visible, hidden)) {
            for (control in layout.controls) {
                val screenX = layout.offsetX + control.x * layout.scale
                val screenY = layout.offsetY + control.y * layout.scale
                val x = (screenX - layout.offsetX) / layout.scale
                val y = (screenY - layout.offsetY) / layout.scale
                assertEquals(control, layout.hit(x, y))
            }
        }
    }

    @Test fun sticksCaptureFullTravelOnlyInUnclaimedSpace() {
        val layout = PadLayout(1170, 540, false)
        for (stick in layout.controls.take(2)) {
            assertEquals(stick, layout.hit(stick.x, stick.y - 70))
            assertEquals(stick, layout.hit(stick.x, stick.y + 70))
            assertEquals(null, layout.hit(stick.x, stick.y - 71))
        }
        val aim = layout.controls.single { it.action == Action.AIM }
        assertEquals(Action.USE, layout.hit(aim.x - 70, aim.y)?.action)
        assertEquals(Action.MOUNT, layout.hit(aim.x + 70, aim.y)?.action)
    }

    @Test fun referenceControlCentersMatchTouchActions() {
        val layout = PadLayout(1170, 540, false)
        fun hit(x: Int, y: Int) = layout.controls.single {
            it.contains(x / layout.scale, y / layout.scale)
        }
        assertEquals(Action.INTERACT, hit(115, 361).action)
        assertEquals(Action.AIM_MODE, hit(124, 502).action)
        assertEquals(Action.CURSOR, hit(1090, 502).action)
        assertEquals(Action.BAG, hit(63, 25).action)
        assertEquals(Action.MINIMAP, hit(1106, 29).action)
        assertEquals(Action.MAP, hit(1145, 29).action)
        for (row in 0..4) {
            assertEquals(10 - 2 * row, hit(112, 25 + 50 * row).slot)
            assertEquals(9 - 2 * row, hit(162, 25 + 50 * row).slot)
        }
    }

    @Test fun circularTargetsAcceptTheirEdgeButNotTheCorners() {
        val layout = PadLayout(2340, 1080, false)
        for (control in layout.controls) {
            val (x, y, radius) = control
            assertTrue(control.contains(x + radius, y))
            assertEquals(control.square, control.contains(x + radius, y + radius))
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
