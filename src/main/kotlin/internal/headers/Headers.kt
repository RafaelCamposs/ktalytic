package internal.headers

import exception.InvalidFieldLineException
import hasSuffix
import indexOf
import splitN
import trimSpace

var CRLF = "\r\n".toByteArray()

data class HeadersParseDto(
    val consumedBytes: Int,
    val done: Boolean
)

class Headers:  MutableMap<String, String> by mutableMapOf() {
    val internalMap = mutableMapOf<String, String>()

    override operator fun get(key: String): String? {
        return internalMap[key.lowercase()]
    }

    operator fun set(key: String, value: String): String? {
        val key = key.lowercase()
        if (internalMap[key] != null) {
            return internalMap.put(key, "${internalMap[key]}, $value")
        }
        return internalMap.put(key, value)
    }

    fun parse(data : ByteArray): Result<HeadersParseDto> {
        var read: Int = 0
        var done: Boolean = false
        while (true) {
            val separatorIndex = data.copyOfRange(read, data.size).indexOf(CRLF)
            if (separatorIndex == -1) {
                break
            }

            if (separatorIndex == 0) {
                done = true
                read += CRLF.size
                break
            }

            val (name, value) = parseHeader(data.copyOfRange(read, separatorIndex + read)).getOrThrow()

            read += separatorIndex + CRLF.size
            this[name] = value
        }
        return Result.success(
            HeadersParseDto(
                read,
                done
            )
        )
    }
}

fun parseHeader(fieldLine: ByteArray) : Result<Pair<String, String>> {
    val parts = fieldLine.splitN(":".toByteArray(), 2)

    if (parts.size != 2) {
        return Result.failure(InvalidFieldLineException())
    }

    val name = parts[0]

    if (!isToken(name)) {
        return Result.failure(InvalidFieldLineException())
    }

    val value = parts[1].trimSpace()

    if (name.hasSuffix(" ".toByteArray())) {
        return Result.failure(InvalidFieldLineException())
    }

    return Result.success(
        Pair(String(name), String(value))
    )
}

fun isToken(string: ByteArray): Boolean {
    if (string.isEmpty()) return false

    return string.all { byte ->
        val c = byte.toInt().toChar()
        c in 'a'..'z' ||
                c in 'A'..'Z' ||
                c in '0'..'9' ||
                c in "!#$%&'*+-.^_`|~"
    }
}