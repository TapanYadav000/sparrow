package com.opensociety.sparrow.calls

import android.util.Log
import com.opensociety.sparrow.api.ApiService
import javax.inject.Inject
import io.socket.client.IO
import io.socket.client.Socket
import java.net.URISyntaxException

class ChatSocketManager @Inject constructor(
    private val apiService: ApiService
) {
    private lateinit var socket: Socket

    fun initiateSocketConnection(chatId: String) {
        // Initialize socket connection here
        try {
            socket = IO.socket("your_socket_url") // Replace with your socket URL
            socket.connect()
            socket.on("new_message") { args ->
                // Handle incoming messages
                handleIncomingMessage(args)
            }
        } catch (e: URISyntaxException) {
            Log.e("ChatSocketManager", "URISyntaxException: ${e.message}")
        }
    }

    fun sendMessage(message: String, chatId: String) {
        // Emit a message to the server
        socket.emit("send_message", message, chatId)
    }

    private fun handleIncomingMessage(args: Array<Any>) {
        // Parse incoming message and notify listeners (like ChatActivity)
        // You can use an interface or event bus to communicate with the activity
    }

    fun disconnect() {
        if (::socket.isInitialized && socket.connected()) {
            socket.disconnect()
        }
    }
}
