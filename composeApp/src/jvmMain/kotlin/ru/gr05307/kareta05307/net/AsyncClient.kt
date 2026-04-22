package ru.gr05307.kareta05307.net

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import ru.gr05307.net.ActionCompletionHandler
import ru.gr05307.net.AsyncCommunicator
import ru.gr05307.net.Communicator
import ru.gr05307.net.InfoType
import java.net.InetSocketAddress
import java.net.Socket
import java.nio.channels.AsynchronousSocketChannel
import java.nio.channels.SocketChannel
import kotlin.concurrent.thread

class AsyncClient(
    host: String = "127.0.0.1",
    port: Int = 5307,
) {
    private val messageListeners: MutableList<(String, String) -> Unit> = mutableListOf()
    private val infoListeners: MutableList<(String, InfoType) -> Unit> = mutableListOf()
    private lateinit var communicator: AsyncCommunicator
    private val socketChannel = AsynchronousSocketChannel.open()
    private val scope = CoroutineScope(Dispatchers.IO)

    val isActive: Boolean
        get() = communicator.isActive


    init{
        scope.launch {
            suspendCancellableCoroutine { continuation ->
                socketChannel.connect(InetSocketAddress(host, port), null, ActionCompletionHandler(continuation))
            }
            communicator = AsyncCommunicator(socketChannel)
            //communicator.addDataListener(::parseData)
            communicator.addDataListener { parseData(it) }
        }
    }

    fun addMessageListener(listener: (String, String) -> Unit) {
        messageListeners.add(listener)
    }

    fun removeMessageListener(listener: (String, String) -> Unit) {
        messageListeners.remove(listener)
    }

    fun addInfoListener(listener: (String, InfoType) -> Unit) {
        infoListeners.add(listener)
    }

    fun removeInfoListener(listener: (String, InfoType) -> Unit) {
        infoListeners.remove(listener)
    }

    fun sendData(data: String) {
        scope.launch {
            communicator.sendData(data)
        }
    }

    fun parseData(data: String) {
        println("Parsing data: $data")
        val msg = data.split(":", limit = 2)
        val type = InfoType.valueOf(msg[0])
        when (type) {
            InfoType.INFORMATION,
            InfoType.WARNING,
            InfoType.ERROR -> infoListeners.forEach {it(msg[1], type)}
            InfoType.MESSAGE -> {
                println(data)
                val authMsg = msg[1].split(":", limit = 2)
                messageListeners.forEach { it(authMsg[0], authMsg[1]) }
            }
        }
    }

    fun start() {
        communicator.start()
    }

    fun stop() {
        communicator.stop()
    }

}