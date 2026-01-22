package com.opensociety.sparrow.adapters

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.opensociety.sparrow.R

class FullScreenPostsAdapter (
    private val context: Context,
    private val photoUrls: List<String>
    ) : RecyclerView.Adapter<FullScreenPostsAdapter.ImageViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
            Log.d("FullScreenPostsAdapter", "Creating view holder")
            val view = LayoutInflater.from(context).inflate(R.layout.item_full_screen_image, parent, false)
            return ImageViewHolder(view)
        }

        override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
            val url = photoUrls[position]
            Log.d("FullScreenPostsAdapter", "Binding view holder for position: $position, URL: $url")
            Glide.with(context).load(url).into(holder.imageView)
        }

        override fun getItemCount(): Int = photoUrls.size

        class ImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val imageView: ImageView = itemView.findViewById(R.id.full_screen_image)
        }
}