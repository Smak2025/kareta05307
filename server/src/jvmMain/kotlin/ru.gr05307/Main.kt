package ru.gr05307

import ru.gr05307.net.AsyncServer

fun main() {
    println("Server started...")
    MainViewModel(AsyncServer(5307)).start()
}