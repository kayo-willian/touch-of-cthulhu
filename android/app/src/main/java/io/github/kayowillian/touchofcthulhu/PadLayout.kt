// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import kotlin.math.hypot

internal data class Control(val x: Float, val y: Float, val radius: Float)

// One coordinate system for drawing and touch. Keep 360 units of height and
// the existing 70-unit stick travel. Only narrow windows need vertical margins.
internal data class PadLayout(
    private val width: Int, private val height: Int, private val classic: Boolean,
    private val left: Int = 0, private val top: Int = 0,
    private val right: Int = 0, private val bottom: Int = 0
) {
    private val safeWidth = (width - left - right).coerceAtLeast(0)
    private val safeHeight = (height - top - bottom).coerceAtLeast(0)
    val scale = minOf(safeWidth / (if (classic) 800f else 500f), safeHeight / 360f)
    val centerX = if (classic || scale == 0f) 400f else safeWidth / scale / 2
    val offsetX = left + safeWidth / 2f - centerX * scale
    val offsetY = top + (safeHeight - 360 * scale) / 2

    // Order matches PadView roles: MOVE, AIM + USE, JUMP, BAG.
    val controls = if (classic) listOf(
        Control(145f, 230f, 105f), Control(655f, 230f, 105f),
        Control(545f, 95f, 44f), Control(755f, 95f, 44f)
    ) else listOf(
        Control(133f, 265f, 70f), Control(2 * centerX - 133f, 265f, 70f),
        Control(2 * centerX - 39f, 197f, 31f), Control(39f, 39f, 30f)
    )

    fun hit(x: Float, y: Float, held: Collection<Int>): Int? {
        for (i in controls.indices) {
            val (cx, cy, radius) = controls[i]
            if (i !in held && hypot(x - cx, y - cy) <= radius) return i
        }
        return null
    }
}
