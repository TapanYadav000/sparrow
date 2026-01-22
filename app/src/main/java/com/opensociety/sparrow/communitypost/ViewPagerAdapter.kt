package com.opensociety.sparrow.communitypost

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class ViewPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 2 // Number of tabs

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> CommunityPost()  // Community posts fragment
            1 -> ConfessionFragment()      // Confession fragment
            else -> throw IllegalStateException("Invalid position: $position")
        }
    }
}
