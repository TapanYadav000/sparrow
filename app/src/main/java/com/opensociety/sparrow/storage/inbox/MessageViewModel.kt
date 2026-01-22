package com.opensociety.sparrow.storage.inbox

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.inboxdata.DataModel
import com.opensociety.sparrow.inboxdata.LastMessage
import com.opensociety.sparrow.inboxdata.MessageContent
import com.opensociety.sparrow.storage.AppDatabase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response


@HiltViewModel
class MessageViewModel @Inject constructor(
    private val apiService: ApiService,
    private val database: AppDatabase
) : ViewModel() {

    private val _chatListLiveData = MutableLiveData<List<com.opensociety.sparrow.inboxdata.Chat>>()
    val chatListLiveData: LiveData<List<com.opensociety.sparrow.inboxdata.Chat>> = _chatListLiveData

    private val _errorLiveData = MutableLiveData<String>()
    val errorLiveData: LiveData<String> = _errorLiveData

    fun fetchChats() {
        Log.d("MessageViewModel", "Fetching chats from API")
        apiService.getUserChats().enqueue(object : Callback<DataModel> {
            override fun onResponse(call: Call<DataModel>, response: Response<DataModel>) {
                if (response.isSuccessful) {
                    val chatData = response.body()?.data
                    val chats = chatData?.chats ?: emptyList()

                    Log.d("MessageViewModel", "Chats fetched from API: $chats")

                    // Save chats and messages to the database
                    viewModelScope.launch {
                        chats.forEach { chat ->
                            val dbChat = mapApiChatToDbChat(chat)
                            Log.d("MessageViewModel", "Saving chat to DB: $dbChat")

                            try {
                                database.chatDao().insertChat(dbChat)
                                Log.d("MessageViewModel", "Chat saved successfully: $dbChat")
                            } catch (e: Exception) {
                                Log.e("MessageViewModel", "Error saving chat to DB: ${e.message}")
                            }
                            // Handle lastMessage as a single LastMessage object
                            chat.data.lastMessage?.let { lastMessage ->
                                val message = mapLastMessageToMessage(lastMessage, chat.id)
                                Log.d("MessageViewModel", "Saving last message to DB: $message")
                                database.messageDao().insertMessage(message)
                            }
                        }
                        Log.d("MessageViewModel", "Chats and messages saved to DB, now fetching from DB")
                        fetchChatsFromDatabase() // Fetch from the database after saving
                    }
                } else {
                    Log.e("MessageViewModel", "API response unsuccessful: ${response.code()}")
                    fetchChatsFromDatabase()
                }
            }

            override fun onFailure(call: Call<DataModel>, t: Throwable) {
                Log.e("MessageViewModel", "API call failed: ${t.message}")
                _errorLiveData.postValue(t.message)
                fetchChatsFromDatabase() // Fetch from database if API fails
            }
        })
    }

    // Mapper function to convert API LastMessage to Database Message
    private fun mapLastMessageToMessage(lastMessage: LastMessage, chatId: String): Message {
        return Message(
            id = lastMessage.id ?: "", // Ensure non-null ID
            chatId = chatId,
            content = when (lastMessage.content) {
                is MessageContent.Text -> lastMessage.content.content
                is MessageContent.ComplexContent -> lastMessage.content.content // Adjust based on your logic
            },
            timestamp = lastMessage.timestamp?._seconds ?: 0
        )
    }


    // Mapper function to convert API Chat to Database Chat
    private fun mapApiChatToDbChat(apiChat: com.opensociety.sparrow.inboxdata.Chat): com.opensociety.sparrow.storage.inbox.Chat {
        Log.d("MessageViewModel", "Mapping API chat to DB chat: ${apiChat.id}")
        return com.opensociety.sparrow.storage.inbox.Chat(
            id = apiChat.id,
            name = apiChat.data.name ?: "Unknown Chat",  // Default name if null
            lastMessage = apiChat.data.lastMessage?.content?.let { (it as? MessageContent.Text)?.content ?: it.toString() } ?: "No message",  // Ensure lastMessage content is extracted
            lastMessageTimestamp = apiChat.data.lastMessage?.timestamp?._seconds ?: 0  // Ensure timestamp is extracted
        ).also {
            Log.d("MessageViewModel", "Mapped API chat to DB chat: $it")
        }
    }

    private fun fetchChatsFromDatabase() {
        viewModelScope.launch {
            Log.d("MessageViewModel", "Fetching chats from database")
            val dbChats = database.chatDao().getAllChats().value ?: emptyList()
            Log.d("MessageViewModel", "Chats fetched from DB: $dbChats")
            val mappedChats = dbChats.map { mapDbChatToApiChat(it) } // Map DB Chat to API Chat
            Log.d("MessageViewModel", "Mapped chats for UI: $mappedChats")
            _chatListLiveData.postValue(mappedChats)
        }
    }

    private fun mapDbChatToApiChat(dbChat: com.opensociety.sparrow.storage.inbox.Chat): com.opensociety.sparrow.inboxdata.Chat {
        Log.d("MessageViewModel", "Mapping DB chat to API chat: ${dbChat.id}")
        return com.opensociety.sparrow.inboxdata.Chat(
            id = dbChat.id,
            data = com.opensociety.sparrow.inboxdata.ChatDetail(
                name = dbChat.name,
                members = emptyList(), // Replace with actual logic to fetch members if needed
                timestamp = com.opensociety.sparrow.inboxdata.Timestamp(
                    _seconds = dbChat.lastMessageTimestamp / 1000,
                    _nanoseconds = (dbChat.lastMessageTimestamp % 1000).toInt() * 1000000
                ),
                lastMessage = com.opensociety.sparrow.inboxdata.LastMessage(
                    id = "", // Default or actual ID if available
                    attachment = emptyList(), // Provide default or actual attachments
                    chatId = dbChat.id, // Add if needed
                    sender = "", // Default or actual sender if available
                    content = MessageContent.Text(dbChat.lastMessage),
                    receiver = "",
                    timestamp = com.opensociety.sparrow.inboxdata.Timestamp(
                        _seconds = dbChat.lastMessageTimestamp / 1000,
                        _nanoseconds = (dbChat.lastMessageTimestamp % 1000).toInt() * 1000000
                    )
                )
            )
        ).also {
                Log.d("MessageViewModel", "Mapped DB chat to API chat: $it")
            }
    }

}






