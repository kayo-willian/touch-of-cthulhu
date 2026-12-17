// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class TexturePackTest {
    @get:Rule val folder = TemporaryFolder()
    private val names = mapOf(1 to "jump", 2 to "slots", 3 to "flight", 4 to "bag")

    private fun archive(files: Collection<String> = names.values, size: Int = 1): ByteArray {
        val result = ByteArrayOutputStream()
        ZipOutputStream(result).use { zip ->
            for (name in files.reversed()) {
                zip.putNextEntry(ZipEntry("$name.png"))
                zip.write(ByteArray(size))
                zip.closeEntry()
            }
        }
        return result.toByteArray()
    }

    @Test fun mapsByNameAndChecksOriginalDimensions() {
        val file = folder.newFile()
        val pack = archive()
        importTextures(pack.inputStream(), file) {
            val sizes = readTextures(it, names) { _, width, height -> width to height }
            assertEquals(listOf(52 to 52, 520 to 52, 28 to 28, 32 to 32), sizes.values.toList())
        }
        assertArrayEquals(pack, file.readBytes())
    }

    @Test fun failedReplacementKeepsPreviousPack() {
        val file = folder.newFile()
        file.writeBytes(archive())
        for (bad in listOf(archive(names.values.drop(1)), archive(names.values + "extra"),
                archive(names.values.drop(1) + "../jump"), archive(size = 65537), ByteArray(512 * 1024 + 1))) {
            assertThrows(IllegalArgumentException::class.java) {
                importTextures(bad.inputStream(), file) { readTextures(it, names) { _, _, _ -> Unit } }
            }
            assertEquals(listOf(file), folder.root.listFiles()!!.toList())
        }
        val previous = file.readBytes()
        assertThrows(IllegalArgumentException::class.java) {
            importTextures(archive(size = 2).inputStream(), file) {
                readTextures(it, names) { _, _, _ -> require(false) }
            }
        }
        assertArrayEquals(previous, file.readBytes())
    }
}
