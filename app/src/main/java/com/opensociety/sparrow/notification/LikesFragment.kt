package com.opensociety.sparrow.notification

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.opensociety.sparrow.R
import com.opensociety.sparrow.adapters.LikeNotificationAdapter

class LikesFragment : Fragment(R.layout.fragment_likes) {

    private lateinit var receivedLikesRecyclerView: RecyclerView
    private lateinit var sentLikesRecyclerView: RecyclerView
    private lateinit var receivedLikeNotificationAdapter: LikeNotificationAdapter
    private lateinit var sentLikeNotificationAdapter: LikeNotificationAdapter

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize RecyclerViews
        receivedLikesRecyclerView = view.findViewById(R.id.receivedLikesRecyclerView)
        sentLikesRecyclerView = view.findViewById(R.id.sentLikesRecyclerView)

        receivedLikesRecyclerView.layoutManager = LinearLayoutManager(context)
        sentLikesRecyclerView.layoutManager = LinearLayoutManager(context)

        receivedLikeNotificationAdapter = LikeNotificationAdapter(emptyList(), requireActivity() as OnNotificationClickListener)
        sentLikeNotificationAdapter = LikeNotificationAdapter(emptyList(), requireActivity() as OnNotificationClickListener)

        receivedLikesRecyclerView.adapter = receivedLikeNotificationAdapter
        sentLikesRecyclerView.adapter = sentLikeNotificationAdapter

        fetchReceivedNotifications()
        fetchSentNotifications()
    }


    private fun fetchReceivedNotifications() {
        // Implement the method to fetch received notifications
    }

    private fun fetchSentNotifications() {
        // Implement the method to fetch sent notifications
    }
}
