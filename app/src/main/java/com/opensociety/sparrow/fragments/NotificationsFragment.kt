package com.opensociety.sparrow.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import com.opensociety.sparrow.OtherUserProfileActivity
import com.opensociety.sparrow.R
import com.opensociety.sparrow.notifications.data.Notification
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.FragmentNotificationBinding
import com.opensociety.sparrow.notifications.NotificationAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NotificationsFragment : Fragment() {

    private lateinit var binding: FragmentNotificationBinding
    private lateinit var notificationAdapter: NotificationAdapter
    private lateinit var notificationsRecyclerView: RecyclerView


    @Inject
    lateinit var apiService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("NotificationFragment", "onCreate: Fragment created")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d("NotificationFragment", "onCreateView: Inflating layout")
        binding = FragmentNotificationBinding.inflate(inflater, container, false)

        notificationsRecyclerView = binding.notificationsRecyclerView

        Log.d("NotificationFragment", "onCreateView: Fetching notifications")
        fetchNotifications()


        return binding.root
    }

    private fun fetchNotifications() {
        Log.d("NotificationFragment", "fetchNotifications: Making API call")
        lifecycleScope.launch {
            try {
                val response = apiService.getUserNotifications()
                Log.d(
                    "NotificationFragment",
                    "fetchNotifications: API response received: ${response.body()}"
                )
                if (response.isSuccessful) {
                    val notifications = response.body()?.data ?: emptyList()
                    Log.d(
                        "NotificationFragment",
                        "fetchNotifications: Notifications fetched, size: ${notifications.size}"
                    )
                    setupRecyclerView(notifications)

                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e(
                        "NotificationFragment",
                        "fetchNotifications: API error response: Code=${response.code()}, Message=${response.message()}, ErrorBody=$errorBody"
                    )
                }
            } catch (e: Exception) {
                Log.e("NotificationFragment", "fetchNotifications: Error occurred", e)
            }
        }
    }

    private fun setupRecyclerView(notifications: List<Notification>) {
        notificationAdapter = NotificationAdapter(requireContext(), notifications, onNotificationClick = { notification ->
            when (notification.title) {
                "Profile Viewed", "Follow" -> {
                    val intent = Intent(context, OtherUserProfileActivity::class.java).apply {
                        putExtra("username", notification.action_id)
                    }
                    context?.startActivity(intent)
                }

                "Post Liked" -> {
                    val bundle = Bundle().apply {
                        putString("postId", notification.action_id)
                    }
                    findNavController().navigate(R.id.action_notificationFragment_to_fullPostFragment, bundle)
                }

                else -> {
                    Toast.makeText(requireContext(), "Unhandled notification type", Toast.LENGTH_SHORT).show()
                }
            }
        },
            onConnectionAction = { connectionId, status ->
//                updateConnectionStatus(connectionId, status)
            }
        )
        notificationsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        notificationsRecyclerView.adapter = notificationAdapter
    }

}