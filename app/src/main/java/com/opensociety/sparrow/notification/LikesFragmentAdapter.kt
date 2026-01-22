package com.opensociety.sparrow.notification

import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class LikesFragmentAdapter(activity: AppCompatActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> LikesFragment()
            1 -> MatchesFragment()
            2 -> EventsFragment()
            else -> throw IllegalStateException("Invalid position")
        }
    }
}
