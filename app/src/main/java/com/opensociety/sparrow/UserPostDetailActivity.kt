package com.opensociety.sparrow


import androidx.appcompat.app.AppCompatActivity


class UserPostDetailActivity : AppCompatActivity() {
//    companion object {
//        const val EXTRA_POSTS = "extra_posts"
//        const val EXTRA_POSITION = "extra_position"
//    }
//
//    private lateinit var binding: ActivityUserPostDetailBinding
//    private lateinit var adapter: ReelAdapter
//    private var reelList = ArrayList<UserPostReel>()
//    private var initialPosition: Int = 0
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        binding = ActivityUserPostDetailBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//
//        val parcelableList =
//            intent.getParcelableArrayListExtra<UserProfileGammaParcelable>(EXTRA_POSTS)
//        reelList = parcelableList?.map { it.data.data } as ArrayList<UserPostReel>? ?: arrayListOf()
//        initialPosition = intent.getIntExtra(EXTRA_POSITION, 0)
//
//        adapter = ReelAdapter(this, reelList) {
//            startActivity(Intent(this, UsersProfileActivity::class.java))
//        }
//
//        binding.viewPager.adapter = adapter
//        binding.viewPager.setCurrentItem(initialPosition, false)
//
//        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
//            override fun onPageSelected(position: Int) {
//                super.onPageSelected(position)
//                // Handle additional logic if needed
//            }
//        })
//
//        fetchReelsForUserPost()
//    }
//
//    private fun fetchReelsForUserPost() {
//        val apiService = RetrofitInstance.api
//
//        lifecycleScope.launch {
//            try {
//                val response: Response<ApiResponse> = apiService.getUserProfile().awaitResponse()
//
//                if (response.isSuccessful) {
//                    response.body()?.let { apiResponse ->
//                        val tempList = ArrayList<UserPostReel>()
//                        apiResponse.post.forEach { userProfileGamma ->
//                            val postData = userProfileGamma.data
//                            val newPost = UserPostReel(
//                                postURL = postData.postURL,
//                                caption = postData.caption,
//                                location = postData.location,
//                                userName = postData.userName,
//                                timestamp = UserPostTimeStamp(
//                                    postData.timestamp._seconds,
//                                    postData.timestamp._nanoseconds
//                                ), // Corrected line
//                                total_ratings = postData.total_ratings,
//                                avg_rating = postData.avg_rating
//                            )
//                            tempList.add(newPost)
//                        }
//                        reelList.clear()
//                        reelList.addAll(tempList)
//
//                        adapter.notifyDataSetChanged()
//                    }
//                } else {
//                    Log.d("UserPostDetailActivity", "Response unsuccessful")
//                }
//            } catch (e: IOException) {
//                Log.e("UserPostDetailActivity", "IOException: ${e.message}")
//            } catch (e: HttpException) {
//                Log.e("UserPostDetailActivity", "HttpException: ${e.message}")
//            }
//        }
//    }
}



