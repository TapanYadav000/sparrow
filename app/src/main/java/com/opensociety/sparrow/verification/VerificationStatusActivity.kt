package com.opensociety.sparrow.verification

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class VerificationStatusActivity : AppCompatActivity() {

    @Inject
    lateinit var apiService: ApiService

    private lateinit var tvStatus: TextView
    private lateinit var tvStatusDesc: TextView
    private lateinit var ivStatus: ImageView
    private lateinit var tvUsername: TextView
    private lateinit var tvSubmittedAt: TextView
    private lateinit var tvSupportEmail: TextView
    private lateinit var btnSupport: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_verification_status)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Init views
        tvStatus = findViewById(R.id.tvStatus)
        tvStatusDesc = findViewById(R.id.tvStatusDesc)
        ivStatus = findViewById(R.id.ivStatus)
        tvUsername = findViewById(R.id.tvUsername)
        tvSubmittedAt = findViewById(R.id.tvSubmittedAt)
        tvSupportEmail = findViewById(R.id.tvSupportEmail)
        btnSupport = findViewById(R.id.btnSupport)

        fetchVerificationStatus()
    }

    private fun fetchVerificationStatus() {
        lifecycleScope.launch {
            try {
                val response = apiService.getVerificationStatus()
                if (response.isSuccessful) {
                    val statusData = response.body()?.data?.request?.firstOrNull()?.data
                    statusData?.let { updateUI(it) }
                } else {
                    Toast.makeText(this@VerificationStatusActivity, "Unable to fetch status", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@VerificationStatusActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateUI(data: VerificationRequestData) {
        // Username
        tvUsername.text = "Username: ${data.username}"

        // Submitted At
        val submittedDate = data.submittedAt?._seconds?.let { seconds ->
            val sdf = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            sdf.format(Date(seconds * 1000L))
        } ?: "N/A"
        tvSubmittedAt.text = "Submitted on: $submittedDate"

        // Status
        when (data.status.lowercase()) {
            "pending" -> {
                tvStatus.text = "Pending"
                tvStatusDesc.text = "Your verification request is under review."
                ivStatus.setImageResource(R.drawable.pending)
            }
            "approved" -> {
                tvStatus.text = "Approved"
                tvStatusDesc.text = "Congratulations! Your profile has been verified."
                ivStatus.setImageResource(R.drawable.verified)
            }
            "rejected" -> {
                tvStatus.text = "Rejected"
                tvStatusDesc.text = data.rejectionReason ?: "Your request was rejected. Please contact support."
                ivStatus.setImageResource(R.drawable.decline)
            }
            else -> {
                tvStatus.text = "Unknown"
                tvStatusDesc.text = "We couldn’t fetch your verification status."
                ivStatus.setImageResource(R.drawable.clue)
            }
        }

        // Support Email (dynamic if provided by API, else fallback)
        val supportEmail = "opensociety@gmail.com"
        tvSupportEmail.text = supportEmail

        btnSupport.setOnClickListener {
            val supportEmail = "openthesociety@gmail.com"
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                this.data = Uri.parse("mailto:") // explicitly set Intent.data
                putExtra(Intent.EXTRA_EMAIL, arrayOf(supportEmail))
                putExtra(Intent.EXTRA_SUBJECT, "Verification Support Request")
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Hello Support Team,\n\nI need help regarding my verification request.\n\nThank you."
                )
            }

            try {
                startActivity(Intent.createChooser(intent, "Send email via"))
            } catch (e: Exception) {
                Toast.makeText(this, "No email app installed", Toast.LENGTH_SHORT).show()
            }
        }


    }
}

