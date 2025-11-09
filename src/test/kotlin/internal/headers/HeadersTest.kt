package internal.headers

import exception.InvalidFieldLineException
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.assertThrows
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class HeadersTest {
    @Test
    fun `valid single header`() {
        val headers = Headers()
        val data = "Host: localhost:42069\r\nUser-Agent:      Axios\r\n\r\n".toByteArray()
        val result = headers.parse(data).getOrThrow()

        assertNotNull(headers)
        assertEquals("localhost:42069", headers.get("HOST"))
        assertEquals("Axios", headers.get("user-Agent"))
        assertEquals(49, result.consumedBytes)
        assertTrue(result.done)
    }

    @Test
    fun `valid multi header`() {
        val headers = Headers()
        val data = "Host: localhost:42069\r\nUser-Agent: Axios\r\nUser-Agent: py-request\r\n\r\n".toByteArray()
        val result = headers.parse(data).getOrThrow()

        assertNotNull(headers)
        assertEquals("localhost:42069", headers.get("HOST"))
        assertEquals("Axios, py-request", headers.get("user-Agent"))
        assertEquals(68, result.consumedBytes)
        assertTrue(result.done)
    }


    @Test
    fun `invalid spacing header`() {
        val headers = Headers()
        val data = "       Host : localhost:42069       \r\n\r\n".toByteArray()
        val result = assertThrows<InvalidFieldLineException> {
            headers.parse(data)
        }
    }

    @Test
    fun `invalid header token`() {
        val headers = Headers()
        val data = "H@st: localhost:42069\r\n\r\n".toByteArray()
        val result = assertThrows<InvalidFieldLineException> {
            headers.parse(data)
        }
    }
}
