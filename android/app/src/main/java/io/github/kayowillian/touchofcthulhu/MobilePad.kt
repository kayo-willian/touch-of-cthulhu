// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import android.content.Context
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LightingColorFilter
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import java.io.File
import kotlin.random.Random

internal class MobilePad(context: Context) {
    companion object {
        private val faceIds = mapOf(
            Action.MOVE to R.drawable.move, Action.AIM to R.drawable.aim,
            Action.JUMP to R.drawable.jump, Action.BAG to R.drawable.bag,
            Action.USE to R.drawable.use_item, Action.AIM_MODE to R.drawable.aim_use,
            Action.SELECT to R.drawable.select_tool, Action.CURSOR to R.drawable.cursor,
            Action.HEAL to R.drawable.heal, Action.MANA to R.drawable.mana, Action.BUFF to R.drawable.buff,
            Action.GRAPPLE to R.drawable.grapple, Action.MOUNT to R.drawable.mount,
            Action.LOCK to R.drawable.lock_on, Action.INTERACT to R.drawable.interact,
            Action.ZOOM_IN to R.drawable.zoom_in, Action.ZOOM_OUT to R.drawable.zoom_out,
            Action.MAP to R.drawable.world_map, Action.MINIMAP to R.drawable.minimap
        )

        fun load(resources: Resources, file: File): Map<Int, Bitmap> {
            val ids = faceIds.values + listOf(R.drawable.stick_base, R.drawable.flight,
                R.drawable.slots, R.drawable.aim_only)
            return readTextures(file, ids.associateWith(resources::getResourceEntryName)) { bytes, w, h ->
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                require(bounds.outMimeType == "image/png" && bounds.outWidth == w && bounds.outHeight == h)
                requireNotNull(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
            }
        }
    }

    private val resources = context.resources
    private val imported = if (context.getSharedPreferences("textures", Context.MODE_PRIVATE)
            .getBoolean("enabled", false)) {
        try {
            load(resources, File(context.filesDir, "controls.zip"))
        } catch (_: Exception) { null }
    } else null

    private fun texture(id: Int) = imported?.get(id) ?: BitmapFactory.decodeResource(resources, id)
    private val base = texture(R.drawable.stick_base)
    private val flight = texture(R.drawable.flight)
    private val slots = texture(R.drawable.slots)
    private val source = Rect()
    private val aimOnly = texture(R.drawable.aim_only)
    private val faces = faceIds.mapValues { texture(it.value) }
    private val logo = BitmapFactory.decodeResource(resources, R.drawable.toc_logo,
        BitmapFactory.Options().apply { inSampleSize = 4 })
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

        if (input.mouseEnabled) {
            val mode = if (input.navigation) layout.navigationControls.last() else layout.mode
            canvas.save()
            canvas.translate(mode.x, mode.y)
            canvas.scale(mode.size, mode.size)
            paint.textAlign = Paint.Align.CENTER
            paint.textSize = 10f
            paint.color = 0xff285575.toInt()
            canvas.drawRoundRect(-26f, -26f, 26f, 26f, 9f, 9f, paint)
            paint.color = 0xffdefaff.toInt()
            canvas.drawText(if (input.navigation) "FIGHT" else "MOUSE", 0f, 4f, paint)
            canvas.restore()
            if (input.navigation) {
                paint.color = 0xcc142c46.toInt()
                val pad = layout.navigationControls.first()
                canvas.drawRoundRect(pad.x - pad.halfWidth, pad.y - pad.radius,
                    pad.x + pad.halfWidth, pad.y + pad.radius, 14f, 14f, paint)
                paint.color = 0xff87bbd2.toInt()
                paint.textSize = 14f
                canvas.drawText("TOUCHPAD", pad.x, pad.y + 5f, paint)
                for (click in layout.navigationControls) {
                    if (click.action != Action.LEFT_CLICK && click.action != Action.RIGHT_CLICK) continue
                    paint.textSize = 14f * click.size
                    paint.color = if (click in input.held) 0xff438fa3.toInt() else 0xff414892.toInt()
                    canvas.drawCircle(click.x, click.y, click.radius, paint)
                    paint.color = 0xffdefaff.toInt()
                    val label = if (click.action == Action.LEFT_CLICK) "LEFT" else "RIGHT"
                    canvas.drawText(label, click.x, click.y + 5f, paint)
                }
            }
        }
        for (control in if (input.navigation) layout.navigationControls else layout.controls) {
            if (input.navigation && control.action != Action.BAG) continue
            val (x, y, _, action, slot) = control
            val down = control in input.held || (action == Action.JUMP && input.flying)
            canvas.save()
            canvas.translate(x, y)
            canvas.scale(control.size, control.size)
            val stick = action == Action.MOVE || action == Action.AIM
            val size = when (action) {
                Action.MOVE, Action.AIM -> 20.5f
                Action.BAG -> 11f
                Action.ZOOM_IN, Action.ZOOM_OUT -> 10f
                Action.MAP, Action.MINIMAP -> 13f
                Action.SLOT -> 15.5f
                Action.JUMP, Action.INTERACT, Action.HEAL -> 20f
                else -> 15f
            }
            if (stick) {
                bounds.set(-41.5f, -41.5f, 41.5f, 41.5f)
                canvas.drawBitmap(base, null, bounds, paint)
                if (action == Action.MOVE && layout.extended) {
                    bounds.set(-8f, -39f, 8f, -23f)
                    if (input.flying) paint.colorFilter = using
                    canvas.drawBitmap(flight, null, bounds, paint)
                    paint.colorFilter = null
                }
                val i = if (action == Action.MOVE) 0 else 2
                canvas.translate(input.axes[i] * 21f / 32767f, input.axes[i + 1] * 21f / 32767f)
            }
            if (down) {
                paint.colorFilter = if (action == Action.AIM && input.using) using else pressed
                if (!stick) canvas.scale(0.92f, 0.92f)
            }
            bounds.set(-size, -size, size, size)
            if (slot != 0) {
                val width = slots.width / 10
                source.set((slot - 1) * width, 0, slot * width, slots.height)
                canvas.drawBitmap(slots, source, bounds, paint)
                if (slot == input.selectedSlot) {
                    paint.colorFilter = null
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 2f
                    paint.color = 0xffffdf35.toInt()
                    bounds.inset(1f, 1f)
                    canvas.drawRoundRect(bounds, 4f, 4f, paint)
                    paint.style = Paint.Style.FILL
                }
            } else {
                val face = if (action == Action.AIM_MODE && input.aimOnly) aimOnly else faces.getValue(action)
                canvas.drawBitmap(face, null, bounds, paint)
            }
            paint.colorFilter = null
            canvas.restore()
        }
    }
}
