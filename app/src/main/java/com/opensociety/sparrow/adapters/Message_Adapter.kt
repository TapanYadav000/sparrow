package com.opensociety.sparrow.adapters

import android.content.Context
import android.content.Intent
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Filter
import android.widget.Filterable
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.opensociety.sparrow.databinding.ItemMessageBinding
import com.opensociety.sparrow.R
import com.opensociety.sparrow.chats.ChatActivity
import com.opensociety.sparrow.inboxdata.Chat
import com.opensociety.sparrow.storage.ChatMessageDao
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class Message_Adapter(
    private val context: Context,
    private val chatList: List<Chat>,
    private  var chatMessageDao: ChatMessageDao
) : RecyclerView.Adapter<Message_Adapter.ViewHolder>(), Filterable {

    private var currentUserName: String = ""
    private var chatListFiltered: List<Chat> = chatList


    inner class ViewHolder(val binding: ItemMessageBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemMessageBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        // Use chatListFiltered instead of chatList
        val chat = chatListFiltered[position]
        // Check if chat members contain any member besides the current user
        val otherMember = chat.data.members.firstOrNull { it.username != currentUserName }

        Log.d("MessageAdapter", "Other member found: $otherMember")
        Log.d("MessageAdapter", "Current UserName found: ${currentUserName}")
        Log.d("MessageAdapter", "username found: ${chat.data.members.map { it.username }}")

        // Add more logging to debug the current members of the chat
        Log.d("MessageAdapter", "Current chat ID: ${chat.id}, Members: ${chat.data.members.map { it.username }}")

        if (otherMember == null) {
            Log.w("MessageAdapter", "No other member found in chat for current user: $currentUserName")
        }

        holder.binding.username.text = otherMember?.name ?: chat.data.name
        Glide.with(context)
            .load(
                otherMember?.mainPhotoUrl ?: R.drawable.user
            )  // Use default placeholder if no photo URL
            .placeholder(R.drawable.user)
            .into(holder.binding.profileImage)

        // Set the last message preview and timestamp
        // Handle the last message
        CoroutineScope(Dispatchers.Main).launch {
            val lastMessage = chatMessageDao.getLastMessageByChatId(chat.id)
            if (lastMessage != null) {
                holder.binding.messagePreview.text = lastMessage.message

                // Convert the timestamp to displayable time ago format
                val messageTime = getTimeAgo(lastMessage.timestamp.toLong())
                holder.binding.messageTime.text = messageTime
            } else {
                holder.binding.messagePreview.text = "No messages yet"
                holder.binding.messageTime.text = ""
            }
        }


        holder.itemView.setOnClickListener {
            val intent = Intent(context, ChatActivity::class.java).apply {
                putExtra("userName", otherMember?.username)  // Pass the other user's name
                putExtra(
                    "userPhotoUrl",
                    otherMember?.mainPhotoUrl
                )  // Pass the other user's photo URL
                putExtra("chatId", chat.id)
                putExtra("members", Gson().toJson(chat.data.members)) // Serialize members to JSON
                putExtra("currentUserName", currentUserName)
                putExtra("name", otherMember?.name)
                putExtra("othermembername",otherMember?.username)
            }
            Log.d("MessageAdapter", "Launching ChatActivity with chatId: ${chat.id} and other member: ${otherMember?.username}")
            Log.d(
                "Message_Adapter",
                "Launching ChatActivity with chatId: ${chat.id} }"
            )
            Log.d(
                "Message_Adapter",
                "Launching ChatActivity with chatId: ${chat.id} and members: ${chat.data.members.map { it.name }}"
            )
            context.startActivity(intent)
            Log.d(
                "Message_Adapter",
                "Launching ChatActivity with chatId: ${otherMember?.username} }"
            )
        }
        // Apply fade-in animation to each item
        holder.itemView.alpha = 0f
        holder.itemView.animate().alpha(1f).setDuration(200).start()
    }

    override fun getItemCount(): Int {
        // Return the size of the filtered list
        return chatListFiltered.size
    }

    fun updateUsername(username: String) {
        Log.d("Message_Adapter", "Updating current username to: $username")
        currentUserName = username
    }

    // Utility function to calculate the time ago string
    private fun getTimeAgo(timestamp: Long): String {
        if (timestamp <= 0) return "Let's Chat"


        val currentTimeMillis = System.currentTimeMillis()
        val timeDiffMillis = currentTimeMillis - timestamp // Difference in milliseconds

        val minutes = timeDiffMillis / (1000 * 60)
        val hours = timeDiffMillis / (1000 * 60 * 60)
        val days = timeDiffMillis / (1000 * 60 * 60 * 24)

        return when {
            minutes < 60 -> "$minutes min ago"
            hours < 24 -> "$hours h ago"
            else -> "$days d ago"
        }
    }

    override fun getFilter(): Filter {
        return object : Filter() {
            override fun performFiltering(constraint: CharSequence?): FilterResults {
                val charString = constraint?.toString() ?: ""
                chatListFiltered = if (charString.isEmpty()) {
                    chatList
                } else {
                    chatList.filter {
                        it.data.members.any { member ->
                            member.name.contains(charString, ignoreCase = true)
                        }
                    }
                }
                val filterResults = FilterResults()
                filterResults.values = chatListFiltered
                return filterResults
            }

            override fun publishResults(constraint: CharSequence?, results: FilterResults?) {
                // Cast the filtered results back to a list of Chat objects
                chatListFiltered = results?.values as List<Chat>
                notifyDataSetChanged()  // Notify the adapter of changes
            }
        }
    }
}







