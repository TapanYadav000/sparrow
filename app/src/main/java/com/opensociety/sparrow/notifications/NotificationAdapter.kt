package com.opensociety.sparrow.notifications

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.opensociety.sparrow.R
import com.opensociety.sparrow.notifications.data.Notification
import com.squareup.picasso.Picasso
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

class NotificationAdapter(
    private val context: Context,
    private val notifications: List<Notification>,
    private val onNotificationClick: (Notification) -> Unit,
    private val onConnectionAction: (connectionId: String, status: String) -> Unit
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.notification_item, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val notification = notifications[position]
        holder.heading.text = notification.title
        holder.body.text = notification.content
        holder.time.text = getTimeAgo(notification.timestamp.toLongOrNull() ?: 0L)
        val senderDetails = notification.sender

        Glide.with(context)
            .load(senderDetails.mainPhotoUrl)
            .placeholder(R.drawable.user)
            .error(R.drawable.user)
            .circleCrop()
            .into(holder.senderImage)

        if (notification.type == "connection") {
            holder.acceptButton.visibility = View.VISIBLE
//            holder.rejectButton.visibility = View.VISIBLE

            holder.acceptButton.setOnClickListener {
                onConnectionAction(notification.action_id, "accepted")
                Toast.makeText(context, "Connection accepted", Toast.LENGTH_SHORT).show()
                holder.acceptButton.visibility = View.GONE
            }


//            holder.rejectButton.setOnClickListener {
//                updateConnectionStatus(notification.action_id, "reject")
//                Toast.makeText(context, "Connection rejected", Toast.LENGTH_SHORT).show()
//                holder.acceptButton.visibility = View.GONE
//                holder.rejectButton.visibility = View.GONE
//            }

        } else {
            holder.acceptButton.visibility = View.GONE
//            holder.rejectButton.visibility = View.GONE
        }


        // ✅ Handle item click
        holder.itemView.setOnClickListener {
            onNotificationClick(notification)
        }
    }

    override fun getItemCount(): Int = notifications.size

    class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val heading: TextView = itemView.findViewById(R.id.notificationHeading)
        val body: TextView = itemView.findViewById(R.id.notificationBody)
        val senderImage: ImageView = itemView.findViewById(R.id.senderImage)
        val acceptButton: Button = itemView.findViewById(R.id.acceptButton)
        val time: TextView = itemView.findViewById(R.id.notificationTime)
    }
    fun getTimeAgo(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
        val hours = TimeUnit.MILLISECONDS.toHours(diff)
        val days = TimeUnit.MILLISECONDS.toDays(diff)

        return when {
            minutes < 1 -> "Just now"
            minutes < 60 -> "$minutes min ago"
            hours < 24 -> "$hours h ago"
            days < 7 -> "$days d ago"
            else -> SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(timestamp))
        }
    }

}
