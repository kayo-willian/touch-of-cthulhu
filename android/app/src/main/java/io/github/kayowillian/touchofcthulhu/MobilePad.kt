// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import android.content.res.Resources
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LightingColorFilter
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import kotlin.random.Random

internal class MobilePad(resources: Resources) {
    private val base = BitmapFactory.decodeResource(resources, R.drawable.stick_base)
    private val slots = BitmapFactory.decodeResource(resources, R.drawable.slots)
    private val source = Rect()
    private val aimOnly = BitmapFactory.decodeResource(resources, R.drawable.aim_only)
    private val faces = mapOf(
        Action.MOVE to R.drawable.move, Action.AIM to R.drawable.aim,
        Action.JUMP to R.drawable.jump, Action.BAG to R.drawable.bag,
        Action.USE to R.drawable.use_item, Action.AIM_MODE to R.drawable.aim_use,
        Action.SELECT to R.drawable.select_tool, Action.CURSOR to R.drawable.cursor,
        Action.HEAL to R.drawable.heal, Action.MANA to R.drawable.mana, Action.BUFF to R.drawable.buff,
        Action.GRAPPLE to R.drawable.grapple, Action.MOUNT to R.drawable.mount,
        Action.LOCK to R.drawable.lock_on, Action.INTERACT to R.drawable.interact,
        Action.ZOOM_IN to R.drawable.zoom_in, Action.ZOOM_OUT to R.drawable.zoom_out,
        Action.MAP to R.drawable.world_map, Action.MINIMAP to R.drawable.minimap
    ).mapValues { BitmapFactory.decodeResource(resources, it.value) }
    private val logo = resources.assets.open("toc-logo.png").use {
        BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = 4 })
    }
    private val pressed = LightingColorFilter(0xffffff, 0x205457)
    private val using = LightingColorFilter(0xffffff, 0x804215)
    private val paint = Paint().apply { isFilterBitmap = false }
    private val bounds = RectF()
    private val sky = Paint().apply {
        shader = RadialGradient(0f, 0f, 400f, 0xff0e1c2c.toInt(), 0xff040814.toInt(), Shader.TileMode.CLAMP)
    }
    private val stars = Random(31).let { random ->
        FloatArray(640) { random.nextInt(-500, 501).toFloat() }
    }

    fun draw(canvas: Canvas, layout: PadLayout, input: PadInput) {
        canvas.save()
        canvas.translate(layout.centerX, 180f)
        canvas.drawPaint(sky)
        paint.color = 0xff1e314b.toInt()
        paint.strokeWidth = 1f
        canvas.drawPoints(stars, paint)
        paint.alpha = 64
        bounds.set(-43f, -43f, 43f, 43f)
        if (logo != null) canvas.drawBitmap(logo, null, bounds, paint)
        paint.alpha = 255
        canvas.restore()

        for (control in layout.controls) {
            val (x, y, radius, action, slot) = control
            val down = control in input.held
            canvas.save()
            canvas.translate(x, y)
            if (slot != 0) {
                val width = slots.width / 10
                source.set((slot - 1) * width, 0, slot * width, slots.height)
                bounds.set(-radius, -radius, radius, radius)
                if (down) paint.colorFilter = pressed
                canvas.drawBitmap(slots, source, bounds, paint)
            } else {
                val stick = action == Action.MOVE || action == Action.AIM
                if (stick) {
                    bounds.set(-66f, -66f, 66f, 66f)
                    canvas.drawBitmap(base, null, bounds, paint)
                }
                if (down) {
                    val activeUse = action == Action.AIM && input.using
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 2f
                    paint.color = if (activeUse) 0xffffbc66.toInt() else 0xff65f4ea.toInt()
                    canvas.drawCircle(0f, 0f, radius - 2f, paint)
                    paint.style = Paint.Style.FILL
                    paint.colorFilter = if (activeUse) using else pressed
                }
                if (stick) {
                    val i = if (action == Action.MOVE) 0 else 2
                    canvas.translate(input.axes[i] * 34f / 32767f, input.axes[i + 1] * 34f / 32767f)
                }
                val size = if (stick) 33f else if (down) radius - 4f else radius
                bounds.set(-size, -size, size, size)
                val face = if (action == Action.AIM_MODE && input.aimOnly) aimOnly else faces.getValue(action)
                canvas.drawBitmap(face, null, bounds, paint)
            }
            paint.colorFilter = null
            canvas.restore()
        }
    }
}
