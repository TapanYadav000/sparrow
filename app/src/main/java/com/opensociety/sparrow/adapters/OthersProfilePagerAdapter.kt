package com.opensociety.sparrow.adapters

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.opensociety.sparrow.fragments.OtherUserFragment
import com.opensociety.sparrow.fragments.UserPostsFragment

class OthersProfilePagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    private var photoUrls: List<String> = emptyList()

    override fun getItemCount(): Int = photoUrls.size

    override fun createFragment(position: Int): Fragment {
        return OtherUserFragment.newInstance(photoUrls[position], photoUrls)
    }

    fun setPhotoUrls(photoUrls: List<String>) {
        this.photoUrls = photoUrls
        notifyDataSetChanged()
    }
}
