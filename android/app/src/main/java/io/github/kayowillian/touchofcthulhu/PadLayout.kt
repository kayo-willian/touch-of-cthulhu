// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import kotlin.math.abs
import kotlin.math.hypot

// Only actions with a mask contribute to the wire button field.
internal enum class Action(val mask: Int = 0) {
    MOVE, AIM, JUMP(1), USE(2), BAG(4), MOUNT(8), INTERACT(16), LOCK(32),
    CURSOR(64), SELECT(128), MAP(256), MINIMAP(512), GRAPPLE(1024),
    HEAL(2048), MANA(4096), BUFF(8192), ZOOM_IN(16384), ZOOM_OUT(32768),
    AIM_MODE, SLOT, LEFT_CLICK, RIGHT_CLICK, TOUCHPAD, MODE
}

internal data class Control(
    val x: Float, val y: Float, val radius: Float, val action: Action, val slot: Int = 0
) {
    val square get() = action == Action.MODE || action == Action.SLOT || action == Action.MAP || action == Action.MINIMAP ||
        action == Action.ZOOM_IN || action == Action.ZOOM_OUT

    fun contains(px: Float, py: Float): Boolean = if (!square) {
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
    val extended: Boolean = !classic
) {
    private val safeWidth = (width - left - right).coerceAtLeast(0)
    private val safeHeight = (height - top - bottom).coerceAtLeast(0)
    private val minWidth = if (classic) 800f else if (extended) 550f else 500f
    val scale = minOf(safeWidth / minWidth, safeHeight / 360f)
    val centerX = if (classic || scale == 0f) 400f else safeWidth / scale / 2
    val offsetX = left + safeWidth / 2f - centerX * scale
    val offsetY = top + (safeHeight - 360 * scale) / 2

    val mode = Control(centerX, 28f, 26f, Action.MODE)
    val clicks = listOf(Control(70f, 204f, 40f, Action.LEFT_CLICK), Control(70f, 302f, 40f, Action.RIGHT_CLICK))

    // Buttons own their full targets. In the gaps, allow a stick to start
    // anywhere within its travel, including at full deflection.
    fun hit(x: Float, y: Float): Control? {
        controls.firstOrNull { it.contains(x, y) }?.let { return it }
        if (classic) return null
        return controls.firstOrNull {
            (it.action == Action.MOVE || it.action == Action.AIM) && hypot(x - it.x, y - it.y) <= 70f
        }
    }

    val controls = if (classic) listOf(
        Control(145f, 230f, 105f, Action.MOVE), Control(655f, 230f, 105f, Action.AIM),
        Control(545f, 95f, 44f, Action.JUMP), Control(755f, 95f, 44f, Action.BAG)
    ) else buildList {
        val end = 2 * centerX
        // Count the left cutout towards the reference's extra thumb margin.
        val margin = if (scale > 0) (27f - left / scale).coerceAtLeast(0f) else 0f
        val move = 120f + margin
        val aim = end - 120f
        add(Control(move, 289f, 57f, Action.MOVE))
        add(Control(aim, 289f, 57f, Action.AIM))
        add(Control(aim + 71f, 241f, 21f, Action.JUMP))
        add(Control(margin + 15f, 16.5f, 15f, Action.BAG))
        if (!extended) return@buildList

        add(Control(move - 71f, 241f, 21f, Action.INTERACT))
        add(Control(move - 79f, 293f, 18f, Action.SELECT))
        add(Control(move - 65f, 335f, 18f, Action.AIM_MODE))
        add(Control(move + 71f, 241f, 21f, Action.HEAL))
        add(Control(move + 80f, 293f, 18f, Action.MANA))
        add(Control(move + 66f, 335f, 18f, Action.BUFF))

        add(Control(aim - 71f, 241f, 21f, Action.GRAPPLE))
        add(Control(aim - 79f, 293f, 18f, Action.USE))
        add(Control(aim - 65f, 335f, 18f, Action.LOCK))
        add(Control(aim + 80f, 293f, 18f, Action.MOUNT))
        add(Control(aim + 66f, 335f, 18f, Action.CURSOR))

        add(Control(move + 110f, 335f, 16f, Action.ZOOM_OUT))
        add(Control(aim - 110f, 335f, 16f, Action.ZOOM_IN))
        add(Control(end - 43f, 19.5f, 13f, Action.MINIMAP))
        add(Control(end - 16.5f, 19.5f, 13f, Action.MAP))
        repeat(10) {
            val x = margin + if (it % 2 == 0) 81f else 48f
            add(Control(x, 149.5f - (it / 2) * 33f, 16f, Action.SLOT, it + 1))
        }
    }
}
