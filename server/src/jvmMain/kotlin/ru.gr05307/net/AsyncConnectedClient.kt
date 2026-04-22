package ru.gr05307.net

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.nio.channels.AsynchronousSocketChannel

class AsyncConnectedClient(private val socketChannel: AsynchronousSocketChannel) {

    companion object {
        private val clients = mutableListOf<AsyncConnectedClient>()
    }
    private val communicator = AsyncCommunicator(socketChannel)
    private val scope = CoroutineScope(Dispatchers.IO)
    private var username : String? = null

    init{
        communicator.addDataListener {
            println("Server data received: $it")
            parseData(it)
        }
        clients.add(this)
        sendData("${InfoType.INFORMATION}:Введите своё имя")
    }
    private fun parseData(data: String) {
        if (username == null) {
            if (! clients.any { it.username == data })
                username = data
            else {
                sendData("${InfoType.WARNING}:Такое имя уже использовано.Введите другое имя.")
            }

        }
        else
            clients.forEach { it.sendData("${InfoType.MESSAGE}:$username: $data") }
    }
    fun start() = communicator.start()

    fun sendData(data: String) = scope.launch {
        communicator.sendData(data)
    }

    fun stop() = communicator.stop()

}
