package com.opensociety.sparrow.fragments

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import android.view.animation.AnimationUtils
import android.widget.EditText
import android.widget.FrameLayout
import com.opensociety.sparrow.R
import com.opensociety.sparrow.adapters.Message_Adapter
import com.opensociety.sparrow.animation.CustomItemAnimator
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.databinding.FragmentMessageBinding
import com.opensociety.sparrow.inboxdata.Chat
import com.opensociety.sparrow.inboxdata.DataModel
import com.opensociety.sparrow.onboard.CompleteRegistrationActivity
import com.opensociety.sparrow.storage.AppDatabase
import com.opensociety.sparrow.storage.ChatMessageDao
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

@AndroidEntryPoint
class MessageFragment : Fragment() {

    private lateinit var binding: FragmentMessageBinding
    private lateinit var adapter: Message_Adapter
    private val chatList = ArrayList<Chat>()
    private lateinit var currentUserName: String
    private lateinit var chatMessageDao: ChatMessageDao

    @Inject
    lateinit var apiService: ApiService

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        if (TokenManager.getToken().isNullOrEmpty()) {
            Log.d("ProfileFragment", "No JWT token found. Redirecting to CompleteRegistrationActivity.")
            startActivity(Intent(requireContext(), CompleteRegistrationActivity::class.java))
            activity?.finish() // Optional: finish current activity to prevent back navigation
            return FrameLayout(requireContext()) // Return an empty view since we're navigating away
        }
        binding = FragmentMessageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Load and start fade-in animation
//        val fadeIn = AnimationUtils.loadAnimation(requireContext(), R.anim.fade_in)
//        binding.messageCd.startAnimation(fadeIn)

        val otherUserId = arguments?.getString("otherUserId")
        val username = arguments?.getString("username")

        // Use otherUserId and username to fetch chats or display user-specific data
        if (!otherUserId.isNullOrEmpty()) {
            fetchChats()
        }
        val db = AppDatabase.getDatabase(requireContext())
        chatMessageDao = db.chatMessageDao()


        setupRecyclerView()
        setupSearchView()
//        setupPaymentButton()
        fetchChats()

        // Set custom item animator
        binding.rv.itemAnimator = CustomItemAnimator()
    }

    override fun onResume() {
        super.onResume()
        // Refresh the data when the fragment becomes visible
        fetchChats()
    }

    private fun setupRecyclerView() {
        adapter = Message_Adapter(requireContext(), chatList, chatMessageDao)
        binding.rv.layoutManager = LinearLayoutManager(requireContext())
        binding.rv.adapter = adapter
    }

    // Function to set up the search functionality
    private fun setupSearchView() {
        // Access the EditText inside SearchView and add TextWatcher
        val searchEditText = binding.searchView.findViewById<EditText>(androidx.appcompat.R.id.search_src_text)

        searchEditText?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter.filter(s)  // Filter the chat list
            }

            override fun afterTextChanged(s: Editable?) {}
        })
    }


    private fun fetchChats() {
        apiService.getUserChats().enqueue(object : Callback<DataModel> {
            override fun onResponse(call: Call<DataModel>, response: Response<DataModel>) {
                if (response.isSuccessful) {
                    val chatData = response.body()?.data
//                    currentUserName = chatData?.username ?: ""
//                    chatList.clear()
//                    chatList.addAll(chatData?.chats ?: emptyList())

                    // Process each chat and extract the other username from the "id" field
                    val currentUser = chatData?.username ?: ""
                    Log.d("MessageFragment", "Current user: $currentUser")
                    chatList.clear()
                    chatData?.chats?.forEach { chat ->
                        // Extract the other username from the chat ID
                        val chatId = chat.id
                        val chatMembers = chatId.split("-")
                        val otherUserName = if (chatMembers[0] == currentUser) chatMembers[1] else chatMembers[0]

                        val username = chatData.username
                        Log.d("MessageFragment", "user: $username")
                        // Set the extracted username to currentUserName
                        currentUserName = username
                        Log.d("MessageFragment", "Current user name: $currentUserName")
                        // Add chat to chat list
                        chatList.add(chat)
                    }

                    // Sort chats by timestamp in descending order
                    chatList.sortByDescending { chat ->
                        chat.data.lastMessage?.timestamp?._seconds ?: 0
                    }

                    adapter.updateUsername(currentUserName)
                    adapter.notifyDataSetChanged()
                } else {
                    Log.e("MessageFragment", "Failed to get user chats: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<DataModel>, t: Throwable) {
                Log.e("MessageFragment", "Error: ${t.message}")
            }
        })
    }
}







