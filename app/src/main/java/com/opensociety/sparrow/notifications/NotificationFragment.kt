package com.opensociety.sparrow.notifications

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.LinearLayoutManager
import com.opensociety.sparrow.OtherUserProfileActivity
import com.opensociety.sparrow.notifications.data.Notification
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.FragmentNotificationBinding
import androidx.navigation.fragment.findNavController
import com.opensociety.sparrow.R
import com.opensociety.sparrow.notifications.data.ConnectionStatusRequest
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class NotificationFragment : Fragment() {

    private var _binding: FragmentNotificationBinding? = null
    private val binding get() = _binding!!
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
        _binding = FragmentNotificationBinding.inflate(inflater, container, false)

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

                if (response.isSuccessful) {
                    val responseBody = response.body()
                    val notifications = responseBody?.data?.sortedByDescending { it.timestamp } ?: emptyList()

                    Log.d("NotificationFragment", "Notifications fetched: size = ${notifications.size}")
                    setupRecyclerView(notifications)
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e(
                        "NotificationFragment",
                        "API error: Code=${response.code()}, Message=${response.message()}, ErrorBody=$errorBody"
                    )
                    response.errorBody()?.close() // ✅ Close error stream safely
                }

            } catch (e: Exception) {
                Log.e("NotificationFragment", "fetchNotifications: Exception", e)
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
            updateConnectionStatus(connectionId, status)
        }
        )
        notificationsRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        notificationsRecyclerView.adapter = notificationAdapter
    }

    private fun updateConnectionStatus(connectionId: String, status: String) {
        val request = ConnectionStatusRequest(connectionId, status)
        lifecycleScope.launch {
            try {
                val response = apiService.updateConnectionStatus(request)
                if (response.isSuccessful) {
                    Log.d("NotificationFragment", "Connection $status successful")
                } else {
                    Log.e("NotificationFragment", "Failed: ${response.errorBody()?.string()}")
                }
            } catch (e: Exception) {
                Log.e("NotificationFragment", "Error: ${e.localizedMessage}")
            }
        }
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}
