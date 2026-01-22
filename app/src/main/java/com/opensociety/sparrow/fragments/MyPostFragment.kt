package com.opensociety.sparrow.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.opensociety.sparrow.Models.Post
import com.opensociety.sparrow.adapters.MyPostRvAdapter
import com.opensociety.sparrow.databinding.FragmentMyPostBinding

class MyPostFragment : Fragment() {
    private lateinit var binding: FragmentMyPostBinding
    private lateinit var recyclerView: RecyclerView
    private lateinit var postAdapter: MyPostRvAdapter // Adjust adapter as per your actual implementation
    private var postList = ArrayList<Post>() // Adjust Post model as per your actual implementation

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentMyPostBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize RecyclerView
        recyclerView = binding.recyclerViewMyPost
        recyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Initialize and set adapter (adjust adapter as per your actual implementation)
        postAdapter = MyPostRvAdapter(requireContext(), postList)
        recyclerView.adapter = postAdapter

        // Placeholder for loading posts from your server
        loadPostsFromServer()
    }

    // Placeholder for loading posts from your server
    private fun loadPostsFromServer() {
        // Implement this with actual API call and data parsing logic
        // Example:
        /*
        ApiClient.apiService.getPosts().enqueue(object : Callback<List<Post>> {
            override fun onResponse(call: Call<List<Post>>, response: Response<List<Post>>) {
                if (response.isSuccessful) {
                    val posts = response.body()
                    postList.clear()
                    posts?.let { postList.addAll(it) }
                    postAdapter.notifyDataSetChanged()
                } else {
                    Log.e("MyPostFragment", "Error fetching posts: ${response.errorBody()}")
                }
            }

            override fun onFailure(call: Call<List<Post>>, t: Throwable) {
                Log.e("MyPostFragment", "Error fetching posts: $t")
            }
        })
        */
    }
}


