package util

import java.io.InputStream

class ChunkReader(
    data: String,
    private val numBytesPerRead: Int
) : InputStream() {
    private val dataBytes = data.toByteArray()
    private var pos: Int = 0

    override fun read(b: ByteArray, off: Int, len: Int): Int {
        if (pos >= dataBytes.size) {
            return -1
        }

        val endIndex = minOf(pos + numBytesPerRead, dataBytes.size)
        val bytesToRead = minOf(endIndex - pos, len)

        System.arraycopy(dataBytes, pos, b, off, bytesToRead)
        pos += bytesToRead

        return bytesToRead
    }

    override fun read(): Int {
        if (pos >= dataBytes.size) {
            return -1
        }
        return dataBytes[pos++].toInt() and 0xFF
    }
}