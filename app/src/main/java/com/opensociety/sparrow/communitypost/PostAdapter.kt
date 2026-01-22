package com.opensociety.sparrow.communitypost

import android.app.DownloadManager
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.format.DateUtils
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.text.style.URLSpan
import android.text.util.Linkify
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.findFragment
import androidx.lifecycle.ViewModelProvider
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.ListAdapter
import com.bumptech.glide.Glide
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.TokenManager
import com.opensociety.sparrow.databinding.ItemPostBinding
import com.opensociety.sparrow.home.ReportRequest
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
import javax.inject.Inject

class PostAdapter @Inject constructor(
    private val navController: NavController,
    private val apiService: ApiService,
    private val recyclerView: RecyclerView,
    private val onTagClickListener: OnTagClickListener
) : ListAdapter<Post, PostAdapter.PostViewHolder>(PostDiffCallback()) {

    interface OnTagClickListener {
        fun onTagClicked(postType: Int)
    }


    var onUsernameClickListener: ((String) -> Unit)? = null
    var userInfo: UserInfo? = null
    val TAG = "Engagement"

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val binding = ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PostViewHolder(binding, apiService)
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = getItem(position)

        Log.d("PostAdapter", "Binding post at position $position with ID: ${post.id}")
        Log.d("PostAdapter", "posts ${post}")


        holder.bind(
            post,
            onUsernameClickListener,
            apiService,
            userInfo,
            currentList,
            position,
            navController,
            onTagClickListener
        )
        fun appendPosts(newPosts: List<Post>) {
            val currentList = ArrayList(currentList)
            currentList.addAll(newPosts)
            submitList(currentList)
        }

        holder.binding.textTag.setOnClickListener {
            onTagClickListener.onTagClicked(post.category.postType)
        }
        holder.binding.textReplyto.setOnClickListener {
            post.replyTo?.id?.let { replyPostId ->
                val bundle = Bundle().apply {
                    putString("postId", replyPostId)
                }
                holder.itemView.findNavController().navigate(
                    R.id.fullScreenPostFragment,
                    bundle
                )
            }
        }
            holder.binding.buttonMore.setOnClickListener { view ->
                val popupMenu = PopupMenu(view.context, view)
                popupMenu.menuInflater.inflate(R.menu.post_more_menu, popupMenu.menu)

                popupMenu.setOnMenuItemClickListener { item ->
                    val reason = when(item.itemId) {
                        R.id.action_report -> "Report"
                        R.id.action_suggestion -> "Suggestion"
                        R.id.action_feedback -> "Feedback"
                        else -> ""
                    }

                    if (reason.isNotEmpty()) {
                        Log.d("PostAdapter", "$reason clicked for post ID: ${post.id}")

                        // Trigger report API
                        val reportRequest = ReportRequest(
                            reportedUserId = post.author.username,
                            reason = reason,
                            details = "Details about the action", // Optional or add dynamic details
                            postId = post.id
                        )

                        // Call API using coroutine scope (example with lifecycleScope if inside Fragment)
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                val response = apiService.submitReport(reportRequest)
                                withContext(Dispatchers.Main) {
                                    if (response.isSuccessful) {
                                        Toast.makeText(
                                            view.context,
                                            "$reason submitted successfully",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    } else {
                                        Toast.makeText(
                                            view.context,
                                            "Failed to submit $reason",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            } catch (e: Exception) {
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(
                                        view.context,
                                        "Error: ${e.message}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }

                        true
                    } else {
                        false
                    }
                }

                popupMenu.show()
            }



        holder.itemView.setOnClickListener {
            Log.d(
                "PostAdapter",
                "Post clicked at position: $position - Navigating to FullScreenPostFragment"
            )

            val fragment = holder.itemView.findFragment<Fragment>()
            val viewModel =
                ViewModelProvider(fragment.requireActivity()).get(SharedPostViewModel::class.java)

            // Log posts and position
            Log.d(
                "PostAdapter",
                "Setting posts in SharedViewModel. Total posts: ${currentList.size}"
            )
            currentList.forEachIndexed { index, post ->
                Log.d("PostAdapter", "Post $index -> ID: ${post.id}, Title: ${post.title}")
            }
            Log.d("PostAdapter", "Selected post position: $position, Post ID: ${post.id}")

            viewModel.setPosts(currentList, position)

            // ✅ Pass userInfo to the ViewModel
            userInfo?.let { viewModel.setUserInfo(it) }

            try {
                val bundle = Bundle().apply {
                    putString("postId", post.id)
                }
                navController.navigate(R.id.action_communityPost_to_fullScreenPostFragment, bundle)

                Log.d("PostAdapter", "Navigation to FullScreenPostFragment successful")
            } catch (e: Exception) {
                Log.e("PostAdapter", "Navigation failed: ${e.message}")
            }
        }


        holder.binding.replyButton.setOnClickListener {
            Log.d("PostAdapter", "Reply button clicked for post ID: ${post.id}")

            val bundle = Bundle().apply {
                putString("postId", post.id)
                putString("replyTo", post.author.name)
            }

            navController.navigate(R.id.action_communityPost_to_addPostFragment, bundle)
        }
    }

    // Method to find the position of a post by its ID
    private fun getItemPositionById(replyToId: String?): Int {
        return currentList.indexOfFirst { it.id == replyToId }.takeIf { it >= 0 } ?: -1
    }

    // Override onViewDetachedFromWindow to stop video playback when the view is detached
    override fun onViewDetachedFromWindow(holder: PostViewHolder) {
        super.onViewDetachedFromWindow(holder)
        holder.releaseExoPlayer()
    }

    fun appendPosts(newPosts: List<Post>) {
        val updatedList = ArrayList(currentList)
        updatedList.addAll(newPosts)
        submitList(updatedList)
    }

    class PostViewHolder(var binding: ItemPostBinding, private val apiService: ApiService) :
        RecyclerView.ViewHolder(binding.root) {

        public var exoPlayer: ExoPlayer? = null
        private var isPlaying = false
        private val handler = Handler(Looper.getMainLooper())
        private var currentPost: Post? = null

        // Static variable to track the currently playing ExoPlayer
        companion object {
            private var currentlyPlayingPlayer: ExoPlayer? = null
        }

        fun bind(
            post: Post,
            onUsernameClickListener: ((String) -> Unit)?,
            apiService: ApiService,
            userInfo: UserInfo?,
            posts: List<Post>,  // <-- added
            position: Int,       // <-- added
            navController: NavController,
            onTagClickListener: OnTagClickListener
        ) {
            // Bind data to the UI elements in the item layout
            binding.textTitle.text = post.title

            currentPost = post
            val content = post.content

            if (!content.isNullOrBlank()) {
                val spannableContent = SpannableString(content)

                // Auto-link web URLs
                Linkify.addLinks(spannableContent, Linkify.WEB_URLS)

                // Customize link appearance
                val urlSpans = spannableContent.getSpans(0, content.length, URLSpan::class.java)
                for (span in urlSpans) {
                    val start = spannableContent.getSpanStart(span)
                    val end = spannableContent.getSpanEnd(span)
                    spannableContent.removeSpan(span)
                    val clickableSpan = object : ClickableSpan() {
                        override fun onClick(widget: View) {
                            val context = widget.context
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(span.url))
                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            context.startActivity(intent)
                        }

                        override fun updateDrawState(ds: TextPaint) {
                            super.updateDrawState(ds)
                            ds.color = ContextCompat.getColor(binding.root.context, R.color.blue)
                            ds.isUnderlineText = true
                        }
                    }
                    spannableContent.setSpan(
                        clickableSpan,
                        start,
                        end,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                    )
                }

                // Set content and make visible
                binding.textContent.text = spannableContent
                binding.textContent.visibility = View.VISIBLE
                binding.textContent.movementMethod = LinkMovementMethod.getInstance()
                binding.textContent.highlightColor = Color.TRANSPARENT

            } else {
                binding.textContent.visibility = View.GONE // or INVISIBLE
            }

            val (tagText, backgroundRes) = when (post.category.postType) {
//                0 -> "Sparrow" to R.drawable.bg_trending
                1 -> "Acedemic Exchange" to R.drawable.bg_opportunity
                2 -> "Opportunity" to R.drawable.bg_events
                3 -> "Events" to R.drawable.bg_confession
                4 -> "Confession" to R.drawable.bg_mycampus
                5 -> "My Campus" to R.drawable.bg_askhelp
                6 -> "Ask Help" to R.drawable.bg_askhelp
                else -> null to null
            }

            if (tagText != null && backgroundRes != null) {
                binding.textTag.text = "s/$tagText"
                binding.textTag.setBackgroundResource(backgroundRes)
                binding.textTag.visibility = View.VISIBLE
                binding.textTag.setOnClickListener {
                    post.category.postType?.let {
                        onTagClickListener.onTagClicked(it)
                    }
                }
            } else {
                binding.textTag.visibility = View.GONE
            }



            if (post.replyTo != null) {
                val authorName = post.replyTo?.author?.name ?: "Unknown Author"
                val replyText = "Replying to: $authorName"

                // Ensure you're using the correct context (activity context, fragment context, or itemView context)
                val appContext = binding.root.context // or use requireContext() if inside Fragment

                // Create a SpannableString to set part of the text in blue
                val spannableString = SpannableString(replyText)

                // Set "Replying to: " part color to blue
                spannableString.setSpan(
                    ForegroundColorSpan(ContextCompat.getColor(appContext, R.color.blue)),
                    0,
                    "Replying to: ".length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )

                // Apply the spannable text to the TextView
                binding.textReplyto.apply {
                    text = spannableString
                    visibility = View.VISIBLE
                }
            } else {
                binding.textReplyto.visibility = View.GONE
            }


            binding.textUsername.text = post.author.name
            // ✅ Show blue tick if user is verified
            // If your API sends "true"/"false" as String
            val isVerified = post.author.isVerified.equals("true", ignoreCase = true)

            binding.blueTick.visibility = if (isVerified) View.VISIBLE else View.GONE


            // Load profile photo into ImageView using Glide
            Glide.with(binding.imageProfile.context)
                .load(post.author.mainPhotoUrl) // load the URL
                .circleCrop() // Make it circular, optional
                .into(binding.imageProfile) // target ImageView


            // Set up ExoPlayer
            setupExoPlayer(post)
            Log.d("PostAdapter", "Reply To ${post.replyTo}")

            exoPlayer?.playWhenReady = true
            // Load the post image if available
            if (!post.mediaUrl.isNullOrEmpty()) {
                binding.mediaContainer.visibility = View.VISIBLE
                binding.imageMedia.visibility = View.VISIBLE

                Glide.with(binding.imageMedia.context)
                    .load(post.mediaUrl) // Load the post's image URL
                    .centerCrop() // Adjust scale type
                    .into(binding.imageMedia)

            } else {
                binding.imageMedia.visibility = View.GONE
                binding.mediaContainer.visibility = View.GONE
            }


            // Format the timestamp based on the difference from the current time
            val date = post.createdAt.toDate()

            binding.timestamp.text = getTimeAgo(date)

            // Set click listener for username
            binding.textUsername.setOnClickListener {
                onUsernameClickListener?.invoke(post.author.username) // Trigger the listener
            }
            binding.buttonShare.setOnClickListener {
                sharePost(post)
            }
            binding.shareCount.text = post.engagement.shares.toString()

            binding.iconPdf.setOnClickListener {
                val context = binding.iconPdf.context
                val request = DownloadManager.Request(Uri.parse(post.mediaUrl))
                request.setTitle("Downloading PDF")
                request.setDescription("Downloading ${post.title}")
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                request.setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "${post.title}.pdf"
                )

                val downloadManager =
                    context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                downloadManager.enqueue(request)
            }


            // Bind Like, Dislike, and Comment counts
            var currentLikes = post.engagement.likes
            var currentDislikes = post.engagement.dislikes

            Log.d("Engagement", "Post ID: ${post.id}")
            Log.d(
                "Engagement",
                "Initial Likes: $currentLikes, Dislikes: $currentDislikes, Comments: ${post.engagement.commentsCount}"
            )

            binding.likeCount.text = currentLikes.toString()
            binding.dislikeCount.text = currentDislikes.toString()

            binding.commentCount.text = post.engagement.commentsCount.toString()

            // Access the like and dislike ImageViews within their respective LinearLayouts
            val likeImageView = binding.likeButton.findViewById<ImageView>(R.id.icon_like)
            val dislikeImageView = binding.dislikeButton.findViewById<ImageView>(R.id.icon_dislike)
            val TAG = "Engagement"
            // Update the like and dislike icons based on user interactions
            if (userInfo != null) {
                Log.d(TAG, "User liked posts: ${userInfo.liked}")
                Log.d(TAG, "User disliked posts: ${userInfo.disliked}")

                if (userInfo.liked.contains(post.id)) {
                    likeImageView.setImageResource(R.drawable.liked)
                    Log.d(TAG, "User has liked this post. Showing liked icon.")
                } else {
                    likeImageView.setImageResource(R.drawable.heartpost)
                    Log.d(TAG, "User has NOT liked this post. Showing default like icon.")
                }

                if (userInfo.disliked.contains(post.id)) {
                    dislikeImageView.setImageResource(R.drawable.disliking)
                    Log.d(TAG, "User has disliked this post. Showing disliked icon.")
                } else {
                    dislikeImageView.setImageResource(R.drawable.dontike)
                    Log.d(TAG, "User has NOT disliked this post. Showing default dislike icon.")
                }
            } else {
                Log.w(TAG, "UserInfo is null. Showing default icons.")
                likeImageView.setImageResource(R.drawable.heartpost)
                dislikeImageView.setImageResource(R.drawable.dontike)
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


            // Log detailed userInfo state (liked and disliked posts)
            Log.d("PostAdapter", "UserInfo liked posts: ${userInfo?.liked}")
            Log.d("PostAdapter", "UserInfo disliked posts: ${userInfo?.disliked}")

            binding.commentButton.setOnClickListener {
                Log.d("PostAdapter", "Comment button clicked")

                val fragment = binding.root.findFragment<Fragment>()
                val viewModel =
                    ViewModelProvider(fragment.requireActivity()).get(SharedPostViewModel::class.java)

                Log.d("PostAdapter", "Setting posts in SharedViewModel. Total posts: ${posts.size}")
                posts.forEachIndexed { index, post ->
                    Log.d("PostAdapter", "Post $index -> ID: ${post.id}, Title: ${post.title}")
                }

                Log.d("PostAdapter", "Selected post position: $position, Post ID: ${post.id}")
                viewModel.setPosts(posts, position)

                if (userInfo != null) {
                    viewModel.setUserInfo(userInfo)
                    navController.navigate(R.id.action_communityPost_to_fullScreenPostFragment)
                    Log.d("PostAdapter", "Navigation to FullScreenPostFragment successful")
                } else {
                    Log.e("PostAdapter", "UserInfo is null — cannot navigate")
                }
            }


            // Check content type and display the appropriate media
            if (post.contentType == "video" && !post.mediaUrl.isNullOrEmpty()) {
                binding.videoMedia.visibility = View.VISIBLE
                binding.imageMedia.visibility = View.GONE
                binding.mediaContainer.visibility = View.VISIBLE
                binding.videoContainer.visibility = View.VISIBLE
                binding.pdfName.visibility = View.GONE
                binding.pdfContainer.visibility = View.GONE
                binding.iconPdf.visibility = View.GONE
                // If there's a currently playing video, stop it
                currentlyPlayingPlayer?.pause()

                // Set the new ExoPlayer to the static variable to track it
                currentlyPlayingPlayer = exoPlayer

                exoPlayer?.playWhenReady = true

                exoPlayer?.addListener(object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        when (state) {
                            Player.STATE_READY -> {
                                if (isPlaying) {
                                    startSeekBarUpdate()
                                }
                            }

                            Player.STATE_ENDED -> {
                                stopSeekBarUpdate()
                                isPlaying = false
                            }
                        }
                    }
                })

                // Constrain line separator below video
                updateLineSeparatorBelow(binding.mediaContainer)
            } else if (post.contentType == "photo" && !post.mediaUrl.isNullOrEmpty()) {
                // Display image view
                binding.imageMedia.visibility = View.VISIBLE
                binding.videoMedia.visibility = View.GONE
                binding.mediaContainer.visibility = View.VISIBLE
                binding.videoContainer.visibility = View.GONE
                binding.pdfName.visibility = View.GONE
                binding.pdfContainer.visibility = View.GONE
                binding.iconPdf.visibility = View.GONE

                Glide.with(binding.imageMedia.context)
                    .load(post.mediaUrl)
                    .centerCrop()
                    .into(binding.imageMedia)
                // Set click listener for image to open in full screen
                /*   binding.imageMedia.setOnClickListener {
                       val context = binding.imageMedia.context
                       val intent = Intent(context, PostFullScreenActivity::class.java)
                       intent.putExtra("IMAGE_URL", post.mediaUrl)
                       intent.putExtra("Title", post.title)
                       context.startActivity(intent)
                   }*/
                // Constrain line separator below image
                updateLineSeparatorBelow(binding.mediaContainer)
            } else if (post.contentType == "document" && !post.mediaUrl.isNullOrEmpty()) {
                // Display PDF icon
                binding.pdfContainer.visibility = View.VISIBLE
                binding.pdfName.visibility = View.VISIBLE
                binding.iconPdf.visibility = View.VISIBLE
                binding.imageMedia.visibility = View.GONE
                binding.videoMedia.visibility = View.GONE
                binding.mediaContainer.visibility = View.VISIBLE
                binding.videoContainer.visibility = View.GONE

                binding.iconPdf.setOnClickListener {
                    val context = binding.iconPdf.context
                    val downloadIntent = Intent(Intent.ACTION_VIEW, Uri.parse(post.mediaUrl))
                    context.startActivity(downloadIntent)
                }
                binding.pdfName.text = post.content.toString()
                // Constrain line separator below document
                updateLineSeparatorBelow(binding.mediaContainer)
            } else {
                // Hide both if no mediaUrl is available
                binding.imageMedia.visibility = View.GONE
                binding.videoMedia.visibility = View.GONE
                binding.mediaContainer.visibility = View.GONE
                binding.pdfContainer.visibility = View.GONE
                binding.pdfName.visibility = View.GONE
                binding.iconPdf.visibility = View.GONE
            }

            // Constrain line separator below text content
            updateLineSeparatorBelow(binding.textContent)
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

            likeIcon.setImageResource(if (isNowLiked) R.drawable.liked else R.drawable.heartpost)
            dislikeIcon.setImageResource(if (isNowDisliked) R.drawable.disliking else R.drawable.dontike)

            likeCountView.text = updatedLikes.coerceAtLeast(0).toString()
            dislikeCountView.text = updatedDislikes.coerceAtLeast(0).toString()
        }


        private fun setupExoPlayer(post: Post) {
            releaseExoPlayer()
            exoPlayer = ExoPlayer.Builder(binding.root.context).build()

            val mediaItem = MediaItem.fromUri(post.mediaUrl ?: "")
            exoPlayer?.setMediaItem(mediaItem)
            exoPlayer?.prepare()

            binding.videoMedia.player = exoPlayer

            // Start playing the video automatically
            exoPlayer?.playWhenReady = true
        }


        // Start updating SeekBar
        private fun startSeekBarUpdate() {
            handler.postDelayed(object : Runnable {
                override fun run() {
                    exoPlayer?.currentPosition?.let {
                        handler.postDelayed(this, 500)  // Update every 500ms
                    }
                }
            }, 500)
        }

        // Stop updating SeekBar
        private fun stopSeekBarUpdate() {
            handler.removeCallbacksAndMessages(null)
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

        private fun updateLineSeparatorBelow(view: View) {
//            binding.separatorLine.visibility=View.VISIBLE
            val params = binding.separatorLine.layoutParams as ConstraintLayout.LayoutParams
            params.topToBottom = view.id
            binding.separatorLine.layoutParams = params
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
                override fun onResponse(
                    call: Call<ResponseBody>,
                    response: Response<ResponseBody>
                ) {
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

        // Function to return the "time ago" format (similar to Twitter)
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


        private fun isUserAuthenticated(context: Context): Boolean {
            if (TokenManager.getToken() == null) {
                showGuestRegisterDialog(context)
                return false
            }
            return true
        }

        //        fun releaseExoPlayer() {
//            if (exoPlayer != null) {
//                exoPlayer?.release()
//                exoPlayer = null
//
//                if (currentlyPlayingPlayer == exoPlayer) {
//                    currentlyPlayingPlayer = null
//                }
//            }
//        }
        fun playVideo() {
            val post = currentPost ?: return
            if (post.contentType != "video") return  // Only play if it's a video

            if (exoPlayer == null) {
                exoPlayer = ExoPlayer.Builder(binding.root.context).build().apply {
                    setMediaItem(MediaItem.fromUri(post.mediaUrl))  // ✅ pass the mediaUrl
                    prepare()
                }
                binding.videoMedia.player = exoPlayer
            }
            exoPlayer?.playWhenReady = true
        }

        fun releaseExoPlayer() {
            exoPlayer?.release()
            exoPlayer = null
        }

        fun getBoundPost(): Post? = currentPost
    }

    class PostDiffCallback : DiffUtil.ItemCallback<Post>() {
        override fun areItemsTheSame(oldItem: Post, newItem: Post): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Post, newItem: Post): Boolean {
            return oldItem == newItem
        }
    }

}
