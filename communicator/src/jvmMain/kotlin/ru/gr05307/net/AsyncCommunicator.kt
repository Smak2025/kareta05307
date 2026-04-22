package ru.gr05307.net

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import java.nio.ByteBuffer
import java.nio.channels.AsynchronousSocketChannel
import kotlin.coroutines.Continuation
import kotlin.coroutines.suspendCoroutine

class AsyncCommunicator (
    private val socket: AsynchronousSocketChannel
){
    var isActive = false
        private set

    private val communicatorScope = CoroutineScope(Dispatchers.IO)
    private val dataListeners = mutableListOf<(String)->Unit>()

    fun addDataListener(listener: (String)->Unit) {
        dataListeners.add(listener)
    }

    fun removeDataListener(listener: (String)->Unit) {
        dataListeners.remove(listener)
    }

    fun start(){
        communicatorScope.launch {
            println("Communicator started")
            isActive = true
            while (isActive) {
                try{
                    var capacity = Int.SIZE_BYTES
                    repeat(2) {
                        val buf = ByteBuffer.allocate(capacity)
                        println("Waiting for data")
                        do {
                            val result = suspendCancellableCoroutine {
                                socket.read(
                                    buf,
                                    null,
                                    ActionCompletionHandler(it)
                                )
                            }
                            println("Data received. Iteration $it")
                        } while (buf.position() < capacity)
                        buf.flip()
                        if (it == 0) {
                            capacity = buf.getInt()
                            println("Getting capacity: $capacity")
                        }
                        else {
                            val data = Charsets.UTF_8.decode(buf).toString()
                            dataListeners.forEach {
                                it(data)
                            }
                            println("Got: $data")
                        }
                    }
                } catch (_: Throwable) {
                    isActive = false
                }
            }
        }
    }

    suspend fun sendData(data: String) {
        println("Sending data: $data")
        val byteArray = data.toByteArray()
        val buf =  ByteBuffer.allocate(byteArray.size + Int.SIZE_BYTES)
        buf.putInt(byteArray.size)
        buf.put(byteArray)
        buf.flip()
        suspendCancellableCoroutine {
            socket.write(
                buf,
                null,
                ActionCompletionHandler(it)
            )
        }
        println("Data sended")
    }

    fun stop(){ isActive = false }
}