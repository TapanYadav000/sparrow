package com.opensociety.sparrow.chats

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.opensociety.sparrow.storage.ChatMessageEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatMessageViewModel @Inject constructor(
    private val repository: ChatMessageRepository
) : ViewModel() {
    private val _messages = MutableLiveData<List<ChatMessageEntity>>()
    val messages: LiveData<List<ChatMessageEntity>> = _messages

    // Fetch messages and update LiveData
    fun loadMessages() {
        viewModelScope.launch {
            val messages = repository.getMessages()
            _messages.postValue(messages)
        }
    }

    // Insert new message
    fun insertMessage(message: ChatMessageEntity) {
        viewModelScope.launch {
            repository.insertMessage(message)
            loadMessages() // Refresh the message list after inserting
        }
    }

    // Update message status
    fun updateMessageStatus(localMessageId: String, serverMessageId: String?, status: String) {
        viewModelScope.launch {
            repository.updateMessageStatus(localMessageId, serverMessageId, status)
            loadMessages() // Refresh the message list after updating
        }
    }
}
