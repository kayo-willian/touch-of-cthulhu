// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import android.content.res.Resources
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LightingColorFilter
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.random.Random

internal class MobilePad(resources: Resources) {
    private val base = BitmapFactory.decodeResource(resources, R.drawable.stick_base)
    private val faces = listOf(R.drawable.move, R.drawable.aim, R.drawable.jump, R.drawable.bag)
        .map { BitmapFactory.decodeResource(resources, it) }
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

    fun draw(canvas: Canvas, layout: PadLayout, axes: IntArray, held: Collection<Int>, use: Boolean) {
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

        for (i in layout.controls.indices) {
            val (x, y, radius) = layout.controls[i]
            val down = i in held
            val activeUse = i == 1 && use
            canvas.save()
            canvas.translate(x, y)
            if (i < 2) {
                bounds.set(-66f, -66f, 66f, 66f)
                canvas.drawBitmap(base, null, bounds, paint)
            }
            if (down) {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 2f
                paint.color = if (activeUse) 0xffffbc66.toInt() else 0xff65f4ea.toInt()
                canvas.drawCircle(0f, 0f, radius - 2f, paint)
                paint.style = Paint.Style.FILL
                paint.colorFilter = if (activeUse) using else pressed
            }
            if (i < 2) {
                // Map the full axis range onto the visible track.
                canvas.translate(axes[2 * i] * 34f / 32767f, axes[2 * i + 1] * 34f / 32767f)
            }
            val size = if (i < 2) 33f else if (down) radius - 4f else radius
            bounds.set(-size, -size, size, size)
            canvas.drawBitmap(faces[i], null, bounds, paint)
            paint.colorFilter = null
            canvas.restore()
        }
    }
}
