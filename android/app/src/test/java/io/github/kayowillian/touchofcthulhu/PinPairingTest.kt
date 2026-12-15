// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import java.nio.ByteBuffer
import org.junit.Assert.*
import org.junit.Test

class PinPairingTest {
    @Test fun pinAndFingerprintValidation() {
        assertTrue(validPIN("000042"))
        for (bad in listOf("", "12345", "1234567", "12345a", "１２３４５６", " 123456")) {
            assertFalse(validPIN(bad))
        }
        assertNull(parseFingerprint("123456"))
        assertNull(parseFingerprint("z".repeat(64)))
        assertArrayEquals(ByteArray(32) { it.toByte() }, parseFingerprint(
            (0..31).joinToString("") { "%02x".format(it) }
        ))
    }

    @Test fun authenticatedPacketMatchesSharedVector() {
        val expected = javaClass.classLoader!!.getResourceAsStream("pin-state.hex")!!
            .bufferedReader().use { it.readText().trim() }
        val bytes = ByteArray(PIN_PACKET_SIZE)
        val encoder = PINEncoder(ByteArray(32) { it.toByte() })
        val state = PadState(-32768, 32767, -1, 0x1234, 7)
        repeat(2) {
            encoder.encode(ByteBuffer.wrap(bytes), 0x0102030405060708L, state)
            assertEquals(expected, bytes.joinToString("") { "%02x".format(it.toInt() and 255) })
        }
    }
}
