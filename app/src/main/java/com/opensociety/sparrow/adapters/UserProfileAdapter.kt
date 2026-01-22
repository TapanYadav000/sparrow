package com.opensociety.sparrow.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.ItemUserPostBinding
import com.opensociety.sparrow.profilemodels.PostData

class UserProfileAdapter(
    private var posts: List<PostData>,
    private val onItemClick: (Int) -> Unit
) : RecyclerView.Adapter<UserProfileAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemUserPostBinding) : RecyclerView.ViewHolder(binding.root) {
        init {
            // Log when an item view is clicked
            binding.root.setOnClickListener {
                Log.d("UserProfileAdapter", "Item clicked at position $adapterPosition")
                onItemClick(adapterPosition)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        Log.d("UserProfileAdapter", "Creating new ViewHolder")
        val binding = ItemUserPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        Log.d("UserProfileAdapter", "Binding ViewHolder at position $position")
        val post = posts[position]
        val postUrl = post.postURL
        Log.d("UserProfileAdapter", "Loading post at position $position with URL: $postUrl")

        Glide.with(holder.binding.root.context)
            .load(postUrl)
            .placeholder(R.drawable.placeholder_image)
            .error(R.drawable.error) // Optional: handle error case
            .into(holder.binding.postImage)

        // Log the URL to ensure it's being set correctly
        Log.d("UserProfileAdapter", "Post image URL: $postUrl")
    }

    override fun getItemCount(): Int {
        val count = posts.size
        Log.d("UserProfileAdapter", "Item count: $count")
        return count
    }

    fun updatePosts(newPosts: List<PostData>) {
        Log.d("UserProfileAdapter", "Updating posts with new data")
        posts = newPosts
        notifyDataSetChanged()
        Log.d("UserProfileAdapter", "Updated posts. New size: ${posts.size}")
    }
}









