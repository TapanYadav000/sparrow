package com.opensociety.sparrow.communitypost

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.opensociety.sparrow.Models.Timestamp
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.RetrofitInstance
import com.opensociety.sparrow.databinding.FragmentFullPostBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class FullPostFragment : Fragment() {
    private lateinit var binding: FragmentFullPostBinding
    private lateinit var postPagerAdapter: PostPagerAdapter
    private var posts: List<Post> = emptyList()
    private var startPosition: Int = 0
    private val viewModel: SharedPostViewModel by activityViewModels()


    @Inject
    lateinit var apiService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("FullPostFragment", "Arguments: $arguments")

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {

        binding = FragmentFullPostBinding.inflate(inflater, container, false)
        Log.d("FullPostFragment", "onCreateView called")

        val postId = arguments?.getString("postId")
        Log.d("FullPostFragment", "Post ID from args: $postId")

        if (postId != null) {
            fetchPostById(postId)
        } else {
            observeViewModel()
        }

        return binding.root
    }
    private fun fetchPostById(postId: String) {
        lifecycleScope.launch {
            try {
                val response = apiService.getPostById(postId) // Ensure this is defined in ApiService
                Log.d("FullPostFragment", "Fetched post: $response")

                val posts = listOf(response.data.posts) // convert single Post to a List<Post>
                val user = response.data.userInfo

                postPagerAdapter = PostPagerAdapter(posts, user, binding.viewPager, apiService)
                binding.viewPager.adapter = postPagerAdapter
                binding.viewPager.setCurrentItem(0, false)

            } catch (e: Exception) {
                Log.e("FullPostFragment", "Failed to fetch post: ${e.localizedMessage}", e)
                Toast.makeText(requireContext(), "Unable to load post.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.combinedData.observe(viewLifecycleOwner) { (posts, user) ->
            this.posts = posts
            startPosition = viewModel.startPosition.value ?: 0

            postPagerAdapter = PostPagerAdapter(posts, user, binding.viewPager, apiService)
            binding.viewPager.adapter = postPagerAdapter
            binding.viewPager.setCurrentItem(startPosition, false)
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        if (::postPagerAdapter.isInitialized) {
            postPagerAdapter.releaseAllPlayers()
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        Log.d("FullPostFragment", "onAttach called")
    }
}