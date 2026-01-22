package com.opensociety.sparrow.calls

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import io.socket.client.Socket
import com.bumptech.glide.Glide
import com.opensociety.sparrow.databinding.ActivityCallBinding
import com.opensociety.sparrow.inboxdata.Member
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.opensociety.sparrow.api.TokenManager
import dagger.hilt.android.AndroidEntryPoint
import io.socket.client.IO
import org.json.JSONObject
import org.webrtc.SurfaceViewRenderer
import java.net.URISyntaxException
import javax.inject.Inject

@AndroidEntryPoint
class CallActivity : AppCompatActivity() {

    // Use viewModels() to get the CallManager ViewModel
    private val callManager: CallManager by viewModels()
    private lateinit var binding: ActivityCallBinding // Use your binding class here

    // Inject the SurfaceViewRenderer using Hilt
    @Inject
    lateinit var remoteView: SurfaceViewRenderer

    @Inject
    lateinit var socket: Socket


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCallBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize socket connection
        initializeSocketConnection()
//        if (callManager == null) {
//            Log.e("CallActivity", "CallManager is null. Cannot initiate call.")
//            return
//        }

        // Handle socket events
        setupSocketListeners()

        val isIncomingCall =
            intent.getBooleanExtra("IS_INCOMING_CALL", false)// Flag to determine call type

        // Retrieve caller and receiver info from Intent
        val callerId = intent.getStringExtra("CALLER_ID") ?: ""
        val receiverId = intent.getStringExtra("RECEIVER_ID") ?: ""
        // Retrieve members list from Intent
        val membersJson = intent.getStringExtra("MEMBERS") ?: "[]"
        val members: List<Member> =
            Gson().fromJson(membersJson, object : TypeToken<List<Member>>() {}.type)
        // Log incoming call information
        Log.d("CallActivity", "isIncomingCall: $isIncomingCall")
        Log.d("CallActivity", "Caller ID: $callerId")
        Log.d("CallActivity", "Receiver ID: $receiverId")
        Log.d("CallActivity", "Members: $members")

        if (isIncomingCall) {
            // This activity is for answering a call
            binding.callButton.visibility = View.GONE // Hide the call button
            binding.answerButton.visibility = View.VISIBLE // Show the answer button
            binding.endCallButton.visibility =
                View.VISIBLE // Show the end call button after answering
            Log.d("CallActivity", "Incoming call UI setup complete.")
        } else {
            // This activity is for initiating a call
            binding.callButton.visibility = View.VISIBLE // Show the call button
            binding.answerButton.visibility = View.GONE // Hide the answer button
            binding.endCallButton.visibility = View.GONE // Hide the end call button initially
            Log.d("CallActivity", "Outgoing call UI setup complete.")
        }

        binding.callerName.text = callerId // Display the caller's name

        binding.callerName.text = intent.getStringExtra("name")
        Glide.with(this).load(intent.getStringExtra("userPhotoUrl"))
            .into(binding.profileImage)

        // Set up call initiation
        binding.callButton.setOnClickListener {
            try {
                if (callManager != null) {
                    Log.d("CallActivity", "CallManager is available. Initiating call...")
                    callManager.initiateCall(callerId, receiverId)
                    Log.d("CallActivity", "Call initiated.")
                    binding.endCallButton.visibility = View.VISIBLE
                } else {
                    Log.e("CallActivity", "CallManager is null.")
                    Toast.makeText(
                        this,
                        "Unable to initiate call. CallManager is not available.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e("CallActivity", "Error while initiating call: ${e.message}")
                e.printStackTrace()
            }
        }


//        binding.answerButton.setOnClickListener {
//            // Retrieve the call ID and answer the call
//            val callId = intent.getStringExtra("CALL_ID") ?: ""
//            Log.d("CallActivity", "Answer button clicked. Call ID: $callId")
//            callManager.answerCall(callId)
//            binding.endCallButton.visibility = View.VISIBLE
//        }

        // End call button
        binding.endCallButton.setOnClickListener {
            Log.d("CallActivity", "End call button clicked.")
            callManager.endCall()

            Handler(Looper.getMainLooper()).postDelayed({
                finish() // Close the call activity after delay
            }, 1000) // Delay for 1 second
        }
    }

    private fun connectSocket() {
        socket.connect()
        Log.d("CallActivity", "Socket connected in CallActivity.")
    }

    private fun initializeSocketConnection() {
        val token = TokenManager.getToken() // Fetch token dynamically
        val opts = IO.Options().apply {
            auth = mapOf("token" to token) // Add token for authentication
        }
        socket = try {
            IO.socket("https://203c-2405-201-6005-8c7-24b5-1cb4-fd7d-5b3f.ngrok-free.app", opts).apply {
                on(Socket.EVENT_CONNECT) {
                    Log.d(
                        "CallActivity",
                        "Socket connected successfully at ${System.currentTimeMillis()}."
                    )
                }
                on(Socket.EVENT_DISCONNECT) {
                    Log.d("CallActivity", "Socket disconnected.")
                }
                on(Socket.EVENT_CONNECT_ERROR) { args ->
                    Log.e("CallActivity", "Socket connection error: ${args.joinToString()}")
                }
                connect() // Start socket connection
            }
        } catch (e: URISyntaxException) {
            Log.e("CallActivity", "Socket initialization failed: ${e.message}")
            throw e
        }
    }


    private fun setupSocketListeners() {
        socket.on("REC_CALL") { args ->
            Log.d("CallActivity", "Received REC_CALL event: $args")
            handleIncomingCall(args)
        }

        socket.on("REC_ANSWER") { args ->
            Log.d("CallActivity", "Received REC_ANSWER event: $args")
            handleAnswerCall(args)
        }
    }

    private fun handleIncomingCall(args: Array<Any>) {
        if (args.isNotEmpty()) {
            val data = args[0] as? JSONObject
            data?.let {
                val callerId = it.optString("callerId")
                val offer = it.optString("offer")
                if (callerId != null && offer != null) {
                    callManager.handleIncomingCall(callerId, offer, this)
                } else {
                    Log.e("CallActivity", "Invalid data in REC_CALL: $data")
                }
            }
        }
    }

    private fun handleAnswerCall(args: Array<Any>) {
        if (args.isNotEmpty()) {
            val data = args[0] as? JSONObject
            data?.let {
                val answer = it.optString("answer")
                if (answer != null) {
                    Log.d("CallActivity", "Call answered by: $answer")
                } else {
                    Log.e("CallActivity", "Invalid data in REC_ANSWER: $data")
                }
            }
        }
    }


    // Handle socket reconnection (optional)
    private fun reconnectSocket() {
        if (!socket.connected()) {
            socket.connect()
            Log.d("CallActivity", "Socket reconnected.")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        socket.disconnect()

        Log.d("CallActivity", "Socket disconnected in onDestroy.")

    }

    override fun onResume() {
        super.onResume()
        socket.connect()
        Log.d("CallActivity", "Socket reconnected in onResume.")

    }

    override fun onPause() {
        super.onPause()
        socket.disconnect()
        Log.d("CallActivity", "Socket disconnected in onPause.")
    }


    override fun onStop() {
        super.onStop()
        Log.d("CallActivity", "onStop called.")
    }

}


