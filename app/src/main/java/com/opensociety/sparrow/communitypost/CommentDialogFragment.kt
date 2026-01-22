package com.opensociety.sparrow.communitypost

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.databinding.DialogCommentBinding
import com.opensociety.sparrow.utils.FileUtils.showGuestRegisterDialog
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@AndroidEntryPoint
class CommentDialogFragment : BottomSheetDialogFragment() {

    private lateinit var binding: DialogCommentBinding
    private lateinit var commentAdapter: CommentAdapter
    private val comments = mutableListOf<Comment>()
    private val TAG = "CommentDialogFragment"

    @Inject
    lateinit var apiService: ApiService

    private var postId: String? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DialogCommentBinding.inflate(inflater, container, false)

        postId = arguments?.getString("postId")

        setupRecyclerView()

        // Initialize RecyclerView and Adapter
        val recyclerView = binding.recyclerViewComments
//        commentAdapter = CommentAdapter(comments) { username ->
//            Toast.makeText(requireContext(), "Reply clicked for $username", Toast.LENGTH_SHORT).show()
//        }
        // Correct initialization here
        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = commentAdapter


        // Load comments for the given postId
        postId?.let {
            Log.d(TAG, "onCreateView: Loading comments for postId = $it")
            loadComments(it)
        } ?: run {
            Log.e(TAG, "onCreateView: postId is null. Cannot load comments.")
        }

        setupSendCommentButton()

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated: View created successfully")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        Log.d(TAG, "onDestroyView: View destroyed")
    }

    private fun setupRecyclerView() {
        Log.d(TAG, "setupRecyclerView: Setting up RecyclerView")
//        commentAdapter = CommentAdapter(comments) { username ->
//            Toast.makeText(requireContext(), "Reply clicked for $username", Toast.LENGTH_SHORT).show()
//        }
        binding.recyclerViewComments.layoutManager = LinearLayoutManager(context)
        binding.recyclerViewComments.adapter = commentAdapter
        Log.d(TAG, "setupRecyclerView: RecyclerView setup completed")
    }

    private fun setupSendCommentButton() {
        binding.buttonSendComment.setOnClickListener {
            val commentText = binding.editTextComment.text.toString().trim()
            if (commentText.isNotEmpty()) {
                val requestBody = AddCommentRequest(
                    content = commentText,
                    postId = postId ?: ""
                )
                Log.d(TAG, "setupSendCommentButton: Adding comment: $requestBody")

                lifecycleScope.launch {
                    if (TokenManager.getToken() == null) {
                        showGuestRegisterDialog(requireContext())
                    }else {
                        addComment(requestBody)
                    }
                }
            } else {
                Log.d(TAG, "setupSendCommentButton: Empty comment text")
                Toast.makeText(requireContext(), "Comment cannot be empty", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    private fun loadComments(postId: String) {
        Log.d(TAG, "loadComments: Started loading comments for postId = $postId")
        lifecycleScope.launch {
            try {
                Log.d(TAG, "loadComments: Making API call to fetch comments")
                val response = apiService.getComments(postId)
                Log.d(TAG, "loadComments: API call completed. Response = $response")

                if (response.isSuccessful) {
                    val responseBody = response.body()
                    Log.d(TAG, "loadComments: Response successful. Body = $responseBody")

                    responseBody?.data?.let { fetchedComments ->
                        Log.d(TAG, "loadComments: Fetched ${fetchedComments.size} comments")
                        commentAdapter.updateComments(fetchedComments)
                        Log.d(TAG, "loadComments: RecyclerView updated with new comments")
                    } ?: run {
                        Log.w(TAG, "loadComments: No comments found in response body")
                        Toast.makeText(requireContext(), "No comments found", Toast.LENGTH_SHORT)
                            .show()
                    }
                } else {
                    Log.e(
                        TAG,
                        "loadComments: Failed to load comments. HTTP Code = ${response.code()}, Message = ${response.message()}"
                    )
                    Toast.makeText(
                        requireContext(),
                        "Failed to load comments: ${response.message()}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e(TAG, "loadComments: Error occurred while fetching comments", e)
                Toast.makeText(requireContext(), "Error: ${e.localizedMessage}", Toast.LENGTH_SHORT)
                    .show()
            }
        }
    }

    // Make the API call inside a suspend function
    private suspend fun addComment(requestBody: AddCommentRequest) {
        try {
            // Call the API to add the comment
            val response = apiService.addComment(requestBody)
            Log.d(TAG, "addComment: API response received: $response")

            // Check if the response is successful
            if (response.isSuccessful) {
                Log.d(TAG, "addComment: Comment added successfully")
                Toast.makeText(requireContext(), "Comment added successfully", Toast.LENGTH_SHORT)
                    .show()
                dismiss() // Close the dialog after adding the comment
            } else {
                Log.d(TAG, "addComment: Failed to add comment, message = ${response}")
                Toast.makeText(requireContext(), "Failed to add comment", Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Log.e(TAG, "addComment: Error occurred: ${e.message}", e)
            Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}

