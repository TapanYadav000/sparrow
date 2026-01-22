package com.opensociety.sparrow.communitypost

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.bumptech.glide.Glide
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityPostFullScreenBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PostFullScreenActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPostFullScreenBinding
    private var isPlaying: Boolean = true
    private var exoPlayer: ExoPlayer? = null

    @Inject
    lateinit var apiService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize binding
        binding = ActivityPostFullScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        enableEdgeToEdge()

        // Retrieve data from Intent
        val mediaUrl = intent.getStringExtra("IMAGE_URL") ?: intent.getStringExtra("Video_URL")
        val title = intent.getStringExtra("Title")
        val isVideo = intent.hasExtra("Video_URL")

        // Set Title
        binding.title.text = title

        if (isVideo) {
            // Show PlayerView
            binding.videoMedia.apply {
                visibility = View.VISIBLE
                setupExoPlayer(mediaUrl)
//                setupPlayPauseButton()
            }
            binding.imageMedia.visibility = View.GONE
        } else {
            // Show ImageView
            binding.imageMedia.apply {
                visibility = View.VISIBLE
                Glide.with(this@PostFullScreenActivity)
                    .load(mediaUrl)
                    .fitCenter()
                    .into(this)
            }
            binding.videoMedia.visibility = View.GONE
        }

        // Handle button clicks (e.g., like, dislike, comment)
        binding.likeButton.setOnClickListener {
            // Handle like action
        }
        binding.dislikeButton.setOnClickListener {
            // Handle dislike action
        }
        binding.commentButton.setOnClickListener {
            // Open comment dialog or activity
        }
    }
//    private fun setupPlayPauseButton() {
//        // Show play/pause button
//        binding.playPauseButton.apply {
//            visibility = View.VISIBLE
//            setOnClickListener {
//                togglePlayPause()
//            }
//        }
//    }

    private fun setupExoPlayer(mediaUrl: String?) {
        // Initialize ExoPlayer
        exoPlayer = ExoPlayer.Builder(this).build()

        // Create a MediaItem for the video
        val mediaItem = MediaItem.fromUri(mediaUrl ?: "")

        // Set the media item to the ExoPlayer instance
        exoPlayer?.setMediaItem(mediaItem)

        // Prepare the ExoPlayer to play
        exoPlayer?.prepare()

        // Set the player to the PlayerView
        binding.videoMedia.player = exoPlayer

        // Start playing the video automatically
        exoPlayer?.playWhenReady = true
    }

    private fun togglePlayPause() {
        if (isPlaying) {
            exoPlayer?.pause()
            binding.playPauseButton.setImageResource(R.drawable.baseline_play_circle_outline_24) // Replace with your play icon
        } else {
            exoPlayer?.play()
            binding.playPauseButton.setImageResource(R.drawable.baseline_pause_circle_outline_24) // Replace with your pause icon
        }
        isPlaying = !isPlaying
    }
    override fun onStop() {
        super.onStop()
        exoPlayer?.release() // Release the ExoPlayer when the activity stops
    }
}
