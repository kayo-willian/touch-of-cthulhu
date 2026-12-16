// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.Button
import android.widget.CheckBox
import android.widget.ScrollView
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.text.InputType
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.io.File
import java.io.IOException
import java.nio.ByteBuffer

private const val INITIAL_RETRANSMIT_MS = 8L

private class Sender(
    private val host: String,
    private val token: ByteArray?,
    private val pin: String?,
    private val fingerprint: ByteArray?,
    val mobile: Boolean,
    val mouse: Boolean,
    private val reportReady: (Sender) -> Unit,
    private val reportError: (Sender, String) -> Unit
) {
    private val input = InputBuffer(SystemClock::elapsedRealtime)
    private val stateLock = Any()
    @Volatile private var running = true
    @Volatile private var pairingSocket: Socket? = null
    @Volatile private var lastAckMs = 0L
    @Volatile private var lastAckSeq = 0L
    private val worker = Thread({ sendLoop() }, "toc-udp")

    fun start() = worker.start()

    fun heartbeat(): Boolean = synchronized(stateLock) { running && input.heartbeat() }

    fun update(next: PadState): Boolean = synchronized(stateLock) {
        if (!running) false else input.publish(next)
    }

    fun reset() = input.reset()

    fun stop() {
        synchronized(stateLock) { running = false }
        try { pairingSocket?.close() } catch (_: IOException) {}
        reset()
        // No UI-thread join and no UDP close here: the worker exits transmitWhile,
        // sends its final neutral attempts and the use block closes the socket.
    }

    private fun fail(message: String) {
        val notify = synchronized(stateLock) {
            if (!running) false else {
                running = false
                true
            }
        }
        if (notify) {
            reset()
            reportError(this, message)
        }
    }

    private fun sendLoop() {
        try {
            val address = InetAddress.getByName(host)
            val key = if (token == null) {
                val raw = Socket()
                pairingSocket = raw
                try {
                    if (!running) return
                    pairWithPIN(raw, host, requireNotNull(pin), requireNotNull(fingerprint), mobile, mouse)
                } finally {
                    pairingSocket = null
                    try { raw.close() } catch (_: IOException) {}
                }
            } else null
            if (!running) return
            val encoder = key?.let { PINEncoder(it, mobile, mouse) }
            val validator = key?.let { PINACKValidator(it) }
            DatagramSocket().use { socket ->
                socket.connect(address, 45678)
                if (!running) return
                socket.soTimeout = 500
                val bytes = ByteArray(encoder?.packetSize ?: PACKET_SIZE)
                val buffer = ByteBuffer.wrap(bytes)
                val packet = DatagramPacket(bytes, bytes.size, address, 45678)
                var seq = 0L
                input.reset()
                // Establish a neutral baseline before the view accepts any touch.
                if (token == null) {
                    encoder!!.encode(buffer, ++seq, PadState())
                    socket.send(packet)
                }
                if (validator != null) {
                    lastAckSeq = 0L
                    lastAckMs = SystemClock.elapsedRealtime()
                    Thread({ receiveLoop(socket, validator) }, "toc-ack").start()
                    // Retransmit neutral until the receiver authenticates the UDP session.
                    val startedMs = SystemClock.elapsedRealtime()
                    while (running && lastAckSeq == 0L) {
                        try {
                            Thread.sleep(INITIAL_RETRANSMIT_MS)
                        } catch (_: InterruptedException) {
                            return
                        }
                        if (!running || lastAckSeq != 0L) break
                        if (SystemClock.elapsedRealtime() - startedMs >= INITIAL_ACK_TIMEOUT_MS) {
                            fail("Receiver did not acknowledge")
                            return
                        }
                        encoder!!.encode(buffer, ++seq, PadState())
                        socket.send(packet)
                    }
                }
                if (!synchronized(stateLock) { running }) return
                reportReady(this)
                input.transmitWhile({ running }, { seq + 1 }, { lastAckSeq }) { state ->
                    seq++
                    if (encoder != null) encoder.encode(buffer, seq, state)
                    else encode(buffer, requireNotNull(token), seq.toInt(), state)
                    socket.send(packet)
                }
            }
        } catch (e: PairingException) {
            if (running) fail(e.message ?: "Connection failed.")
        } catch (e: Exception) {
            if (running) fail("Connection failed: check receiver, PIN and trusted certificate.")
        }
    }

    private fun receiveLoop(socket: DatagramSocket, validator: PINACKValidator) {
        // Keep a sentinel byte so UDP truncation cannot hide an oversized ACK.
        val buffer = ByteArray(PIN_ACK_SIZE + 1)
        val packet = DatagramPacket(buffer, buffer.size)
        try {
            while (running) {
                packet.length = buffer.size
                try {
                    socket.receive(packet)
                    val candidate = validator.validate(packet.data, packet.offset, packet.length)
                    val next = candidate?.let { nextAckSequence(lastAckSeq, it) }
                    if (next != null) {
                        lastAckSeq = next
                        lastAckMs = SystemClock.elapsedRealtime()
                    }
                } catch (_: SocketTimeoutException) {
                    // Timeout only bounds how often the ACK deadline is checked.
                } catch (_: IOException) {
                    if (running) fail("Receiver disconnected")
                    return
                }
                if (running && SystemClock.elapsedRealtime() - lastAckMs >= ackTimeoutMs(lastAckSeq > 0)) {
                    fail(if (lastAckSeq > 0) "Receiver disconnected" else "Receiver did not acknowledge")
                    return
                }
            }
        } catch (_: Exception) {
            if (running) fail("Receiver disconnected")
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
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(!enabled)
            window.insetsController?.apply {
                if (enabled) {
                    systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    hide(WindowInsets.Type.systemBars())
                } else {
                    if (Build.VERSION.SDK_INT >= 31) systemBarsBehavior = WindowInsetsController.BEHAVIOR_DEFAULT
                    show(WindowInsets.Type.systemBars())
                }
            }
            return
        }
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = if (enabled) (
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        ) else 0
    }

    private fun showSetup(message: String? = null) {
        pad?.reset()
        pad = null
        sender?.stop()
        sender = null
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 20, 36, 20)
        }
        val ip = EditText(this).apply {
            hint = "Fedora IPv4 address"
            inputType = InputType.TYPE_CLASS_PHONE
            setSingleLine(true)
        }
        val preferences = getSharedPreferences("receiver_identity", MODE_PRIVATE)
        val provisionedFile = File(filesDir, "receiver.sha256")
        val provisioned = try {
            if (provisionedFile.isFile) provisionedFile.readText().trim() else null
        } catch (_: IOException) { null }
        val provisionedModified = provisioned?.let { provisionedFile.lastModified() }
        val trusted = preferences.getString("fingerprint", "")
        val trustedAt = preferences.getLong("fingerprintSavedAt", 0L)
        val initialFingerprint = chooseFingerprint(
            provisioned, provisionedModified, trusted, trustedAt
        ) ?: ""
        val certificate = EditText(this).apply {
            hint = "Trusted certificate SHA-256 (one-time setup)"
            inputType = InputType.TYPE_CLASS_TEXT
            setSingleLine(true)
            setText(initialFingerprint)
            visibility = if (parseFingerprint(initialFingerprint) != null) View.GONE else View.VISIBLE
        }
        val editIdentity = Button(this).apply {
            text = "Show / edit trusted certificate"
            setOnClickListener {
                certificate.visibility = if (certificate.visibility == View.VISIBLE) View.GONE else View.VISIBLE
            }
        }
        val key = EditText(this).apply {
            hint = "6-digit pairing PIN"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            setSingleLine(true)
        }
        val status = TextView(this).apply {
            text = message ?: "PIN requires a trusted certificate. Use -mouse for touchpad, -mobile for combat only, no flag for classic."
        }
        val connect = Button(this).apply { text = "Pair controller" }
        val classic = CheckBox(this).apply { setText(R.string.classic_layout) }
        val mouse = CheckBox(this).apply { setText(R.string.enable_touchpad) }
        val legacy = CheckBox(this).apply { text = "Legacy token mode (insecure local testing)" }
        classic.setOnCheckedChangeListener { _, enabled -> mouse.isEnabled = !enabled && !legacy.isChecked }
        legacy.setOnCheckedChangeListener { _, enabled ->
            mouse.isEnabled = !enabled && !classic.isChecked
            key.text.clear()
            key.hint = if (enabled) "32-character temporary token" else "6-digit pairing PIN"
            key.inputType = if (enabled) InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                else InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            certificate.visibility = if (!enabled && parseFingerprint(certificate.text.toString().trim()) == null)
                View.VISIBLE else View.GONE
            editIdentity.visibility = if (enabled) View.GONE else View.VISIBLE
            connect.text = if (enabled) "Open legacy controller" else "Pair controller"
        }
        layout.addView(status)
        layout.addView(ip)
        layout.addView(key)
        layout.addView(certificate)
        layout.addView(editIdentity)
        layout.addView(mouse)
        layout.addView(classic)
        layout.addView(legacy)
        layout.addView(connect)
        setContentView(ScrollView(this).apply { addView(layout) })
        immersive(false)
        connect.setOnClickListener {
            val host = ip.text.toString().trim()
            val parts = host.split(".")
            val validHost = parts.size == 4 && parts.all { part ->
                part.isNotEmpty() && part.all { it in '0'..'9' } && (part.toIntOrNull() ?: -1) in 0..255
            }
            val secret = key.text.toString().trim()
            val fingerprintHex = certificate.text.toString().trim()
            val fingerprint = parseFingerprint(fingerprintHex)
            val useLegacy = legacy.isChecked
            if (!validHost || (useLegacy && !secret.matches(Regex("[0-9a-fA-F]{32}"))) ||
                (!useLegacy && (!validPIN(secret) || fingerprint == null))) {
                status.text = if (useLegacy) "Enter a valid IPv4 address and temporary token."
                    else "Enter an IPv4 address, six-digit PIN and trusted certificate fingerprint."
                return@setOnClickListener
            }
            val token = if (useLegacy) ByteArray(16) { i -> secret.substring(i * 2, i * 2 + 2).toInt(16).toByte() } else null
            val next = Sender(host, token, if (useLegacy) null else secret, fingerprint,
                mobile = !useLegacy && !classic.isChecked,
                mouse = mouse.isEnabled && mouse.isChecked,
                reportReady = { source ->
                    runOnUiThread {
                        if (sender === source) {
                            if (!useLegacy) preferences.edit()
                                .putString("fingerprint", fingerprintHex)
                                .putLong("fingerprintSavedAt", System.currentTimeMillis())
                                .apply()
                            pad = PadView(this, source, classic.isChecked)
                            setContentView(pad!!)
                            immersive(true)
                        }
                    }
                },
                reportError = { source, error ->
                    runOnUiThread {
                        if (sender === source) {
                            showSetup(error)
                            android.widget.Toast.makeText(this, error, android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                })
            sender = next
            key.text.clear()
            connect.isEnabled = false
            classic.isEnabled = false
            mouse.isEnabled = false
            legacy.isEnabled = false
            status.text = if (useLegacy) "Opening legacy controller..." else "Pairing..."
            next.start()
        }
    }

    override fun onPause() {
        if (sender != null) showSetup() else pad?.reset()
        super.onPause()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) pad?.reset() else if (pad != null) immersive(true)
    }

    @Deprecated("Legacy back handling for this experimental activity")
    override fun onBackPressed() {
        if (sender != null) showSetup() else super.onBackPressed()
    }

    override fun onDestroy() {
        pad?.reset()
        sender?.stop()
        sender = null
        super.onDestroy()
    }
}

private class PadView(
    activity: Activity,
    private val sender: Sender,
    private val classic: Boolean
) : View(activity) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val input = PadInput(sender.mouse)
    private val mobile = if (classic) null else MobilePad(resources)
    private var layout = PadLayout(0, 0, classic)

    init {
        setBackgroundColor(Color.BLACK)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        updateLayout(w, h)
    }

    @Suppress("DEPRECATION")
    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        if (classic) return super.onApplyWindowInsets(insets)
        if (Build.VERSION.SDK_INT >= 30) {
            // Hidden immersive bars should not shrink the pad. Keep cutouts
            // and mandatory edge gestures clear even with the bars hidden.
            val safe = insets.getInsets(
                WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout() or
                    WindowInsets.Type.mandatorySystemGestures()
            )
            setPadding(safe.left, safe.top, safe.right, safe.bottom)
        } else {
            var left = insets.systemWindowInsetLeft
            var top = insets.systemWindowInsetTop
            var right = insets.systemWindowInsetRight
            var bottom = insets.systemWindowInsetBottom
            if (Build.VERSION.SDK_INT >= 28) insets.displayCutout?.let {
                left = maxOf(left, it.safeInsetLeft)
                top = maxOf(top, it.safeInsetTop)
                right = maxOf(right, it.safeInsetRight)
                bottom = maxOf(bottom, it.safeInsetBottom)
            }
            if (Build.VERSION.SDK_INT >= 29) insets.mandatorySystemGestureInsets.let {
                left = maxOf(left, it.left)
                top = maxOf(top, it.top)
                right = maxOf(right, it.right)
                bottom = maxOf(bottom, it.bottom)
            }
            setPadding(left, top, right, bottom)
        }
        updateLayout(width, height)
        return insets
    }

    private fun updateLayout(w: Int, h: Int) {
        val next = PadLayout(w, h, classic, paddingLeft, paddingTop, paddingRight, paddingBottom, sender.mobile)
        if (next == layout) return
        layout = next
        reset()
    }

    private var acceptDownFrom = 0L
    private var waitingForDown = true
    private val heartbeat = object : Runnable {
        override fun run() {
            if (!sender.heartbeat()) reset()
            postDelayed(this, InputBuffer.HEARTBEAT_MS)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        post(heartbeat)
    }

    override fun onDetachedFromWindow() {
        removeCallbacks(heartbeat)
        reset()
        super.onDetachedFromWindow()
    }

    private fun emit() {
        if (!sender.update(input.state())) {
            reset()
        } else {
            invalidate()
        }
    }

    fun reset() {
        input.reset()
        // MotionEvent times use uptime. Reject events queued before a reset.
        acceptDownFrom = SystemClock.uptimeMillis()
        waitingForDown = true
        sender.reset()
        invalidate()
    }

    private fun circle(canvas: Canvas, x: Float, y: Float, radius: Float, color: Int) {
        paint.color = color
        paint.style = Paint.Style.FILL
        canvas.drawCircle(x, y, radius, paint)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.save()
        canvas.translate(layout.offsetX, layout.offsetY)
        canvas.scale(layout.scale, layout.scale)
        if (mobile != null) {
            mobile.draw(canvas, layout, input)
        } else {
            drawClassic(canvas)
        }
        canvas.restore()
    }

    private fun drawClassic(canvas: Canvas) {
        val axes = input.axes
        for (i in 0..1) {
            val (x, y) = layout.controls[i]
            circle(canvas, x, y, 100f, 0xff20252c.toInt())
            paint.color = 0xff788495.toInt()
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            canvas.drawCircle(x, y, 100f, paint)
            circle(canvas, x + axes[i * 2] / 32767f * 70, y + axes[i * 2 + 1] / 32767f * 70, 30f,
                if (i == 1 && input.using) 0xff4d79a5.toInt() else 0xff8996a7.toInt())
        }
        val labels = arrayOf("JUMP", "BAG")
        for (i in labels.indices) {
            val (x, y) = layout.controls[i + 2]
            circle(canvas, x, y, 41f, if (layout.controls[i + 2] in input.held) 0xff4d79a5.toInt() else 0xff303640.toInt())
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
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (layout.scale <= 0f) return true
        if (waitingForDown) {
            if (event.actionMasked != MotionEvent.ACTION_DOWN || event.downTime < acceptDownFrom) return true
            waitingForDown = false
        }
        val index = event.actionIndex
        fun x(i: Int) = (event.getX(i) - layout.offsetX) / layout.scale
        fun y(i: Int) = (event.getY(i) - layout.offsetY) / layout.scale
        // Android may batch the last cursor position with a pointer edge.
        if (input.navigation && (event.actionMasked == MotionEvent.ACTION_POINTER_DOWN ||
                event.actionMasked == MotionEvent.ACTION_POINTER_UP || event.actionMasked == MotionEvent.ACTION_UP)) {
            for (i in 0 until event.pointerCount) {
                input.move(event.getPointerId(i), x(i), y(i))
            }
        }
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> {
                val before = input.navigation
                input.down(layout, event.getPointerId(index), x(index), y(index))
                if (before != input.navigation) sender.reset()
            }
            MotionEvent.ACTION_MOVE -> {
                for (i in 0 until event.pointerCount) {
                    input.move(event.getPointerId(i), x(i), y(i))
                }
            }
            MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_UP -> input.release(event.getPointerId(index))
            MotionEvent.ACTION_CANCEL -> { reset(); return true }
        }
        emit()
        return true
    }
}
