package com.opensociety.sparrow.adapters

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.opensociety.sparrow.OtherUserProfileActivity
import com.opensociety.sparrow.R
import com.opensociety.sparrow.databinding.SearchRvBinding
import com.opensociety.sparrow.searchmodels.SearchUserData

class SearchAdapter(private val context: Context, var userList: List<SearchUserData>) :
    RecyclerView.Adapter<SearchAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: SearchRvBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(user: SearchUserData) {
            binding.username.text = user.name
            binding.collegeName.text = user.collegeName

            val isVerified = user.isVerified.equals("true", ignoreCase = true)

            binding.blueTick.visibility = if (isVerified) View.VISIBLE else View.GONE

            // Load profile image if available, otherwise use a placeholder
            Glide.with(context)
                .load(user.mainPhotoUrl) // Load the profile image URL
                .placeholder(R.drawable.user23) // Placeholder image
                .error(R.drawable.user23) // Error image if the URL fails
                .into(binding.profileImage)

        // Add click listener to open the OtherUserProfileActivity
        binding.root.setOnClickListener {
            // Pass the user data to the OtherUserProfileActivity using Intent
            val intent = Intent(context, OtherUserProfileActivity::class.java).apply {
                putExtra("username", user.username) // Assuming user has an 'id' field
            }
            context.startActivity(intent)
        }
    }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = SearchRvBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(userList[position])
    }

    override fun getItemCount(): Int = userList.size
}


