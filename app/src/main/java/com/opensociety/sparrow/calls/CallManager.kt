package com.opensociety.sparrow.calls

import android.util.Log
import com.opensociety.sparrow.api.ApiService
import java.util.UUID
import javax.inject.Inject
import org.webrtc.PeerConnection
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraMetadata
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import io.socket.client.Socket
import org.json.JSONObject
import org.webrtc.SurfaceViewRenderer


import org.webrtc.*

@HiltViewModel
class CallManager @Inject constructor(
    private val apiService: ApiService,
    private val context: Context,
    private val remoteView: SurfaceViewRenderer,
    private val socket: Socket
)  : ViewModel() { // Extend ViewModel{

    private lateinit var peerConnectionFactory: PeerConnectionFactory
    private var peerConnection: PeerConnection? = null
    private var currentCallId: String? = null
    private val offerQueue = mutableListOf<CallOffer>()
    private val iceCandidatesQueue = mutableListOf<IceCandidate>() // Queue for ICE candidates to be sent later
    lateinit var eglBase: EglBase // Add EglBase for video rendering
    lateinit var eglBaseContext: EglBase.Context // Expose the EglBase context
    private var receiverId: String = ""
    private val iceServers = listOf(
        PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer()
    )
    private var isIceGatheringComplete = false // Track ICE gathering state




    init {
        initializePeerConnectionFactory()
        initializeEglBase()
        connectSocket()
    }
    // Method to connect the socket
    private fun connectSocket() {
        if (!socket.connected()) {
            socket.connect()
            Log.d("CallManager", "Socket connected.")
        } else {
            Log.d("CallManager", "Socket already connected.")
        }

        if (socket.connected()) {
            offerQueue.forEach { offer ->
                sendOfferImmediately(JSONObject().apply {
                    put("callerId", offer.callerId)
                    put("receiverId", offer.receiverId)
                    put("offer", offer.offer)
                })
            }
            offerQueue.clear()
        }

        setupSocketListeners()
    }
    private fun setupSocketListeners() {
        socket.on("REC_ICE") { args ->
            val data = args[0] as JSONObject
            val iceCandidate = data.getJSONObject("ice")
            val candidate = IceCandidate(
                iceCandidate.getString("sdpMid"),
                iceCandidate.getInt("sdpMLineIndex"),
                iceCandidate.getString("candidate")
            )
            peerConnection?.addIceCandidate(candidate)
            Log.d("CallManager", "Received ICE candidate: $candidate")
        }

        socket.on("REC_ANSWER") { args ->
            val data = args[0] as JSONObject
            val answer = data.getString("answer")
            val callerId = data.getString("callerId")

            Log.d("CallManager", "Received answer for call ID: $callerId with description: $answer")
            handleReceivedAnswer(receiverId, answer)
            sendQueuedIceCandidates(receiverId, callerId)
        }
    }

    private fun handleReceivedAnswer(callerId: String, answer: String) {
        val remoteSdp = SessionDescription(SessionDescription.Type.ANSWER, answer)
        peerConnection?.setRemoteDescription(object : SdpObserver {
            override fun onSetSuccess() {
                Log.d("CallManager", "Remote answer set successfully for call ID: $callerId.")
            }

            override fun onSetFailure(error: String) {
                Log.e("CallManager", "Failed to set remote answer: $error")
            }

            override fun onCreateSuccess(sdp: SessionDescription) {}
            override fun onCreateFailure(error: String) {}
        }, remoteSdp)
    }


    private fun initializePeerConnectionFactory() {
        // Initialize the PeerConnectionFactory
        PeerConnectionFactory.initialize(PeerConnectionFactory.InitializationOptions.builder(context).createInitializationOptions())
        peerConnectionFactory = PeerConnectionFactory.builder()
            .createPeerConnectionFactory()
    }
    private fun initializeEglBase() {
        eglBase = EglBase.create()
        eglBaseContext = eglBase.eglBaseContext // Initialize EglBase context
    }
    private fun buildCameraCapturer(): VideoCapturer {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val ids = manager.cameraIdList
        var foundCamera = false
        var cameraId = ""

        for (id in ids) {
            val characteristics = manager.getCameraCharacteristics(id)
            val cameraLensFacing = characteristics.get(CameraCharacteristics.LENS_FACING)

            if (cameraLensFacing == CameraMetadata.LENS_FACING_FRONT) {
                foundCamera = true
                cameraId = id
            }
        }

        if (!foundCamera && ids.isNotEmpty()) {
            cameraId = ids.first()
        }

        return Camera2Capturer(context, cameraId, null)
    }

    // Updated handleIncomingCall to accept Activity context
    fun handleIncomingCall(callerId: String, offer: String, activityContext: Context) {
        Log.d("CallManager", "Incoming call from: $callerId")
        // Ensure peerConnection is created before setting the remote description
        if (peerConnection == null) {
            createPeerConnection() // Ensure PeerConnection is initialized
        }
        currentCallId = callerId
        val remoteSdp = SessionDescription(SessionDescription.Type.OFFER, offer)

        peerConnection?.setRemoteDescription(object : SdpObserver {
            override fun onSetSuccess() {
                Log.d("CallManager", "Remote offer set successfully.")

                Log.d("CallManager", "Remote offer set successfully.")
                startRingingActivity(callerId, offer, activityContext)
            }

            override fun onSetFailure(error: String) {
                Log.e("CallManager", "Failed to set remote description: $error")
            }

            override fun onCreateSuccess(sdp: SessionDescription) {}
            override fun onCreateFailure(error: String) {}
        }, remoteSdp)
    }
    fun setupLocalVideo(localView: SurfaceViewRenderer) {
        val videoCapturer = buildCameraCapturer()
        val surfaceTextureHelper = SurfaceTextureHelper.create("CaptureThread", eglBaseContext)

        val videoSource = peerConnectionFactory.createVideoSource(videoCapturer.isScreencast).apply {
            videoCapturer.initialize(surfaceTextureHelper, context, this.capturerObserver)
            videoCapturer.startCapture(1024, 720, 30)
        }

        val localVideoTrack = peerConnectionFactory.createVideoTrack("LOCAL_VIDEO_TRACK", videoSource)
        localVideoTrack.addSink(localView)
    }

    fun setupRemoteVideo(remoteView: SurfaceViewRenderer) {
        // Create a video source for the remote video track
        val remoteVideoSource = peerConnectionFactory.createVideoSource(false) // Create a video source

        // Create the remote video track using the created video source
        val remoteVideoTrack = peerConnectionFactory.createVideoTrack("REMOTE_VIDEO_TRACK", remoteVideoSource)

        // Add the remote video track to the peer connection
        peerConnection?.addTrack(remoteVideoTrack)

        // Add the remote video track's sink to the remote view
        remoteVideoTrack.addSink(remoteView) // Add the sink to display the remote video
    }

    fun initiateCall(callerId: String, receiverId: String) {
        Log.d("CallActivity", "Initiating call from $callerId to $receiverId")
        try {
            currentCallId = generateCallId() // Generate a unique call ID
            Log.d("CallActivity", "Call ID generated: $currentCallId")

            createPeerConnection()

            Log.d("CallActivity", "Peer connection created successfully.")

            createOffer(callerId, receiverId)

            Handler(Looper.getMainLooper()).postDelayed({
                createOffer(callerId, receiverId)
            }, 500)
        } catch (e: Exception) {
            Log.e("CallActivity", "Error initiating call: ${e.message}")
            e.printStackTrace()
        }
    }

    fun answerCall(callId: String, callerId: String, offer: String) {
        currentCallId = callerId
        createPeerConnection()

        val remoteSdp = SessionDescription(SessionDescription.Type.OFFER, offer)
        peerConnection?.setRemoteDescription(object : SdpObserver {
            override fun onSetSuccess() {
                Log.d("CallManager", "Remote offer set successfully for answering call.")
                emitAnswerCall(callerId, callId)
                createAnswer(callerId)
            }

            override fun onSetFailure(error: String) {
                Log.e("CallManager", "Failed to set remote description: $error")
            }

            override fun onCreateSuccess(sdp: SessionDescription) {}
            override fun onCreateFailure(error: String) {}
        }, remoteSdp)
    }



    fun endCall() {
        peerConnection?.close()
        peerConnection = null
        currentCallId = null
    }

    fun disconnect() {
        if (socket.connected()) {
            socket.disconnect()
            Log.d("CallManager", "Socket disconnected.")
        }
        endCall() // Cleanup call resources
    }

    private fun startRingingActivity(callerId: String, offer: String, activityContext: Context) {
        val intent = Intent(activityContext, RingingActivity::class.java).apply {
            putExtra("callerId", callerId)
            putExtra("callId", currentCallId)
            putExtra("offer", offer)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        activityContext.startActivity(intent)
        Log.d("CallManager", "Starting RingingActivity for caller: $callerId")
    }
    // New method to emit ANSWER_CALL event
    private fun emitAnswerCall(callerId: String, callId: String) {
        val answerData = mapOf(
            "callerId" to callerId,
            "callId" to callId
        )

        // Emit the event to the socket server
        socket.emit("ANSWER_CALL", answerData)
        Log.d("CallManager", "Emitted ANSWER_CALL for call ID: $callId")
    }
    private fun createPeerConnection() {
        if (peerConnection != null) {
            Log.d("CallManager", "PeerConnection already exists.")
            return
        }

        val rtcConfig = PeerConnection.RTCConfiguration(iceServers)
        peerConnection = peerConnectionFactory.createPeerConnection(rtcConfig, object : PeerConnection.Observer {
            override fun onIceCandidate(candidate: IceCandidate) {
                Log.d("CallManager", "New ICE candidate generated: $candidate")
                sendIceCandidate(candidate) // Send ICE candidate to the signaling server
                iceCandidatesQueue.add(candidate) // Store for later use if needed
            }
            override fun onSignalingChange(signalingState: PeerConnection.SignalingState) {
                Log.d("CallManager", "Signaling state changed: $signalingState")
            }

            override fun onIceConnectionChange(iceConnectionState: PeerConnection.IceConnectionState) {
                Log.d("CallManager", "ICE connection state changed: $iceConnectionState")
            }

            override fun onIceConnectionReceivingChange(receiving: Boolean) {
                Log.d("CallManager", "ICE connection receiving change: $receiving")
            }

            override fun onIceGatheringChange(gatheringState: PeerConnection.IceGatheringState) {
                Log.d("CallManager", "ICE gathering state changed: $gatheringState")
                if (gatheringState == PeerConnection.IceGatheringState.COMPLETE) {
                    Log.d("CallManager", "ICE gathering completed.")
                    sendQueuedIceCandidates(receiverId, currentCallId!!)
                }
            }


            override fun onAddStream(mediaStream: MediaStream) {
                Log.d("CallManager", "Remote stream added: ${mediaStream.id}")
                val remoteVideoTrack = mediaStream.videoTracks.firstOrNull()
                remoteVideoTrack?.let {
                    it.addSink(remoteView)
                    Log.d("CallManager", "Remote video track added.")
                }
            }

            override fun onRemoveStream(mediaStream: MediaStream) {
                Log.d("CallManager", "Stream removed: ${mediaStream.id}")
            }

            override fun onDataChannel(dataChannel: DataChannel) {
                Log.d("CallManager", "Data channel opened: ${dataChannel.label()}")
            }
            override fun onRenegotiationNeeded() {
                Log.d("CallManager", "Renegotiation needed")
            }

            override fun onIceCandidatesRemoved(candidates: Array<IceCandidate>) {
                Log.d("CallManager", "ICE candidates removed: ${candidates.joinToString()}")
            }
        })
        Log.d("CallManager", "PeerConnection created.")
        createMediaStream()
    }

    private fun createMediaStream() {
        Log.d("CallManager", "Creating local media stream.")
        try {
            val mediaStream = peerConnectionFactory.createLocalMediaStream("ARDAMS")
            Log.d("CallManager", "Local media stream created with ID: ${mediaStream.id}")

            val videoSource = peerConnectionFactory.createVideoSource(false)
            val videoTrack = peerConnectionFactory.createVideoTrack("ARDAMSv0", videoSource)
            mediaStream.addTrack(videoTrack)
            Log.d("CallManager", "Video track added to local media stream.")

            val audioSource = peerConnectionFactory.createAudioSource(MediaConstraints())
            val audioTrack = peerConnectionFactory.createAudioTrack("ARDAMSa0", audioSource)
            mediaStream.addTrack(audioTrack)
            Log.d("CallManager", "Audio track added to local media stream.")

            peerConnection?.addStream(mediaStream)
            Log.d("CallManager", "Local media stream added to PeerConnection.")
        } catch (e: Exception) {
            Log.e("CallManager", "Error creating media stream: ${e.message}", e)
        }
    }
    private fun createOffer(callerId: String, receiverId: String) {
        peerConnection?.createOffer(object : SdpObserver {
            override fun onCreateSuccess(sdp: SessionDescription) {
                peerConnection?.setLocalDescription(this, sdp)
                // Send the offer to the receiver
                sendOffer(sdp, callerId, receiverId)
            }

            override fun onSetSuccess() {}
            override fun onCreateFailure(error: String) {
                Log.e("CallManager", "Offer creation failed: $error")
            }

            override fun onSetFailure(error: String) {
                Log.e("CallManager", "Setting local description failed: $error")
            }
        }, MediaConstraints())
    }

    private fun createAnswer(callerId: String) {
        peerConnection?.createAnswer(object : SdpObserver {
            override fun onCreateSuccess(sdp: SessionDescription) {
                peerConnection?.setLocalDescription(this, sdp)
                Log.d("CallManager", "Created answer for call ID: $callerId with description: ${sdp.description}")
                sendAnswer(sdp, callerId)

                // Send ICE candidates after setting the local description (answer)
                if (peerConnection?.iceGatheringState() == PeerConnection.IceGatheringState.COMPLETE) {  // No parentheses
                    Log.d("CallManager", "ICE gathering state COMPLETE, sending queued candidates.")
                    sendQueuedIceCandidates(receiverId, callerId)  // Make sure receiverId is defined
                } else {
                    Log.d("CallManager", "ICE gathering state not complete, waiting for candidates to be generated.")
                }
            }

            override fun onSetSuccess() {}

            override fun onCreateFailure(error: String) {
                Log.e("CallManager", "Answer creation failed: $error")
            }

            override fun onSetFailure(error: String) {
                Log.e("CallManager", "Setting local description failed: $error")
            }
        }, MediaConstraints())
    }

    private fun sendOffer(sdp: SessionDescription, callerId: String, receiverId: String) {
        // Create an offer object with the required data
        val offerData = JSONObject().apply {
            put("callerId", callerId)
            put("receiverId", receiverId)
            put("offer", sdp.description)
        }

        // Check if the socket is connected before emitting
        // Check if the socket is connected before emitting
        if (socket.connected()) {
            sendOfferImmediately(offerData)
            Log.d("CallManager", "Sent START_CALL event with offer data: $offerData")
        } else {
            Log.e("CallManager", "Socket is not connected. Cannot send START_CALL event.")
            // Add to queue if not connected (you can choose to store the JSONObject)
            offerQueue.add(CallOffer(callerId, receiverId, sdp.description))
        }

        // Log the sending of the offer
        Log.d("CallManager", "Sending offer to $receiverId with ID: ${sdp.description}")
    }
    private fun sendOfferImmediately(offerData: JSONObject) {
        socket.emit("START_CALL", offerData)
        Log.d("CallManager", "Sent START_CALL event with offer data: $offerData")
    }

    private fun sendAnswer(sdp: SessionDescription, callerId: String) {
        val answerData = JSONObject().apply {
            put("callerId", callerId)
            put("answer", sdp.description)
        }

        // Emit the answer to the socket server
        socket.emit("ANSWER_CALL", answerData)
        Log.d("CallManager", "Emitted ANSWER_CALL for call ID: $callerId.")
        Log.d("CallManager", "Sending answer for call ID: $callerId with description: ${sdp.description}")
    }

    private fun sendIceCandidate(candidate: IceCandidate) {
        val candidateJson = JSONObject().apply {
//            put("receiverId", receiverId)
//            put("callerId", currentCallId)
            put("sdpMid", candidate.sdpMid)
            put("sdpMLineIndex", candidate.sdpMLineIndex)
            put("candidate", candidate.sdp)
        }
        socket.emit("SEND_ICE", candidateJson) // Adjust event name as per your signaling server
        Log.d("CallManager", "Sent ICE candidate: $candidate")
    }
    private fun sendQueuedIceCandidates(receiverId: String, callerId: String) {
        Log.d("CallManager", "Sending queued ICE candidates.")
        if (iceCandidatesQueue.isEmpty()) {
            Log.d("CallManager", "No ICE candidates in the queue to send.")
        } else {
            Log.d("CallManager", "Sending ${iceCandidatesQueue.size} queued ICE candidates.")
        }

        iceCandidatesQueue.forEach { candidate ->
            Log.d("CallManager", "Emitting ICE candidate: $candidate")
            emitIceCandidate(receiverId, candidate, callerId)
        }
        iceCandidatesQueue.clear() // Clear the queue after sending
    }
    private fun emitIceCandidate(receiverId: String, candidate: IceCandidate, callerId: String) {
        Log.d("CallManager", "Start to Emit ICE candidate: $candidate to $receiverId")
        val iceData = JSONObject().apply {
            put("receiverId", receiverId)
            put("ICE", candidate.sdp)
            put("callerId", callerId)
        }
        socket.emit("SEND_ICE", iceData)
        Log.d("CallManager", "Emitted ICE candidate: $candidate to $receiverId")
    }
    private fun generateCallId(): String {
        return UUID.randomUUID().toString() // Generate a random UUID as a string
    }
}


