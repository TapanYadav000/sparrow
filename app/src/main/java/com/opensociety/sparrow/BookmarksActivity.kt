package com.opensociety.sparrow

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import com.opensociety.sparrow.Models.Feedback
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.RetrofitInstance
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BookmarksActivity : AppCompatActivity() {

    private lateinit var apiService: ApiService
    private lateinit var feedbackContainer: ConstraintLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_bookmarks)

        // Initialize UI elements
        feedbackContainer = findViewById(R.id.main)

        // Initialize Retrofit service
        apiService = RetrofitInstance.provideApiService(RetrofitInstance.provideRetrofit())

        // Simulate the creation of bookmarks and trigger feedback loading
        createBookmarksAndLoadFeedback()
    }

    private fun createBookmarksAndLoadFeedback() {
        // Simulate bookmarks creation
        // Once bookmarks are created, trigger feedback loading from server
        loadFeedbackFromServer()
    }

    private fun loadFeedbackFromServer() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                Log.d("FeedbackLoader", "Initiating feedback API call...")

                // Trigger API call to fetch feedback
                val response = apiService.getFeedback()

                if (response.isSuccessful) {
                    Log.d("FeedbackLoader", "API call successful. Status code: ${response.code()}")

                    val feedbackList = response.body()
                    if (feedbackList != null) {
                        Log.d(
                            "FeedbackLoader",
                            "Feedback data received: ${feedbackList.size} items"
                        )
                    } else {
                        Log.d("FeedbackLoader", "Feedback response body is null.")
                    }

                    runOnUiThread {
                        // Dynamically add feedback sections to the UI
                        addFeedbackSections(feedbackList ?: emptyList())
                    }
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e(
                        "FeedbackLoader",
                        "API call failed. Status code: ${response.code()}, Message: ${response.message()}, Error body: $errorBody"
                    )

                    runOnUiThread {
                        Toast.makeText(
                            this@BookmarksActivity,
                            "Failed to load feedback",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                Log.e(
                    "FeedbackLoader",
                    "Exception occurred while fetching feedback: ${e.message}",
                    e
                )

                runOnUiThread {
                    Toast.makeText(
                        this@BookmarksActivity,
                        "Error: ${e.localizedMessage}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }


    // Add feedback sections dynamically based on the feedback data
    private fun addFeedbackSections(feedbackList: List<Feedback>) {
        feedbackList.forEach { feedback ->
            val sectionView = createFeedbackSection(feedback)
            feedbackContainer.addView(sectionView)
        }
    }

    // Create a feedback section view with appropriate background
    private fun createFeedbackSection(feedback: Feedback): View {
        val textView = TextView(this)
        textView.text = feedback.quotation

        // Set background based on feedback type
        when (feedback.type) {
            "UI" -> textView.setBackgroundColor(
                ContextCompat.getColor(
                    this,
                    R.color.uiFeedbackBackground
                )
            )

            "Messaging" -> textView.setBackgroundColor(
                ContextCompat.getColor(
                    this,
                    R.color.messagingFeedbackBackground
                )
            )

            "Profile" -> textView.setBackgroundColor(
                ContextCompat.getColor(
                    this,
                    R.color.profileFeedbackBackground
                )
            )

            "RecommendationEngine" -> textView.setBackgroundColor(
                ContextCompat.getColor(
                    this,
                    R.color.recommendationFeedbackBackground
                )
            )

            else -> textView.setBackgroundColor(
                ContextCompat.getColor(
                    this,
                    R.color.defaultFeedbackBackground
                )
            )
        }

        // Set layout parameters for proper display
        val layoutParams = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.MATCH_PARENT,
            ConstraintLayout.LayoutParams.WRAP_CONTENT
        )
        layoutParams.setMargins(16, 16, 16, 16)
        textView.layoutParams = layoutParams

        return textView
    }
}
