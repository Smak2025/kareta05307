package ru.gr05307.net

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.IOException
import java.net.InetSocketAddress
import java.nio.channels.AsynchronousServerSocketChannel
import kotlin.coroutines.suspendCoroutine

class AsyncServer(val port: Int) {

    private var serverSocket: AsynchronousServerSocketChannel? = null

    init{
        try {
            serverSocket = AsynchronousServerSocketChannel.open()
        } catch (e: IOException) {
            println(e.message)
        }
    }

    var isActive = false
        private set

    suspend fun start(){
        coroutineScope {
            launch(Dispatchers.IO) {
                serverSocket?.run{
                    bind(InetSocketAddress(port))
                    isActive = true
                    while (isActive) {
                        val socket = suspendCancellableCoroutine { continuation ->
                            accept(null, ActionCompletionHandler(continuation))
                        }
                        socket?.let{
                            println("Client connected")
                            AsyncConnectedClient(it).start()
                        }
                    }
                }
            }
        }
    }
}