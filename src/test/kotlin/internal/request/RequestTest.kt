package internal.request

import util.ChunkReader
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class RequestTest {

    @Test
    fun `should successfully create Request from GET request`() {
        val chunkReader = ChunkReader(
            data = "GET / HTTP/1.1\r\nHost: localhost:42069\r\nUser-Agent: curl/7.81.0\r\nAccept:*/*\r\n\r\n ",
            numBytesPerRead = 3
        )
        val result = requestFromStream(
            chunkReader
        )
        require(result.isSuccess)
        val parsedRequest = result.getOrThrow()
        assertEquals(
            parsedRequest.requestLine?.method, "GET"
        )
        assertEquals(
            parsedRequest.requestLine?.requestTarget, "/"
        )
        assertEquals(
            parsedRequest.requestLine?.httpVersion, "1.1"
        )
    }

    @Test
    fun `should successfully create Request from GET with path request`() {
        val chunkReader = ChunkReader(
            data = "GET /coffee HTTP/1.1\r\nHost: localhost:42069\r\nUser-Agent: curl/7.81.0\r\nAccept: */*\r\n\r\n ",
            numBytesPerRead = 1
        )

        val result = requestFromStream(
            chunkReader
        )
        require(result.isSuccess)
        val parsedRequest = result.getOrThrow()
        assertEquals(
            parsedRequest.requestLine?.method, "GET"
        )
        assertEquals(
            parsedRequest.requestLine?.requestTarget, "/coffee"
        )
        assertEquals(
            parsedRequest.requestLine?.httpVersion, "1.1"
        )
    }

    @Test
    fun `should parse standard headers correctly`() {
        val chunkReader = ChunkReader(
            data = "GET / HTTP/1.1\r\nHost: localhost:42069\r\nUser-Agent: curl/7.81.0\r\nAccept: */*\r\n\r\n ",
            numBytesPerRead = 3
        )
        val result = requestFromStream(chunkReader)
        require(result.isSuccess)
        val parsedRequest = result.getOrThrow()
        assertNotNull(parsedRequest)
        assertEquals("localhost:42069", parsedRequest.headers["host"])
        assertEquals("curl/7.81.0", parsedRequest.headers["user-agent"])
        assertEquals("*/*", parsedRequest.headers["accept"])
    }

    @Test
    fun `should fail on malformed header`() {
        val chunkReader = ChunkReader(
            data = "GET / HTTP/1.1\r\nHost localhost:42069\r\n\r\n",
            numBytesPerRead = 3
        )
        val result = requestFromStream(chunkReader)
        assertTrue(result.isFailure)
    }

    @Test
    fun `should parse standard POST body correctly`() {
        val chunkReader = ChunkReader(
            data = "POST /submit HTTP/1.1\r\n" +
                "Host: localhost:42069\r\n" +
                "Content-Length: 13\r\n" +
                "\r\n" +
                "hello world!\n",
            numBytesPerRead = 3
        )
        val result = requestFromStream(chunkReader)
        require(result.isSuccess)
        val parsedRequest = result.getOrThrow()
        assertNotNull(parsedRequest)
        assertEquals("hello world!\n", String(parsedRequest.body))
    }

    @Test
    fun `should fail when body is shorter than Content-Length`() {
        val chunkReader = ChunkReader(
            data = "POST /submit HTTP/1.1\r\n" +
                "Host: localhost:42069\r\n" +
                "Content-Length: 20\r\n" +
                "\r\n" +
                "partial content",
            numBytesPerRead = 3
        )
        val result = requestFromStream(chunkReader)
        assertTrue(result.isFailure)
    }
}