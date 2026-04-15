package ru.gr05307.net

import java.nio.channels.AsynchronousSocketChannel

class AsyncConnectedClient(private val socketChannel: AsynchronousSocketChannel) {

    companion object {
        private val clients = mutableListOf<AsyncConnectedClient>()
    }
    private val communicator = Communicator(socketChannel)
    private var username : String? = null

    init{
        communicator.addDataListener { parseData(it) }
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

    fun sendData(data: String) = communicator.sendData("${InfoType.MESSAGE}:$data")
    fun stop() = communicator.stop()

}
