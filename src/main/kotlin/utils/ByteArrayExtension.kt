fun ByteArray.indexOf(pattern: ByteArray, startIndex: Int = 0): Int {
    if (pattern.isEmpty()) return startIndex
    if (startIndex > this.size - pattern.size) return -1

    outer@ for (i in startIndex..this.size - pattern.size) {
        for (j in pattern.indices) {
            if (this[i + j] != pattern[j]) {
                continue@outer
            }
        }
        return i
    }
    return -1
}


fun ByteArray.split(separator: ByteArray): List<ByteArray> {
    if (separator.isEmpty()) return listOf(this)

    val result = mutableListOf<ByteArray>()
    var start = 0
    var index = this.indexOf(separator, start)

    while (index != -1) {
        result.add(this.copyOfRange(start, index))
        start = index + separator.size
        index = this.indexOf(separator, start)
    }

    result.add(this.copyOfRange(start, this.size))

    return result
}

fun ByteArray.splitN(separator: ByteArray, n: Int): List<ByteArray> {
    when {
        n == 0 -> return emptyList()
        n < 0 -> return this.split(separator)
        separator.isEmpty() -> return listOf(this)
    }

    val result = mutableListOf<ByteArray>()
    var start = 0
    var index = this.indexOf(separator, start)

    while (index != -1 && result.size < n - 1) {
        result.add(this.copyOfRange(start, index))
        start = index + separator.size
        index = this.indexOf(separator, start)
    }

    result.add(this.copyOfRange(start, this.size))

    return result
}

fun ByteArray.trimSpace(): ByteArray {
    var start = 0
    var end = this.size

    while (start < end && this[start].toInt().toChar().isWhitespace()) {
        start++
    }

    while (end > start && this[end - 1].toInt().toChar().isWhitespace()) {
        end--
    }

    return this.copyOfRange(start, end)
}

fun ByteArray.hasSuffix(suffix: ByteArray): Boolean {
    if (suffix.size > this.size) return false

    val offset = this.size - suffix.size
    for (i in suffix.indices) {
        if (this[offset + i] != suffix[i]) {
            return false
        }
    }
    return true
}

fun ByteArray.indexOfSubarray(subarray: ByteArray, startIndex: Int = 0): Int {
    outer@ for (i in startIndex..this.size - subarray.size) {
        for (j in subarray.indices) {
            if (this[i + j] != subarray[j]) continue@outer
        }
        return i
    }
    return -1
}