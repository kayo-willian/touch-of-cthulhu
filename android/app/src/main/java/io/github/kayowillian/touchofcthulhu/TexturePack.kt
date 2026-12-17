// SPDX-License-Identifier: GPL-3.0-only
package io.github.kayowillian.touchofcthulhu

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.CRC32
import java.util.zip.ZipFile

// The mapped set is about 17 KiB. Bound both the provider stream and each inflated PNG.
private fun InputStream.copyLimited(output: OutputStream, limit: Int) {
    val buffer = ByteArray(8192)
    var total = 0
    while (true) {
        val count = read(buffer)
        if (count == -1) return
        total += count
        require(total <= limit)
        output.write(buffer, 0, count)
    }
}

internal fun importTextures(input: InputStream, destination: File, validate: (File) -> Unit) {
    val pending = File.createTempFile("textures", ".tmp", destination.parentFile)
    try {
        pending.outputStream().use { input.copyLimited(it, 512 * 1024) }
        validate(pending)
        check(pending.renameTo(destination))
    } finally {
        pending.delete()
    }
}

internal fun <T> readTextures(file: File, names: Map<Int, String>, decode: (ByteArray, Int, Int) -> T): Map<Int, T> =
    ZipFile(file).use { zip ->
        require(zip.size() == names.size)
        names.mapValues { (_, name) ->
            // Look up only the app's own names. Never extract paths supplied by the archive.
            val entry = requireNotNull(zip.getEntry("$name.png"))
            require(entry.size in 1..65536L)
            val output = ByteArrayOutputStream()
            zip.getInputStream(entry).use { it.copyLimited(output, 65536) }
            val bytes = output.toByteArray()
            require(bytes.size.toLong() == entry.size && CRC32().apply { update(bytes) }.value == entry.crc)
            val side = when (name) {
                "flight" -> 28
                "bag" -> 32
                else -> 52
            }
            decode(bytes, if (name == "slots") 10 * side else side, side)
        }
    }
