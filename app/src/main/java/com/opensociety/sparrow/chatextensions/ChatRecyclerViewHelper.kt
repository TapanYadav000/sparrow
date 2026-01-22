package com.opensociety.sparrow.chatextensions

import android.view.inputmethod.InputMethodManager
import androidx.recyclerview.widget.RecyclerView
import com.opensociety.sparrow.chats.Attachment
import com.opensociety.sparrow.chats.ChatMessageDetails

class ChatRecyclerViewHelper(
    private val chatMessageDetailsList: List<ChatMessageDetails>,
    private val currentUserName: String,
    private val downloadClickListener: (List<Attachment.Image>) -> Unit,
    private val chatRecyclerView: RecyclerView,
    private val inputMethodManager: InputMethodManager
) {
//
//    fun setupRecyclerView() {
//        val chatAdapter = ChatAdapter(
//            chatMessageDetailsList,
//            currentUserName,
//            imageClickListener = null,
//            downloadClickListener = downloadClickListener
//        )
//
//        val layoutManager = LinearLayoutManager(chatRecyclerView.context).apply {
//            stackFromEnd = true
//            reverseLayout = true
//        }
//
//        chatRecyclerView.apply {
//            this.layoutManager = layoutManager
//            this.adapter = chatAdapter
//        }
//
//        Log.d("ChatActivity", "RecyclerView set up with ${chatMessageDetailsList.size} messages.")
//
//        chatRecyclerView.post {
//            chatRecyclerView.scrollToPosition(chatAdapter.itemCount - 1)
//        }
//    }
}

