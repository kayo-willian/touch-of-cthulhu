// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import kotlin.math.hypot
import kotlin.math.roundToInt

internal class PadInput {
    private val fingers = mutableMapOf<Int, Control>()
    val held: Collection<Control> get() = fingers.values
    val axes = IntArray(4)
    var aimOnly = false
        private set
    private var stickUse = false
    val using: Boolean get() = (!aimOnly && stickUse) || held.any { it.action == Action.USE }

    fun down(layout: PadLayout, id: Int, x: Float, y: Float) {
        val control = layout.controls.firstOrNull { it.contains(x, y) } ?: return
        // All ten slots share one owner. Releasing a second finger cannot
        // restore a stale slot or release the first finger's command.
        if (id in fingers || held.any { it.action == control.action }) return
        fingers[id] = control
        if (control.action == Action.AIM_MODE) aimOnly = !aimOnly
        move(id, x, y)
    }

    fun move(id: Int, x: Float, y: Float) {
        val control = fingers[id] ?: return
        val index = when (control.action) {
            Action.MOVE -> 0
            Action.AIM -> 2
            else -> return
        }
        val dx = x - control.x
        val dy = y - control.y
        val magnitude = hypot(dx, dy)
        val divisor = maxOf(70f, magnitude)
        axes[index] = (dx / divisor * 32767f).roundToInt()
        axes[index + 1] = (dy / divisor * 32767f).roundToInt()
        if (index == 2) stickUse = useActive(magnitude, stickUse)
    }

    fun release(id: Int) {
        when (fingers.remove(id)?.action) {
            Action.MOVE -> axes.fill(0, 0, 2)
            Action.AIM -> {
                axes.fill(0, 2, 4)
                stickUse = false
            }
            else -> Unit
        }
    }

    fun state(): PadState {
        var buttons = if (!aimOnly && stickUse) Action.USE.mask else 0
        var slot = 0
        for (control in held) {
            buttons = buttons or control.action.mask
            if (control.slot != 0) slot = control.slot
        }
        return PadState(axes[0], axes[1], axes[2], axes[3], buttons, slot)
    }

    fun reset() {
        fingers.clear()
        axes.fill(0)
        stickUse = false
    }
}
