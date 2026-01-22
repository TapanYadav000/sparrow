package com.opensociety.sparrow.chats

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ActivityReportMessageBinding
import kotlinx.coroutines.launch
import javax.inject.Inject

class ReportMessageActivity : AppCompatActivity() {

    @Inject
    lateinit var apiService: ApiService

    private lateinit var binding: ActivityReportMessageBinding
    private var messageId: String? = null
    private var messageContent: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize ViewBinding
        binding = ActivityReportMessageBinding.inflate(layoutInflater)
        setContentView(binding.root)

        messageId = intent.getStringExtra("MESSAGE_ID")
        messageContent = intent.getStringExtra("MESSAGE_CONTENT")

        binding.reportMessageContent.text = messageContent

        binding.reportButtonInappropriate.setOnClickListener { reportMessage("Inappropriate") }
        binding.reportButtonSpam.setOnClickListener { reportMessage("Spam") }
        binding.reportButtonViolence.setOnClickListener { reportMessage("Violence") }
        binding.reportButtonOther.setOnClickListener { reportMessage("Other") }
    }

    private fun reportMessage(reason: String) {
        val reportRequest = ReportMessageRequest(messageId ?: "", reason)

        lifecycleScope.launch {
            try {
                val response = apiService.reportMessage(reportRequest)
                if (response.isSuccessful) {
                    Toast.makeText(this@ReportMessageActivity, "Report submitted", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@ReportMessageActivity, "Failed to submit report", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@ReportMessageActivity, "Error reporting message", Toast.LENGTH_SHORT).show()
            }
            finish()
        }
    }
}
