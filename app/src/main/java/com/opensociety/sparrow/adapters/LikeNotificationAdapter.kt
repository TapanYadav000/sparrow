package com.opensociety.sparrow.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.opensociety.sparrow.R
import com.opensociety.sparrow.notification.OnNotificationClickListener
import com.opensociety.sparrow.notification.ReceiveNotificationData
import com.opensociety.sparrow.notification.SendNotificationData

class LikeNotificationAdapter(
    private var notifications: List<Any>,
    private val onNotificationClickListener: OnNotificationClickListener
) : RecyclerView.Adapter<LikeNotificationAdapter.NotificationViewHolder>() {

    class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nameTextView: TextView = itemView.findViewById(R.id.notification_name)
        val imageView: ImageView = itemView.findViewById(R.id.notification_image)
        val statusTextView: TextView = itemView.findViewById(R.id.notification_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_like_notification, parent, false)
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        val notification = notifications[position]
        if (notification is ReceiveNotificationData) {
            holder.nameTextView.text = notification.data.sender.data.name
            Glide.with(holder.imageView.context)
                .load(notification.data.sender.data.mainPhotoUrl)
                .into(holder.imageView)
            holder.statusTextView.text = if (notification.data.status) "Accepted" else "Pending"
            holder.itemView.setOnClickListener {
                onNotificationClickListener.onNotificationClick(notification.data.sender.id)
            }
        } else if (notification is SendNotificationData) {
            holder.nameTextView.text = notification.data.reciver.data.name
            Glide.with(holder.imageView.context)
                .load(notification.data.reciver.data.mainPhotoUrl)
                .into(holder.imageView)
            holder.statusTextView.text = if (notification.data.status) "Accepted" else "Pending"
            holder.itemView.setOnClickListener {
                onNotificationClickListener.onNotificationClick(notification.data.reciver.id)
            }
        }
    }

    override fun getItemCount() = notifications.size

    fun updateData(newNotifications: List<Any>) {
        notifications = newNotifications
        notifyDataSetChanged()
    }
}


