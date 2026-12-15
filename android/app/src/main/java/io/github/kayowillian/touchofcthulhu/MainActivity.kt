// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.text.InputType
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.ByteBuffer
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlin.math.hypot
import kotlin.math.roundToInt

private data class PadState(
    val lx: Int = 0, val ly: Int = 0, val rx: Int = 0, val ry: Int = 0,
    val buttons: Int = 0
)

private class Sender(
    private val host: String,
    private val token: ByteArray,
    private val reportError: (String) -> Unit
) {
    private val state = AtomicReference(PadState())
    private val wake = Semaphore(0)
    @Volatile private var running = true
    private val worker = Thread({ sendLoop() }, "toc-udp")

    fun start() = worker.start()

    fun update(next: PadState) {
        state.set(next)
        if (wake.availablePermits() == 0) wake.release()
    }

    fun stop() {
        state.set(PadState())
        running = false
        wake.release()
    }

    private fun sendLoop() {
        try {
            val address = InetAddress.getByName(host)
            DatagramSocket().use { socket ->
                socket.connect(address, 45678)
                val bytes = ByteArray(30)
                val buffer = ByteBuffer.wrap(bytes)
                val packet = DatagramPacket(bytes, bytes.size, address, 45678)
                var seq = 0
                fun send(s: PadState) {
                    buffer.clear()
                    buffer.put(token)
                    buffer.putInt(++seq)
                    buffer.putShort(s.lx.toShort())
                    buffer.putShort(s.ly.toShort())
                    buffer.putShort(s.rx.toShort())
                    buffer.putShort(s.ry.toShort())
                    buffer.putShort(s.buttons.toShort())
                    socket.send(packet)
                }
                while (running) {
                    send(state.get())
                    wake.tryAcquire(8, TimeUnit.MILLISECONDS)
                    wake.drainPermits()
                }
                repeat(3) { send(PadState()) }
            }
        } catch (e: Exception) {
            reportError(e.message ?: "UDP error")
        }
    }
}

class MainActivity : Activity() {
    private var sender: Sender? = null
    private var pad: PadView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        showSetup()
    }

    private fun immersive(enabled: Boolean) {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = if (enabled) (
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        ) else 0
    }

    private fun showSetup() {
        pad?.reset()
        pad = null
        sender?.stop()
        sender = null
        immersive(false)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 20, 36, 20)
        }
        val ip = EditText(this).apply {
            hint = "Fedora IPv4 address"
            inputType = InputType.TYPE_CLASS_PHONE
            setSingleLine(true)
        }
        val key = EditText(this).apply {
            hint = "32-character temporary token"
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setSingleLine(true)
        }
        val status = TextView(this).apply { text = "Start the Linux receiver first. Local test only." }
        val connect = Button(this).apply { text = "Open controller" }
        layout.addView(status)
        layout.addView(ip)
        layout.addView(key)
        layout.addView(connect)
        setContentView(layout)
        connect.setOnClickListener {
            val host = ip.text.toString().trim()
            val parts = host.split(".")
            val validHost = parts.size == 4 && parts.all { part ->
                part.isNotEmpty() && part.all { it in '0'..'9' } && (part.toIntOrNull() ?: -1) in 0..255
            }
            val hex = key.text.toString().trim()
            if (!validHost || !hex.matches(Regex("[0-9a-fA-F]{32}"))) {
                status.text = "Enter a valid IPv4 address and temporary token."
                return@setOnClickListener
            }
            val token = ByteArray(16) { i -> hex.substring(i * 2, i * 2 + 2).toInt(16).toByte() }
            val next = Sender(host, token) { error ->
                runOnUiThread {
                    if (pad != null) {
                        showSetup()
                        android.widget.Toast.makeText(this, error, android.widget.Toast.LENGTH_LONG).show()
                    }
                }
            }
            sender = next
            pad = PadView(this) { next.update(it) }
            setContentView(pad!!)
            immersive(true)
            next.start()
        }
    }

    override fun onPause() {
        pad?.reset()
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) pad?.reset() else if (pad != null) immersive(true)
    }

    @Deprecated("Legacy back handling for this experimental activity")
    override fun onBackPressed() {
        if (pad != null) showSetup() else super.onBackPressed()
    }

    override fun onDestroy() {
        pad?.reset()
        sender?.stop()
        super.onDestroy()
    }
}

private class PadView(
    activity: Activity,
    private val publish: (PadState) -> Unit
) : View(activity) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fingers = mutableMapOf<Int, Int>()
    private val axes = IntArray(4)
    private var buttons = 0
    private var scale = 1f
    private var offsetX = 0f
    private var offsetY = 0f

    private val centers = arrayOf(
        145f to 230f, 655f to 230f,
        545f to 95f, 755f to 95f
    )

    // Wire bits remain compatible with experiment 04: jump, use, bag.
    private val buttonMasks = intArrayOf(1, 4)
    private val attackMask = 2
    private val attackEngage = 14f // 20% of the 70-unit stick travel
    private val attackRelease = 10.5f // hysteresis: 15%

    init {
        setBackgroundColor(Color.BLACK)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        scale = minOf(w / 800f, h / 360f)
        offsetX = (w - 800 * scale) / 2
        offsetY = (h - 360 * scale) / 2
        reset()
    }

    private fun emit() {
        publish(PadState(axes[0], axes[1], axes[2], axes[3], buttons))
        invalidate()
    }

    fun reset() {
        fingers.clear()
        axes.fill(0)
        buttons = 0
        emit()
    }

    private fun circle(canvas: Canvas, x: Float, y: Float, radius: Float, color: Int) {
        paint.color = color
        paint.style = Paint.Style.FILL
        canvas.drawCircle(x, y, radius, paint)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)
        for (i in 0..1) {
            val (x, y) = centers[i]
            circle(canvas, x, y, 100f, 0xff20252c.toInt())
            paint.color = 0xff788495.toInt()
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            canvas.drawCircle(x, y, 100f, paint)
            circle(canvas, x + axes[i * 2] / 32767f * 70, y + axes[i * 2 + 1] / 32767f * 70, 30f,
                if (i == 1 && buttons and attackMask != 0) 0xff4d79a5.toInt() else 0xff8996a7.toInt())
        }
        val labels = arrayOf("JUMP", "BAG")
        for (i in labels.indices) {
            val (x, y) = centers[i + 2]
            circle(canvas, x, y, 41f, if (buttons and buttonMasks[i] != 0) 0xff4d79a5.toInt() else 0xff303640.toInt())
            paint.color = Color.WHITE
            paint.textSize = 15f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(labels[i], x, y + 5f, paint)
        }
        paint.color = Color.LTGRAY
        paint.textAlign = Paint.Align.CENTER
        paint.textSize = 14f
        canvas.drawText("MOVE", 145f, 349f, paint)
        canvas.drawText("AIM + USE", 655f, 349f, paint)
        canvas.drawText("UDP test • look at the PC", 400f, 24f, paint)
        canvas.restore()
    }

    private fun hit(x: Float, y: Float): Int? {
        for (i in centers.indices) {
            val (cx, cy) = centers[i]
            if (i !in fingers.values && hypot(x - cx, y - cy) <= if (i < 2) 105f else 44f) return i
        }
        return null
    }

    private fun update(role: Int, x: Float, y: Float) {
        if (role >= 2) {
            buttons = buttons or buttonMasks[role - 2]
            return
        }
        val (cx, cy) = centers[role]
        val dx = x - cx
        val dy = y - cy
        val magnitude = hypot(dx, dy)
        val divisor = maxOf(70f, magnitude)
        axes[role * 2] = (dx / divisor * 32767f).roundToInt()
        axes[role * 2 + 1] = (dy / divisor * 32767f).roundToInt()
        if (role == 1) {
            val attacking = buttons and attackMask != 0
            val active = if (attacking) magnitude > attackRelease else magnitude >= attackEngage
            buttons = if (active) buttons or attackMask else buttons and attackMask.inv()
        }
    }

    private fun release(id: Int) {
        val role = fingers.remove(id) ?: return
        if (role < 2) {
            axes[role * 2] = 0
            axes[role * 2 + 1] = 0
            if (role == 1) buttons = buttons and attackMask.inv()
        } else buttons = buttons and buttonMasks[role - 2].inv()
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (scale <= 0f) return true
        val index = event.actionIndex
        fun x(i: Int) = (event.getX(i) - offsetX) / scale
        fun y(i: Int) = (event.getY(i) - offsetY) / scale
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val id = event.getPointerId(index)
                hit(x(index), y(index))?.let { role ->
                    fingers[id] = role
                    update(role, x(index), y(index))
                }
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    fingers[event.getPointerId(i)]?.let { update(it, x(i), y(i)) }
                }
            }
            MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_UP -> release(event.getPointerId(index))
            MotionEvent.ACTION_CANCEL -> { reset(); return true }
        }
        emit()
        return true
    }
}
