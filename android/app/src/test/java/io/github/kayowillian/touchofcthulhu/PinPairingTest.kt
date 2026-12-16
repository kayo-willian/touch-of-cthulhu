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

    @Test fun mobilePacketMatchesSharedVectorAndRejectsInvalidSlotsAndModes() {
        val expected = checkNotNull(javaClass.getResource("/mobile-state.hex")).readText().trim()
        val key = ByteArray(32) { it.toByte() }
        val encoder = PINEncoder(key, true)
        val buffer = ByteBuffer.allocate(encoder.packetSize)
        val state = PadState(-32768, 32767, -1, 0x1234, 0xffff, 10)
        encoder.encode(buffer, 0x0102030405060708L, state)
        assertEquals(expected, buffer.array().joinToString("") { "%02x".format(it.toInt() and 255) })
        for (bad in listOf(state.copy(slot = 11), state.copy(slot = -1), state.copy(buttons = 65536))) {
            assertThrows(IllegalArgumentException::class.java) { encoder.encode(buffer, 1, bad) }
        }
        assertThrows(IllegalArgumentException::class.java) {
            PINEncoder(key).encode(ByteBuffer.allocate(PIN_PACKET_SIZE), 1, state)
        }
        assertThrows(IllegalArgumentException::class.java) {
            encode(ByteBuffer.allocate(PACKET_SIZE), ByteArray(16), 1, state)
        }
    }

    @Test fun authenticatedACKMatchesSharedVectorAndRejectsInvalidInput() {
        val hex = javaClass.classLoader!!.getResourceAsStream("pin-ack.hex")!!
            .bufferedReader().use { it.readText().trim() }
        val packet = ByteArray(hex.length / 2) { i ->
            hex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
        assertEquals(PIN_ACK_SIZE, packet.size)
        val validator = PINACKValidator(ByteArray(32) { it.toByte() })
        val sequence = 0x0102030405060708L
        assertEquals(sequence, validator.validate(packet))
        assertEquals(sequence, validator.validate(packet))

        val badMagic = packet.copyOf()
        badMagic[0] = 'X'.code.toByte()
        assertNull(validator.validate(badMagic))

        val badMAC = packet.copyOf()
        badMAC[badMAC.lastIndex] = (badMAC.last().toInt() xor 1).toByte()
        assertNull(validator.validate(badMAC))

        assertNull(validator.validate(packet.copyOf(PIN_ACK_SIZE - 1)))
        assertNull(validator.validate(packet.copyOf(PIN_ACK_SIZE + 1)))
        val padded = ByteArray(2 + packet.size) { if (it >= 2) packet[it - 2] else 7 }
        assertEquals(sequence, validator.validate(padded, 2, packet.size))
        assertNull(validator.validate(padded, 2, packet.size - 1))
        assertNull(PINACKValidator(ByteArray(32) { (it + 1).toByte() }).validate(packet))
    }

    @Test fun ackSequenceMustAdvance() {
        assertEquals(5L, nextAckSequence(4L, 5L))
        assertEquals(1L, nextAckSequence(0L, 1L))
        assertNull(nextAckSequence(5L, 5L))
        assertNull(nextAckSequence(5L, 4L))
        assertNull(nextAckSequence(0L, 0L))
        assertNull(nextAckSequence(5L, 0L))
        assertNull(nextAckSequence(5L, -1L))
    }

    @Test fun ackTimeoutWaitsLongerForFirstAck() {
        assertEquals(5000L, ackTimeoutMs(false))
        assertEquals(2000L, ackTimeoutMs(true))
    }

    @Test fun fingerprintChoiceUsesNewestValidSource() {
        val filePrint = "a".repeat(64)
        val savedPrint = "b".repeat(64)
        assertEquals(filePrint, chooseFingerprint(filePrint, 2000L, savedPrint, 1000L))
        assertEquals(savedPrint, chooseFingerprint(filePrint, 1000L, savedPrint, 2000L))
        assertEquals(filePrint, chooseFingerprint(filePrint, 2000L, savedPrint, 2000L))
        assertEquals(filePrint, chooseFingerprint(filePrint, null, savedPrint, null))
        assertEquals(filePrint, chooseFingerprint(" ${filePrint}\n", 1000L, "invalid", 3000L))
        assertEquals(savedPrint, chooseFingerprint("invalid", 3000L, savedPrint, 1000L))
        assertEquals(savedPrint, chooseFingerprint(null, null, savedPrint, null))
        assertNull(chooseFingerprint("invalid", 3000L, "not-hex", 4000L))
        assertNull(chooseFingerprint(null, null, null, null))
    }
}
