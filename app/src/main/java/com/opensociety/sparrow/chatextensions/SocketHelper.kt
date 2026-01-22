package com.opensociety.sparrow.chatextensions

import com.opensociety.sparrow.chats.ChatActivity

class SocketHelper(private val activity: ChatActivity) {

//    private lateinit var socket: Socket
//
//    fun initiateSocketConnection(chatId: String) {
//        val token = TokenManager.getToken()
//        val opts = IO.Options().apply {
//            auth = mapOf("token" to token)
//        }
//
//        try {
//            socket = IO.socket("https://your-socket-url", opts)
//        } catch (e: URISyntaxException) {
//            Log.e("SocketHelper", "URISyntaxException: ${e.message}")
//            return
//        }
//
//        socket.on(Socket.EVENT_CONNECT) {
//            Log.d("SocketHelper", "Socket connected")
//        }.on(Socket.EVENT_DISCONNECT) {
//            Log.d("SocketHelper", "Socket disconnected")
//        }.on(Socket.EVENT_CONNECT_ERROR) { args ->
//            val error = args[0] as? Throwable
//            Log.e("SocketHelper", "Socket connection error: ${error?.message}")
//        }.on("NEW_MESSAGE") { args ->
//            val data = args[0] as? JSONObject
//            data?.let {
//                val receivedChatId = it.optString("chatId", "")
//                val messageObject = it.optJSONObject("message")
//                val messageContent = messageObject?.optString("content", "")
//                val sender = messageObject?.optJSONObject("sender")?.optString("username", "Unknown") ?: "Unknown"
//
//                if (receivedChatId == chatId) {
//                    activity.runOnUiThread {
//                        activity.receiveMessage(sender, messageContent)
//                    }
//                }
//            }
//        }
//
//        socket.connect()
//    }
//
//    fun sendMessage(message: String, chatId: String, members: List<Member>) {
//        if (message.isBlank() || chatId.isBlank() || members.isEmpty()) return
//
//        val memberUsernames = members.map { it.name }
//        val messageData = JSONObject().apply {
//            put("message", message)
//            put("chatId", chatId)
//            put("members", JSONArray(memberUsernames))
//        }
//
//        socket.emit("NEW_MESSAGE", messageData)
//        activity.addChatMessage(ChatMessage("Me", message))
//    }
}
