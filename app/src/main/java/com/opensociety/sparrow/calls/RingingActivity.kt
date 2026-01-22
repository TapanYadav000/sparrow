package com.opensociety.sparrow.calls

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.opensociety.sparrow.databinding.ActivityRingingBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RingingActivity : AppCompatActivity() {

    private val callManager: CallManager by viewModels()

    private lateinit var binding: ActivityRingingBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRingingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Retrieve caller info from Intent
        val callerId = intent.getStringExtra("callerId") ?: ""

        // Show caller's name
        binding.callerName.text = callerId

        // Answer Call
        binding.answerCallButton.setOnClickListener {
            val callId = intent.getStringExtra("callId") ?: ""
            val callerId = intent.getStringExtra("callerId") ?: ""
            val offer = intent.getStringExtra("offer") ?: ""

            // Ensure callerId is not empty before proceeding
            if (callerId.isNotEmpty()) {
                callManager.answerCall(callId, callerId, offer)  // Pass callerId as well

                // Move to In Call screen
                val intent = Intent(this, InCallActivity::class.java).apply {
                    putExtra("callerId", callerId)
                    putExtra("callId", callId)
                }
                startActivity(intent)
                finish() // Close the ringing screen
            } else {
                Log.e("RingingActivity", "Caller ID is empty.")
            }
        }


        // Reject Call
        binding.rejectCallButton.setOnClickListener {
            callManager.endCall() // End the call
            finish() // Close the ringing screen
        }
    }
}
