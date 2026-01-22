package com.opensociety.sparrow.notification

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import com.opensociety.sparrow.OtherUserProfileActivity
import com.opensociety.sparrow.R
import com.opensociety.sparrow.adapters.LikeNotificationAdapter
import com.opensociety.sparrow.utils.ApiUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class LikesNotificationActivity : AppCompatActivity(), OnNotificationClickListener {

    @Inject
    lateinit var apiUtils: ApiUtils

    private lateinit var viewPager: ViewPager2
    private lateinit var tabLayout: TabLayout
    private lateinit var likesFragmentAdapter: LikesFragmentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_likes_notification)

        viewPager = findViewById(R.id.viewPager)
        tabLayout = findViewById(R.id.tabLayout)

        likesFragmentAdapter = LikesFragmentAdapter(this)
        viewPager.adapter = likesFragmentAdapter

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            when (position) {
                0 -> tab.text = "Likes"
                1 -> tab.text = "Matches"
                2 -> tab.text = "Events"
            }
        }.attach()
    }

    override fun onNotificationClick(id: String) {
        val intent = Intent(this, OtherUserProfileActivity::class.java).apply {
            putExtra("username", id)
        }
        startActivity(intent)
    }
}





