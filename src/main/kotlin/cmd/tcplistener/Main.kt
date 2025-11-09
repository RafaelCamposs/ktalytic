package cmd.tcplistener

import internal.request.requestFromStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket

fun main() {
    val serverSocket = ServerSocket(
        42069,
        50,
        InetAddress.getByName("0.0.0.0")
    )

    while ( true) {
        val clientSocket = serverSocket.accept()
        println("Connection accepted")
        val request = requestFromStream(clientSocket.getInputStream()).getOrThrow()
        println("Method: ${request.requestLine?.method}")
        println("Target: ${request.requestLine?.requestTarget}")
        println("Version: ${request.requestLine?.httpVersion}")
        request.headers.internalMap.map {
            println( "${it.key} : ${it.value}")
        }
        println("Body: ${String(request.body)}")
        clientSocket.close()
    }
}

