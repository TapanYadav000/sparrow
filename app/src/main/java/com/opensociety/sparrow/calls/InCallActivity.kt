package com.opensociety.sparrow.calls

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.opensociety.sparrow.databinding.ActivityInCallBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InCallActivity : AppCompatActivity() {

    private val callManager: CallManager by viewModels()

    private lateinit var binding: ActivityInCallBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInCallBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Setup WebRTC video views
        binding.localVideoView.init(callManager.eglBaseContext, null)
        binding.remoteVideoView.init(callManager.eglBaseContext, null)

        // Start rendering the local and remote video streams
        callManager.setupLocalVideo(binding.localVideoView)
        callManager.setupRemoteVideo(binding.remoteVideoView)

        // End the call
        binding.endCallButton.setOnClickListener {
            callManager.endCall()
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Clean up the video views and WebRTC connection
        callManager.disconnect()
        binding.localVideoView.release()
        binding.remoteVideoView.release()
    }
}
