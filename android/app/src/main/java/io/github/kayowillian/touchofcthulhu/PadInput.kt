// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import kotlin.math.hypot
import kotlin.math.roundToInt

internal class PadInput(val mouseEnabled: Boolean = false) {
    var navigation = false
        private set
    private var padX = 0f
    private var padY = 0f
    private var dx = 0
    private var dy = 0
    private val fingers = mutableMapOf<Int, Control>()
    val held: Collection<Control> get() = fingers.values
    val axes = IntArray(4)
    var aimOnly = false
        private set
    var selectedSlot = 0
        private set
    var flying = false
        private set
    private var stickUse = false
    val using: Boolean get() = (!aimOnly && stickUse) || held.any { it.action == Action.USE }

    fun down(layout: PadLayout, id: Int, x: Float, y: Float) {
        if (mouseEnabled && layout.mode.contains(x, y)) {
            reset()
            navigation = !navigation
            return
        }
        val control = if (navigation) {
            val bag = layout.controls.single { it.action == Action.BAG }
            if (bag in held) return
            when {
                bag.contains(x, y) && held.isEmpty() -> bag
                x >= 130f && x <= 2 * layout.centerX - 12f && y in 66f..348f ->
                    Control(x, y, 0f, Action.TOUCHPAD)
                else -> layout.clicks.firstOrNull { it.contains(x, y) } ?: return
            }
        } else layout.hit(x, y) ?: return
        // All ten slots share one owner. Releasing a second finger cannot
        // restore a stale slot or release the first finger's command.
        if (id in fingers || held.any { it.action == control.action }) return
        fingers[id] = control
        if (control.action == Action.TOUCHPAD) {
            padX = x
            padY = y
        }
        if (control.slot != 0) selectedSlot = control.slot
        // Start on the chevrons to hold jump while steering with the same finger.
        if (layout.extended && control.action == Action.MOVE) {
            flying = hypot(x - control.x, y - (control.y - 31f)) <= 10f
        }
        if (control.action == Action.AIM_MODE) aimOnly = !aimOnly
        move(id, x, y)
    }

    fun move(id: Int, x: Float, y: Float) {
        val control = fingers[id] ?: return
        val index = when (control.action) {
            Action.TOUCHPAD -> {
                // Logical canvas units, with fractional travel carried across samples.
                val mx = ((x - padX) * 3).roundToInt()
                val my = ((y - padY) * 3).roundToInt()
                padX += mx / 3f
                padY += my / 3f
                dx += mx
                dy += my
                return
            }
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
            Action.MOVE -> {
                axes.fill(0, 0, 2)
                flying = false
            }
            Action.AIM -> {
                axes.fill(0, 2, 4)
                stickUse = false
            }
            else -> Unit
        }
    }

    fun state(): PadState {
        var buttons = if (!aimOnly && stickUse) Action.USE.mask else 0
        if (flying) buttons = buttons or Action.JUMP.mask
        var slot = 0
        var mouse = 0
        for (control in held) {
            if (control.action == Action.LEFT_CLICK) mouse = mouse or 1
            if (control.action == Action.RIGHT_CLICK) mouse = mouse or 2
            buttons = buttons or control.action.mask
            if (control.slot != 0) slot = control.slot
        }
        val result = PadState(axes[0], axes[1], axes[2], axes[3], buttons, slot, dx, dy, mouse)
        dx = 0
        dy = 0
        return result
    }

    fun reset() {
        fingers.clear()
        dx = 0
        dy = 0
        flying = false
        selectedSlot = 0
        axes.fill(0)
        stickUse = false
    }
}
