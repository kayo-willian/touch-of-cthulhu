// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import kotlin.math.abs
import kotlin.math.hypot

// Only actions with a mask contribute to the wire button field.
internal enum class Action(val mask: Int = 0) {
    MOVE, AIM, JUMP(1), USE(2), BAG(4), MOUNT(8), INTERACT(16), LOCK(32),
    CURSOR(64), SELECT(128), MAP(256), MINIMAP(512), GRAPPLE(1024),
    HEAL(2048), MANA(4096), BUFF(8192), ZOOM_IN(16384), ZOOM_OUT(32768),
    AIM_MODE, SLOT
}

internal data class Control(
    val x: Float, val y: Float, val radius: Float, val action: Action, val slot: Int = 0
) {
    fun contains(px: Float, py: Float): Boolean = if (slot == 0) {
        hypot(px - x, py - y) <= radius
    } else {
        abs(px - x) <= radius && abs(py - y) <= radius
    }
}

// One coordinate system for drawing and touch. Keep 360 units of height and
// the existing 70-unit stick travel. Only narrow windows need vertical margins.
internal data class PadLayout(
    private val width: Int, private val height: Int, private val classic: Boolean,
    private val left: Int = 0, private val top: Int = 0,
    private val right: Int = 0, private val bottom: Int = 0,
    private val extended: Boolean = !classic
) {
    private val safeWidth = (width - left - right).coerceAtLeast(0)
    private val safeHeight = (height - top - bottom).coerceAtLeast(0)
    private val minWidth = if (classic) 800f else if (extended) 540f else 500f
    val scale = minOf(safeWidth / minWidth, safeHeight / 360f)
    val centerX = if (classic || scale == 0f) 400f else safeWidth / scale / 2
    val offsetX = left + safeWidth / 2f - centerX * scale
    val offsetY = top + (safeHeight - 360 * scale) / 2

    val controls = if (classic) listOf(
        Control(145f, 230f, 105f, Action.MOVE), Control(655f, 230f, 105f, Action.AIM),
        Control(545f, 95f, 44f, Action.JUMP), Control(755f, 95f, 44f, Action.BAG)
    ) else buildList {
        val end = 2 * centerX
        add(Control(133f, 265f, 70f, Action.MOVE))
        add(Control(end - 133f, 265f, 70f, Action.AIM))
        add(Control(end - 39f, 197f, 31f, Action.JUMP))
        add(Control(39f, 39f, 30f, Action.BAG))
        if (!extended) return@buildList

        add(Control(39f, 197f, 26f, Action.AIM_MODE))
        add(Control(33f, 264f, 24f, Action.SELECT))
        add(Control(52f, 326f, 24f, Action.CURSOR))
        add(Control(213f, 197f, 25f, Action.HEAL))
        add(Control(234f, 264f, 24f, Action.MANA))
        add(Control(214f, 326f, 24f, Action.BUFF))

        add(Control(end - 213f, 197f, 26f, Action.GRAPPLE))
        add(Control(end - 234f, 264f, 26f, Action.USE))
        add(Control(end - 214f, 326f, 24f, Action.LOCK))
        add(Control(end - 33f, 264f, 24f, Action.MOUNT))
        add(Control(end - 52f, 326f, 24f, Action.INTERACT))

        add(Control(end - 207f, 39f, 24f, Action.ZOOM_OUT))
        add(Control(end - 153f, 39f, 24f, Action.ZOOM_IN))
        add(Control(end - 93f, 39f, 24f, Action.MINIMAP))
        add(Control(end - 39f, 39f, 24f, Action.MAP))
        repeat(10) {
            add(Control(94f + it / 5 * 39, 23f + it % 5 * 38, 18f, Action.SLOT, it + 1))
        }
    }
}
