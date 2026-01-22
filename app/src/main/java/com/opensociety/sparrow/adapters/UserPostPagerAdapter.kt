package com.opensociety.sparrow.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.ItemUserPostBinding
import com.opensociety.sparrow.profilemodels.PostData

class UserPostPagerAdapter(private val posts: List<PostData>) : RecyclerView.Adapter<UserPostPagerAdapter.PhotoViewHolder>() {

    inner class PhotoViewHolder(val binding: ItemUserPostBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val binding = ItemUserPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PhotoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) {
        val post = posts[position]
        val postUrl = post.postURL
        Log.d("UserPostPagerAdapter", "Loading post with URL: $postUrl")
        if (!postUrl.isNullOrEmpty()) {
            Glide.with(holder.binding.root.context)
                .load(postUrl)
                .placeholder(R.drawable.placeholder_image)  // placeholder image while loading
                .error(R.drawable.error)  // error image if URL fails to load
                .into(holder.binding.postImage)
        } else {
            // Handle the case when the URL is empty or null
            Log.e("UserPostPagerAdapter", "Post URL is empty or null")
            holder.binding.postImage.setImageResource(R.drawable.placeholder_image)
        }
    }

    override fun getItemCount(): Int = posts.size
}
