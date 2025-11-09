package internal.request

import exception.InvalidBodyLengthException
import exception.InvalidRequestLineException
import exception.UnsupportedHTTPVersionException
import split
import indexOf
import internal.headers.Headers
import java.io.ByteArrayOutputStream
import java.io.InputStream

class Request (
    var requestLine : RequestLine? = null,
    var headers: Headers = Headers(),
    var body: ByteArray,
    var state: ParserState
) {
    fun isDone(): Boolean {
        return this.state == ParserState.DONE || this.state == ParserState.ERROR
    }

    fun parse(data: ByteArray): Result<Int> {
        var read = 0
        while (true) {
            val currentData = data.copyOfRange(read, data.size)
            if (currentData.isEmpty()) {
                break
            }
            when(this.state) {
                ParserState.INITIALIZED -> {
                    val result = parseRequestLine(currentData)
                    if (result.isFailure) {
                        this.state = ParserState.ERROR
                        break
                    }
                    val requestLineParser = result.getOrThrow()
                    if  (requestLineParser.consumedBytes == 0)
                        break
                    this.requestLine = requestLineParser.requestLine
                    read += requestLineParser.consumedBytes
                    this.state = ParserState.HEADERS
                }
                ParserState.HEADERS -> {
                    val result = this.headers.parse(currentData)

                    if (result.isFailure) {
                        this.state = ParserState.ERROR
                        break
                    }

                    val headersParser = result.getOrThrow()

                    if  (headersParser.consumedBytes == 0) {
                        return Result.success(read)
                    }
                    read += headersParser.consumedBytes

                    if (headersParser.done) {
                        this.state = ParserState.BODY
                    }
                }
                ParserState.BODY -> {
                    val contentLength = this.headers["Content-Length"]?.toInt() ?: 0
                    if (contentLength == 0) {
                        this.state = ParserState.DONE
                        break
                    }

                    val remaining =
                        (contentLength - this.body.size).coerceAtMost(currentData.size)
                    this.body += currentData.sliceArray(0..<remaining)
                    read += remaining

                    if (body.size > contentLength) {
                        return Result.failure(InvalidBodyLengthException())
                    }

                    if (this.body.size == contentLength) {
                        this.state = ParserState.DONE
                        break
                    }

                    return Result.success(read)
                }
                ParserState.DONE -> {
                    break
                }
                ParserState.ERROR -> {
                    break
                }
            }
        }
        return Result.success(read)
    }
}

data class RequestLine(
    val httpVersion: String,
    val requestTarget: String,
    val method: String
)

data class RequestLineParser(
    val requestLine: RequestLine?,
    val consumedBytes: Int
)

fun requestFromStream(inputStream: InputStream): Result<Request> {
    return runCatching {
        val request =  Request(
            state = ParserState.INITIALIZED,
            body = ByteArray(0)
        )

        val buffer = ByteArray(1024)
        val accumulated = ByteArrayOutputStream()
        var read = 0
        inputStream.use { input ->
            var bytesRead: Int
            while(input.read(buffer).also { bytesRead = it } != -1) {
                if (bytesRead > 0) {
                    accumulated.write(buffer, 0, bytesRead)

                    val accumulatedData = accumulated.toByteArray()
                    val result = request.parse(accumulatedData.sliceArray(read..<accumulatedData.size))
                    read += result.getOrThrow()
                    if (result.isSuccess && request.isDone()) {
                        break
                    }
                }
            }
        }

        // Check if request completed successfully
        if (!request.isDone() || request.state == ParserState.ERROR) {
            return Result.failure(Exception("Incomplete or invalid request"))
        }

        return Result.success(
            request
        )
    }
}

val SEPARATOR = "\r\n".toByteArray()

fun parseRequestLine(data: ByteArray): Result<RequestLineParser> {
    val separatorIndex = data.indexOf(SEPARATOR)
    if (separatorIndex == -1) {
        return Result.success(
            RequestLineParser(
                null,
                consumedBytes = 0
            )
        )
    }
    val startData = data.copyOfRange(0, separatorIndex)
    val read = separatorIndex + SEPARATOR.size

    val splitData = startData.split(" ".toByteArray())

    val dataParts = if (splitData.size == 3) {
        splitData
    } else return Result.failure(
        InvalidRequestLineException()
    )

    val httpParts = dataParts[2].split("/".toByteArray())

    if (isInvalidHTTPPart(httpParts)) {
        return Result.failure(
            UnsupportedHTTPVersionException()
        )
    }

    val requestLine = RequestLine(
        String(httpParts[1]),
        String(dataParts[1]),
        String(dataParts[0])
    )

    return Result.success(
        RequestLineParser(
            requestLine = requestLine,
            consumedBytes = read
        )
    )
}

fun isInvalidHTTPPart(httpParts: List<ByteArray>): Boolean {
    return httpParts.size != 2 ||
            String(httpParts[0]) != "HTTP" ||
            String(httpParts[1]) != "1.1"
}


