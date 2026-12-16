// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import android.os.Build
import java.io.DataInputStream
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.net.SocketTimeoutException
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.GeneralSecurityException
import java.security.MessageDigest
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLException
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

internal const val PIN_PACKET_SIZE = 54
internal const val MOBILE_PACKET_SIZE = 55
internal const val PIN_ACK_SIZE = 44
internal const val PIN_ACK_BODY_SIZE = 12
internal const val ACK_TIMEOUT_MS = 2000L
internal const val INITIAL_ACK_TIMEOUT_MS = 5000L
private const val TLS13_MESSAGE = "Pairing requires Android 10 (API 29) or newer for TLS 1.3"
private const val UNTRUSTED_CERTIFICATE = "Receiver certificate or fingerprint not trusted"
private const val PIN_REJECTED = "PIN rejected. Check the PIN and receiver mode (-mouse or -mobile)."
private const val RECEIVER_UNREACHABLE = "Receiver unreachable"

internal class PairingException(message: String) : IOException(message)

internal fun validPIN(pin: String): Boolean = pin.length == 6 && pin.all { it in '0'..'9' }

internal fun nextAckSequence(current: Long, candidate: Long): Long? =
    if (candidate > 0 && candidate > current) candidate else null

internal fun ackTimeoutMs(hasAuthenticatedAck: Boolean): Long =
    if (hasAuthenticatedAck) ACK_TIMEOUT_MS else INITIAL_ACK_TIMEOUT_MS

internal fun parseFingerprint(hex: String): ByteArray? {
    if (!hex.matches(Regex("[0-9a-fA-F]{64}"))) return null
    return ByteArray(32) { i -> hex.substring(i * 2, i * 2 + 2).toInt(16).toByte() }
}

// Only pre-fills the field; ReceiverTrust still verifies it during TLS. An
// older provisioned file must not overwrite a fingerprint saved after it.
internal fun chooseFingerprint(
    provisioned: String?,
    provisionedModifiedMs: Long?,
    saved: String?,
    savedAtMs: Long?
): String? {
    val fromFile = provisioned?.trim()?.takeIf { parseFingerprint(it) != null }
    val fromPreferences = saved?.trim()?.takeIf { parseFingerprint(it) != null }
    return when {
        fromFile == null -> fromPreferences
        fromPreferences == null -> fromFile
        (provisionedModifiedMs ?: Long.MIN_VALUE) >= (savedAtMs ?: Long.MIN_VALUE) -> fromFile
        else -> fromPreferences
    }
}

// A full certificate SHA-256 fingerprint must be provisioned over a trusted
// channel, never learned from an unverified network response or from the PIN.
internal class ReceiverTrust(private val fingerprint: ByteArray) : X509TrustManager {
    init { require(fingerprint.size == 32) }

    override fun getAcceptedIssuers(): Array<X509Certificate> = emptyArray()

    override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {
        throw CertificateException("Client certificates are not supported")
    }

    override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {
        val leaf = chain?.firstOrNull() ?: throw CertificateException("Missing receiver certificate")
        leaf.checkValidity()
        val actual = MessageDigest.getInstance("SHA-256").digest(leaf.encoded)
        if (!MessageDigest.isEqual(fingerprint, actual)) {
            throw CertificateException("Receiver certificate fingerprint mismatch")
        }
    }
}

private fun Throwable.hasCause(type: Class<out Throwable>): Boolean {
    var current: Throwable? = this
    while (current != null) {
        if (type.isInstance(current)) return true
        current = current.cause
    }
    return false
}

internal fun pairWithPIN(raw: Socket, host: String, pin: String, fingerprint: ByteArray, mobile: Boolean, mouse: Boolean = false): ByteArray {
    require(validPIN(pin))
    if (Build.VERSION.SDK_INT < 29) throw PairingException(TLS13_MESSAGE)
    val trust = ReceiverTrust(fingerprint)
    val context = try {
        SSLContext.getInstance("TLSv1.3").apply {
            init(null, arrayOf<TrustManager>(trust), null)
        }
    } catch (e: GeneralSecurityException) {
        throw PairingException(TLS13_MESSAGE)
    } catch (e: IllegalArgumentException) {
        throw PairingException(TLS13_MESSAGE)
    }
    try {
        raw.connect(InetSocketAddress(host, 45678), 4000)
    } catch (e: IOException) {
        throw PairingException(RECEIVER_UNREACHABLE)
    }
    raw.soTimeout = 5000
    val tls = try {
        context.socketFactory.createSocket(raw, host, 45678, true) as SSLSocket
    } catch (e: IOException) {
        throw PairingException(RECEIVER_UNREACHABLE)
    }
    try {
        try {
            tls.enabledProtocols = arrayOf("TLSv1.3")
        } catch (e: IllegalArgumentException) {
            throw PairingException(TLS13_MESSAGE)
        }
        tls.soTimeout = 5000
        try {
            tls.startHandshake() // fingerprint check precedes any PIN transmission
        } catch (e: SocketTimeoutException) {
            throw PairingException(RECEIVER_UNREACHABLE)
        } catch (e: SSLException) {
            if (e.hasCause(CertificateException::class.java)) {
                throw PairingException(UNTRUSTED_CERTIFICATE)
            }
            throw PairingException("TLS handshake failed: check receiver support for TLS 1.3")
        }
        try {
            val output = tls.outputStream
            val prefix = if (mouse) "TCP3" else if (mobile) "TCP2" else "TCP1"
            output.write((prefix + pin).toByteArray(Charsets.US_ASCII))
            output.flush()
            val input = DataInputStream(tls.inputStream)
            if (input.readUnsignedByte() != 1) throw PairingException(PIN_REJECTED)
            return ByteArray(32).also { input.readFully(it) }
        } catch (e: PairingException) {
            throw e
        } catch (e: IOException) {
            throw PairingException(RECEIVER_UNREACHABLE)
        }
    } finally {
        // Do not let a close_notify failure discard a completed response.
        try { tls.close() } catch (_: IOException) {}
    }
}

// Own one encoder per sender thread. Java Mac resets after doFinal.
internal class PINEncoder(key: ByteArray, private val mobile: Boolean = false, private val mouse: Boolean = false) {
    val packetSize = if (mouse) 64 else if (mobile) MOBILE_PACKET_SIZE else PIN_PACKET_SIZE
    private val magic = (if (mouse) "TOC3" else if (mobile) "TOC2" else "TOC1").toByteArray(Charsets.US_ASCII)
    private val mac = Mac.getInstance("HmacSHA256").apply {
        require(key.size == 32)
        init(SecretKeySpec(key, "HmacSHA256"))
    }

    fun encode(buffer: ByteBuffer, sequence: Long, state: PadState) {
        require(sequence > 0 && buffer.hasArray() && buffer.arrayOffset() == 0 &&
            buffer.capacity() == packetSize)
        require(state.buttons in 0..0xffff && state.slot in 0..10)
        require(mobile || (state.buttons <= 7 && state.slot == 0))
        buffer.clear()
        buffer.order(ByteOrder.BIG_ENDIAN)
        buffer.put(magic)
        buffer.putLong(sequence)
        buffer.putShort(state.lx.toShort())
        buffer.putShort(state.ly.toShort())
        buffer.putShort(state.rx.toShort())
        buffer.putShort(state.ry.toShort())
        buffer.putShort(state.buttons.toShort())
        if (mobile) buffer.put(state.slot.toByte())
        if (mouse) {
            require(mobile && state.mouse in 0..3)
            require(state.mouse == 0 || (state.buttons == 0 && state.slot == 0 &&
                state.lx == 0 && state.ly == 0 && state.rx == 0 && state.ry == 0))
            buffer.putInt(state.mouseX).putInt(state.mouseY).put(state.mouse.toByte())
        } else require(!state.hasMouse)
        mac.update(buffer.array(), 0, buffer.position())
        buffer.put(mac.doFinal())
    }
}

// Own one validator per reader thread. Java Mac resets after doFinal.
internal class PINACKValidator(key: ByteArray) {
    private val mac = Mac.getInstance("HmacSHA256").apply {
        require(key.size == 32)
        init(SecretKeySpec(key, "HmacSHA256"))
    }

    fun validate(packet: ByteArray): Long? = validate(packet, 0, packet.size)

    fun validate(data: ByteArray, offset: Int, length: Int): Long? {
        if (length != PIN_ACK_SIZE || offset < 0 || offset > data.size - length) return null
        if (data[offset] != 84.toByte() || data[offset + 1] != 79.toByte() ||
            data[offset + 2] != 67.toByte() || data[offset + 3] != 65.toByte()) return null
        mac.update(data, offset, PIN_ACK_BODY_SIZE)
        val expected = mac.doFinal()
        val actual = data.copyOfRange(offset + PIN_ACK_BODY_SIZE, offset + PIN_ACK_SIZE)
        if (!MessageDigest.isEqual(expected, actual)) return null
        var sequence = 0L
        for (i in 0 until 8) {
            sequence = (sequence shl 8) or (data[offset + 4 + i].toLong() and 0xffL)
        }
        return sequence
    }
}
