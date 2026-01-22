package com.opensociety.sparrow.adapters

import android.util.Log
import com.opensociety.sparrow.fragments.UserPostsFragment
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class UserProfilePagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    private var photoUrls: List<String> = emptyList()

    override fun getItemCount(): Int {
        // Return the number of photos plus one for the "Add Photo" button
        Log.d("UserProfilePagerAdapter", "Item count: ${photoUrls.size}")
        return photoUrls.size // Add one for the "Add Photo" button
    }

    override fun createFragment(position: Int): Fragment {
        // Determine if this is the last photo
        val isLastPhoto = position == photoUrls.lastIndex

        // If this is the last photo, pass the isLastPhoto flag as true
        return UserPostsFragment.newInstance(photoUrls[position], photoUrls, isLastPhoto)
    }

    fun setPhotoUrls(photoUrls: List<String>) {
        this.photoUrls = photoUrls
        Log.d("UserProfilePagerAdapter", "Photo URLs set: $photoUrls")
        notifyDataSetChanged()
    }
}











