package com.opensociety.sparrow.chatextensions

import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.chats.ChatActivity

class ChatHistoryHelper(private val activity: ChatActivity, private val apiService: ApiService) {
//
//    fun fetchChatHistory(chatId: String) {
//        activity.lifecycleScope.launch {
//            try {
//                val response = apiService.getChatHistory(chatId, page = 1)
//                if (response.isSuccessful) {
//                    response.body()?.let { chatHistoryResponse ->
//                        activity.setupChatMessages(chatHistoryResponse.data.reversed().map {
//                            ChatMessage(it.data.sender, it.data.content)
//                        })
//                    }
//                } else {
//                    Log.e("ChatHistoryHelper", "Failed to fetch chat history: ${response.message()}")
//                }
//            } catch (e: Exception) {
//                Log.e("ChatHistoryHelper", "Error: ${e.message}")
//            }
//        }
//    }
}
