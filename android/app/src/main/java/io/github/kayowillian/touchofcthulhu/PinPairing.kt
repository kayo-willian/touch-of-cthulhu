// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import java.io.DataInputStream
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest
import java.security.cert.CertificateException
import java.security.cert.X509Certificate
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import javax.net.ssl.SSLContext
import javax.net.ssl.SSLSocket
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

internal const val PIN_PACKET_SIZE = 54
internal const val PIN_BODY_SIZE = 22

internal fun validPIN(pin: String): Boolean = pin.length == 6 && pin.all { it in '0'..'9' }

internal fun parseFingerprint(hex: String): ByteArray? {
    if (!hex.matches(Regex("[0-9a-fA-F]{64}"))) return null
    return ByteArray(32) { i -> hex.substring(i * 2, i * 2 + 2).toInt(16).toByte() }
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

internal fun pairWithPIN(raw: Socket, host: String, pin: String, fingerprint: ByteArray): ByteArray {
    require(validPIN(pin))
    val context = SSLContext.getInstance("TLSv1.3")
    context.init(null, arrayOf<TrustManager>(ReceiverTrust(fingerprint)), null)
    raw.connect(InetSocketAddress(host, 45678), 4000)
    raw.soTimeout = 5000
    val tls = context.socketFactory.createSocket(raw, host, 45678, true) as SSLSocket
    try {
        tls.enabledProtocols = arrayOf("TLSv1.3")
        tls.soTimeout = 5000
        tls.startHandshake() // fingerprint check precedes any PIN transmission
        val output = tls.outputStream
        output.write(("TCP1" + pin).toByteArray(Charsets.US_ASCII))
        output.flush()
        val input = DataInputStream(tls.inputStream)
        if (input.readUnsignedByte() != 1) throw IOException("PIN rejected")
        return ByteArray(32).also { input.readFully(it) }
    } finally {
        // Do not let a close_notify failure discard a completed response.
        try { tls.close() } catch (_: IOException) {}
    }
}

// Own one encoder per sender thread. Java Mac resets after doFinal.
internal class PINEncoder(key: ByteArray) {
    private val mac = Mac.getInstance("HmacSHA256").apply {
        require(key.size == 32)
        init(SecretKeySpec(key, "HmacSHA256"))
    }

    fun encode(buffer: ByteBuffer, sequence: Long, state: PadState) {
        require(sequence > 0 && buffer.hasArray() && buffer.arrayOffset() == 0 &&
            buffer.capacity() == PIN_PACKET_SIZE)
        buffer.clear()
        buffer.order(ByteOrder.BIG_ENDIAN)
        buffer.put(byteArrayOf(84, 79, 67, 49)) // TOC1
        buffer.putLong(sequence)
        buffer.putShort(state.lx.toShort())
        buffer.putShort(state.ly.toShort())
        buffer.putShort(state.rx.toShort())
        buffer.putShort(state.ry.toShort())
        buffer.putShort(state.buttons.toShort())
        mac.update(buffer.array(), 0, PIN_BODY_SIZE)
        buffer.put(mac.doFinal())
    }
}
