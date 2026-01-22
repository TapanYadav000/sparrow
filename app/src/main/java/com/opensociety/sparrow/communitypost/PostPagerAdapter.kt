package com.opensociety.sparrow.communitypost

import android.annotation.TargetApi
import android.content.Context
import android.content.Intent
import android.graphics.Rect
import android.os.Build
import android.text.SpannableString
import android.text.Spanned
import android.text.format.DateUtils
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.util.SparseArray
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.WindowInsets
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContentProviderCompat.requireContext
import androidx.core.content.ContextCompat
import androidx.core.view.updateLayoutParams
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.opensociety.sparrow.Models.Timestamp
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.databinding.ItemFullPostBinding
import com.opensociety.sparrow.utils.Engagement
import com.opensociety.sparrow.utils.FileUtils.showGuestRegisterDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.util.Date

class PostPagerAdapter(
    private val posts: List<Post>,
    private val userInfo: UserInfo,
    private val viewPager: ViewPager2,
    private val apiService: ApiService
    ) :
    RecyclerView.Adapter<PostPagerAdapter.FullScreenPostViewHolder>() {

    private val activeViewHolders = SparseArray<FullScreenPostViewHolder>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FullScreenPostViewHolder {
        val binding =
            ItemFullPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return FullScreenPostViewHolder(binding, viewPager, apiService)
    }

    override fun onBindViewHolder(holder: FullScreenPostViewHolder, position: Int) {
        holder.bind(posts[position], userInfo)
        activeViewHolders.put(position, holder)
    }

    override fun getItemCount(): Int = posts.size

    override fun onViewRecycled(holder: FullScreenPostViewHolder) {
        super.onViewRecycled(holder)
        holder.releasePlayer() // Stop video when ViewHolder is recycled
        activeViewHolders.remove(holder.adapterPosition) // Remove from tracking
    }

    fun releaseAllPlayers() {
        for (i in 0 until activeViewHolders.size()) {
            activeViewHolders.valueAt(i).releasePlayer()
        }
        activeViewHolders.clear()

    }

    class FullScreenPostViewHolder(
        private val binding: ItemFullPostBinding,
        private val viewPager: ViewPager2,
        private val apiService: ApiService
    ) :
        RecyclerView.ViewHolder(binding.root) {

        private var exoPlayer: ExoPlayer? = null
        private var replyingToCommentId: String? = null

        private val commentAdapter = CommentAdapter(
            mutableListOf(),
            onReplyClick = { username, commentId ->
                setReplyTo(username)
                replyingToCommentId = commentId
            },
            onViewRepliesClick = { comment ->
                toggleReplies(comment)
            }
        )


        fun bind(post: Post,userInfo: UserInfo?) {
            Log.d("PostPagerAdapter", "Binding post: ${post.id}, ContentType: ${post.contentType}, Title: ${post.title} Content: ${post.content}")
            if (post.mediaUrl == null) {
                Log.w("PostPagerAdapter", "Post has no media URL")
            }
            // More logging
            Log.d("PostPagerAdapter", "UserInfo in bind: ${userInfo}, Likes: ${userInfo?.liked}, Dislikes: ${userInfo?.disliked}")

            if (binding.imageMedia == null || binding.videoMedia == null || binding.textContent == null) {
                Log.e("PostPagerAdapter", "One or more views are null in ViewHolder")
            }

            binding.userName.text = post.author.name
            Glide.with(binding.userProfileImage.context).load(post.author.mainPhotoUrl)
                .into(binding.userProfileImage)

            binding.verifiedBadge.visibility = if (post.author.isVerified.toBoolean()) {
                View.VISIBLE
            } else {
                View.GONE
            }

            binding.buttonShare.setOnClickListener {
                sharePost(post)
            }

            // Format the timestamp based on the difference from the current time
            val date = post.createdAt.toDate()

            binding.timestamp.text = getTimeAgo(date)

            binding.repliesCount.text = post.engagement.commentsCount.toString()
            binding.shareCount.text = post.engagement.shares.toString()

            binding.sendButton.setOnClickListener {
                val commentEditText = binding.commentBox.findViewById<EditText>(R.id.editTextReply)
                val content = commentEditText.text.toString().trim()
                val context = binding.root.context
                if (!isUserAuthenticated(context)) return@setOnClickListener
                if (content.isNotEmpty()) {
                    val replyToUsername = extractReplyToUsername(content)

                    if (replyToUsername != null) {
                        val commentId = replyingToCommentId // You need to track this properly
                        val replyTo = replyToUsername
                        postReply(content, commentId, replyTo)
                    } else {
                        // If no username is found, it's a regular comment, trigger the add comment API
                        postComment(content, post.id)
                    }
                    commentEditText.text.clear()
                    replyingToCommentId = null
                }
            }
            var currentLikes = post.engagement.likes
            var currentDislikes = post.engagement.dislikes

            Log.d("Engagement", "Post ID: ${post.id}")
            Log.d("Engagement", "Initial Likes: $currentLikes, Dislikes: $currentDislikes, Comments: ${post.engagement.commentsCount}")

            binding.likeCount.text = currentLikes.toString()
            binding.dislikeCount.text = currentDislikes.toString()


            val likeImageView = binding.likeButton
            val dislikeImageView = binding.dislikeButton

            val TAG = "Engagement"
            // Update the like and dislike icons based on user interactions
            if (userInfo != null) {
                Log.d(TAG, "User liked posts: ${userInfo.liked}")
                Log.d(TAG, "User disliked posts: ${userInfo.disliked}")

                if (userInfo.liked.contains(post.id)) {
                    likeImageView.setImageResource(R.drawable.liked)
                    Log.d(TAG, "User has liked this post. Showing liked icon.")
                } else {
                    likeImageView.setImageResource(R.drawable.like)
                    Log.d(TAG, "User has NOT liked this post. Showing default like icon.")
                }

                if (userInfo.disliked.contains(post.id)) {
                    dislikeImageView.setImageResource(R.drawable.disliked)
                    Log.d(TAG, "User has disliked this post. Showing disliked icon.")
                } else {
                    dislikeImageView.setImageResource(R.drawable.dislike)
                    Log.d(TAG, "User has NOT disliked this post. Showing default dislike icon.")
                }
            } else {
                Log.w(TAG, "UserInfo is null. Showing default icons.")
                likeImageView.setImageResource(R.drawable.like)
                dislikeImageView.setImageResource(R.drawable.dislike)
            }


            binding.likeButton.setOnClickListener {
                if (!isUserAuthenticated(binding.root.context)) return@setOnClickListener
                val postId = post.id

                val wasLiked = userInfo?.liked?.contains(post.id) == true
                val wasDisliked = userInfo?.disliked?.contains(post.id) == true

                var isNowLiked = wasLiked
                var isNowDisliked = wasDisliked

                if (wasLiked) {
                    userInfo?.liked?.remove(post.id)
                    isNowLiked = false
                    Engagement.triggerRemoveAction(post.id, "like", apiService)
                } else {
                    userInfo?.liked?.add(post.id)
                    isNowLiked = true
                    Engagement.triggerPostAction(post.id, "like", apiService)

                    if (wasDisliked) {
                        userInfo?.disliked?.remove(post.id)
                        isNowDisliked = false
                        Engagement.triggerRemoveAction(post.id, "dislike", apiService)
                    }
                }

                updateEngagementUI(
                    wasLiked, wasDisliked,
                    isNowLiked, isNowDisliked,
                    currentLikes, currentDislikes,
                    binding.likeCount, binding.dislikeCount,
                    likeImageView, dislikeImageView
                )

            }


            binding.dislikeButton.setOnClickListener {
                if (!isUserAuthenticated(binding.root.context)) return@setOnClickListener
                val postId = post.id

                val wasLiked = userInfo?.liked?.contains(postId) == true
                val wasDisliked = userInfo?.disliked?.contains(postId) == true

                var isNowLiked = wasLiked
                var isNowDisliked = wasDisliked

                if (wasDisliked) {
                    userInfo?.disliked?.remove(postId)
                    isNowDisliked = false
                    Engagement.triggerRemoveAction(postId, "dislike", apiService)
                } else {
                    userInfo?.disliked?.add(postId)
                    isNowDisliked = true
                    Engagement.triggerPostAction(postId, "dislike", apiService)

                    if (wasLiked) {
                        userInfo?.liked?.remove(postId)
                        isNowLiked = false
                        Engagement.triggerRemoveAction(postId, "like", apiService)
                    }
                }

                updateEngagementUI(
                    wasLiked, wasDisliked,
                    isNowLiked, isNowDisliked,
                    currentLikes, currentDislikes,
                    binding.likeCount, binding.dislikeCount,
                    likeImageView, dislikeImageView
                )
            }
            binding.textTitle.text = post.title


            if (!post.content.isNullOrEmpty()) {
                binding.textContent.visibility = View.VISIBLE
                binding.textContent.text = post.content
            } else {
                binding.textContent.visibility = View.GONE
            }

            if (post.mediaUrl != null) {
                when (post.contentType) {
                    "photo" -> {
                        binding.imageContainer.visibility = View.VISIBLE
                        binding.imageMedia.visibility = View.VISIBLE
                        binding.videoContainer.visibility = View.GONE
                        binding.videoMedia.visibility = View.GONE
                        Glide.with(binding.imageMedia.context).load(post.mediaUrl)
                            .into(binding.imageMedia)
                    }

                    "video" -> {
                        binding.videoContainer.visibility = View.VISIBLE
                        binding.videoMedia.visibility = View.VISIBLE
                        binding.imageContainer.visibility = View.GONE
                        binding.imageMedia.visibility = View.GONE
                        setupExoPlayer(post.mediaUrl, adapterPosition)

                    }

                    else -> {
                        binding.imageMedia.visibility = View.GONE
                        binding.videoMedia.visibility = View.GONE
                    }
                }
            } else {
                binding.imageMedia.visibility = View.GONE
                binding.videoMedia.visibility = View.GONE
            }

            // Setup comment RecyclerView
            binding.recyclerViewComments.apply {
                layoutManager = LinearLayoutManager(context)
                adapter = commentAdapter
            }

            // Load comments from API
            loadComments(post.id)

            setupKeyboardHandling(binding.commentBox, binding.root)


        }


        private fun loadComments(postId: String) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val response = apiService.getComments(postId)
                    if (response.isSuccessful && response.body()?.data != null) {
                        val comments = response.body()!!.data
                        withContext(Dispatchers.Main) {
                            commentAdapter.updateComments(comments)
                        }
                    } else {
                        Log.e("PostPagerAdapter", "Failed to fetch comments: ${response.message()}")
                    }
                } catch (e: Exception) {
                    Log.e("PostPagerAdapter", "Error fetching comments: ${e.localizedMessage}")
                }
            }
        }
        private fun triggerPostAction(postId: String, action: String, apiService: ApiService) {
            apiService.performPostAction(postId, action).enqueue(object : Callback<Void> {
                override fun onResponse(call: Call<Void>, response: Response<Void>) {
                    if (response.isSuccessful) {
                        Log.d("PostAdapter", "Post action $action successful")
                    } else {
                        Log.e("PostAdapter", "Failed to perform post action: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<Void>, t: Throwable) {
                    Log.e("PostAdapter", "Error performing post action: ${t.message}")
                }
            })
        }

                private fun postReply(content: String, commentId: String?, replyTo: String?) {
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val request = CommentReply(content, commentId ?: "", replyTo ?: "")
                            val response = apiService.replyToComment(request)
                            withContext(Dispatchers.Main) {
                                if (response.isSuccessful && response.body() != null) {
                                    val newReplyResponse = response.body()!!.data.reply
                                    Log.d("PostPagerAdapter", "Reply Response: ${response.body()}")
                                    Toast.makeText(binding.root.context, "Reply sent!", Toast.LENGTH_SHORT).show()

                                    val newReply = Reply(
                                        id = newReplyResponse.id,
                                        username = newReplyResponse.username,
                                        content = newReplyResponse.content,
                                        likes = newReplyResponse.likes,
                                        replyTo = newReplyResponse.replyTo,
                                        createdAt = newReplyResponse.createdAt,
                                        user = newReplyResponse.user
                                    )

                                    val commentIndex = commentAdapter.comments.indexOfFirst { it._id == commentId }
                                    if (commentIndex != -1) {
                                        val comment = commentAdapter.comments[commentIndex]
                                        // Ensure replies is a MutableList
                                        if (comment.replies is MutableList) {
                                            (comment.replies as MutableList).add(newReply)
                                        }
                                        commentAdapter.notifyItemChanged(commentIndex)
                                    }

                                } else {
                                    Toast.makeText(binding.root.context, "Failed to send reply", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("PostPagerAdapter", e.toString())
                            withContext(Dispatchers.Main) {
                                Toast.makeText(binding.root.context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }


                private fun postComment(content: String, postId: String) {
                    CoroutineScope(Dispatchers.IO).launch {
                        try {
                            val request = AddCommentRequest(content, postId)
                            val response = apiService.addComment(request)
                            withContext(Dispatchers.Main) {
                                if (response.isSuccessful) {
                                    val newCommentResponse = response.body()!!.data.comment
                                    Log.d("PostPagerAdapter", "API Response: ${response.body()}")
                                    Toast.makeText(binding.root.context, "Comment posted!", Toast.LENGTH_SHORT).show()
                                    // Convert NewComment to Comment
                                    val newComment = Comment(
                                        _id = newCommentResponse._id,
                                        postId = newCommentResponse.postId,
                                        userId = newCommentResponse.userId,
                                        text = newCommentResponse.text,
                                        likes = newCommentResponse.likes,
                                        repliesCount = newCommentResponse.repliesCount,
                                        replies = newCommentResponse.replies.toMutableList(),
                                        createdAt = newCommentResponse.createdAt,
                                        user = newCommentResponse.user,
                                        isRepliesVisible = false,
                                        isReply = false
                                    )
                                    // Add new comment to the adapter list and notify
                                    commentAdapter.comments.add(newComment)
                                    commentAdapter.notifyItemInserted(commentAdapter.comments.size - 1)
                                } else {
                                    Toast.makeText(binding.root.context, "Failed to post comment", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } catch (e: Exception) {
                            Log.e("PostPagerAdapter", e.toString())
                            withContext(Dispatchers.Main) {
                                Toast.makeText(binding.root.context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
        private fun isUserAuthenticated(context: Context): Boolean {
            if (TokenManager.getToken() == null) {
                showGuestRegisterDialog(context)
                return false
            }
            return true
        }

        private fun extractReplyToUsername(text: String): String? {
            val regex = Regex("@(\\w+)")
            return regex.find(text)?.groupValues?.get(1)
        }

        private fun setReplyTo(username: String) {
            val commentEditText = binding.commentBox.findViewById<EditText>(R.id.editTextReply)

            val mentionText = "@$username "
            val spannable = SpannableString(mentionText)

            val blueColor = ContextCompat.getColor(binding.root.context, R.color.blue)

            spannable.setSpan(
                ForegroundColorSpan(blueColor),
                0,
                mentionText.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            commentEditText.setText(spannable)
            commentEditText.setSelection(spannable.length)
            commentEditText.requestFocus()

            // Show keyboard
            val imm =
                binding.commentBox.context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(commentEditText, InputMethodManager.SHOW_IMPLICIT)
        }

        private fun toggleReplies(comment: Comment) {
            val index = commentAdapter.comments.indexOf(comment)
            if (index != -1) {
                if (!comment.isRepliesVisible) {
                    val replyModels = comment.replies.map {
                        Comment(
                            _id = "",
                            postId = comment.postId,
                            userId = comment.userId,
                            text = it.content,
                            likes = it.likes,
                            repliesCount = 0,
                            replies = mutableListOf(),
                            createdAt = it.createdAt,
                            user = User(
                                id = "",
                                username = it.username ?: "Unknown",
                                name = it.username ?: "Unknown",
                                mainPhotoUrl = ""
                            ),
                            isRepliesVisible = false,
                            isReply = true
                        )
                    }
                    commentAdapter.comments.addAll(index + 1, replyModels)
                    comment.isRepliesVisible = true
                    commentAdapter.notifyItemRangeInserted(index + 1, replyModels.size)
                } else {
                    val replyCount = comment.replies.size
                    commentAdapter.comments.subList(index + 1, index + 1 + replyCount).clear()
                    comment.isRepliesVisible = false
                    commentAdapter.notifyItemRangeRemoved(index + 1, replyCount)
                }
                commentAdapter.notifyItemChanged(index)
            }
        }

        private fun updateEngagementUI(
            wasLiked: Boolean,
            wasDisliked: Boolean,
            isNowLiked: Boolean,
            isNowDisliked: Boolean,
            currentLikes: Int,
            currentDislikes: Int,
            likeCountView: TextView,
            dislikeCountView: TextView,
            likeIcon: ImageView,
            dislikeIcon: ImageView
        ) {
            var updatedLikes = currentLikes
            var updatedDislikes = currentDislikes

            // Like logic
            if (!wasLiked && isNowLiked) updatedLikes++
            else if (wasLiked && !isNowLiked) updatedLikes--

            // Dislike logic
            if (!wasDisliked && isNowDisliked) updatedDislikes++
            else if (wasDisliked && !isNowDisliked) updatedDislikes--

            likeIcon.setImageResource(if (isNowLiked) R.drawable.liked else R.drawable.like)
            dislikeIcon.setImageResource(if (isNowDisliked) R.drawable.disliked else R.drawable.dislike)

            likeCountView.text = updatedLikes.coerceAtLeast(0).toString()
            dislikeCountView.text = updatedDislikes.coerceAtLeast(0).toString()
        }


        private fun setupExoPlayer(videoUrl: String, position: Int) {
            exoPlayer = ExoPlayer.Builder(binding.videoMedia.context).build().also { player ->
                binding.videoMedia.player = player
                val mediaItem = MediaItem.fromUri(videoUrl)
                player.setMediaItem(mediaItem)
                player.prepare()

                player.addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY) {
                            val currentItem = viewPager.currentItem
                            if (currentItem == position) { // Only play if visible
                                player.playWhenReady = true
                            } else {
                                player.playWhenReady = false
                            }
                        } else if (state == Player.STATE_ENDED) {
                            moveToNextVideo()
                        }
                    }
                })
            }
        }

        private fun moveToNextVideo() {
            val nextPosition = adapterPosition + 1
            if (nextPosition < (viewPager.adapter?.itemCount ?: 0)) {
                viewPager.setCurrentItem(nextPosition, true)
            }
        }

        @TargetApi(Build.VERSION_CODES.R)
        private fun setupKeyboardHandling(commentBox: LinearLayout, rootView: View) {
            rootView.setOnApplyWindowInsetsListener { _, insets ->
                val imeHeight = insets.getInsets(WindowInsets.Type.ime()).bottom
                commentBox.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = imeHeight
                }
                insets
            }
        }

        private fun sharePost(post: Post) {
            val context = binding.root.context

            // 1. Trigger API call to share the post
            sharePostToServer(post.id)

            // Custom deep link for your app (adjust host/path as needed)
            val postLink = "https://sparrow.theopensociety.in/community/post?postId=${post.id}"

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, " $postLink")
            }

            // Launch chooser
            val chooser = Intent.createChooser(intent, "Share this post via")
            context.startActivity(chooser)
        }

        private fun sharePostToServer(postId: String) {

            // Use enqueue for async call
            apiService.sharePost(postId).enqueue(object : Callback<ResponseBody> {
                override fun onResponse(call: Call<ResponseBody>, response: Response<ResponseBody>) {
                    if (response.isSuccessful) {
                        Log.d("SharePost", "Post shared successfully on server")
                    } else {
                        Log.e("SharePost", "Server error: ${response.code()}")
                    }
                }

                override fun onFailure(call: Call<ResponseBody>, t: Throwable) {
                    Log.e("SharePost", "Failed to share post: ${t.message}")
                }
            })
        }

        private fun getTimeAgo(date: Date): String {
            val currentTime = System.currentTimeMillis()
            val timeDifference = currentTime - date.time

            val minutes = timeDifference / DateUtils.MINUTE_IN_MILLIS
            val hours = timeDifference / DateUtils.HOUR_IN_MILLIS
            val days = timeDifference / DateUtils.DAY_IN_MILLIS

            return when {
                timeDifference < DateUtils.HOUR_IN_MILLIS -> {
                    "Just now"
                }
                days == 0L -> {
                    "Today"
                }
                days == 1L -> {
                    "Yesterday"
                }
                days < 7 -> {
                    "This week"
                }
                days < 30 -> {
                    "This month"
                }
                else -> {
                    "A while ago"
                }
            }
        }


        fun releasePlayer() {
            exoPlayer?.release()
            exoPlayer = null
        }
    }
}

