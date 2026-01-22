package com.opensociety.sparrow

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.opensociety.sparrow.R
import com.opensociety.sparrow.adapters.FullScreenPostsAdapter
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.api.RetrofitInstance
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FullScreenPostsActivity : AppCompatActivity() {
    private lateinit var apiService: ApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_full_screen_posts)
        val viewPager = findViewById<ViewPager2>(R.id.viewPager)

        val photoUrls =
            intent.getStringArrayListExtra("ALL_IMAGE_URLS")?.toMutableList() ?: mutableListOf()
        val currentImageUrl = intent.getStringExtra("CURRENT_IMAGE_URL") ?: ""
//
//        val deleteButton = findViewById<ImageButton>(R.id.delete_button)
//        val displayButton = findViewById<ImageButton>(R.id.display_button)

        Log.d("FullScreenImageActivity", "Current Image URL: $currentImageUrl")
        Log.d("FullScreenImageActivity", "All Image URLs: $photoUrls")

        val adapter = FullScreenPostsAdapter(this, photoUrls)
        viewPager.adapter = adapter

        // Set the initial item
        val initialPosition = photoUrls.indexOf(currentImageUrl)
        Log.d("FullScreenPostsActivity", "Setting initial position: $initialPosition")
        viewPager.setCurrentItem(initialPosition, false)
        apiService = RetrofitInstance.provideApiService(RetrofitInstance.provideRetrofit())
        Log.d("FullScreenPostsActivity", "onCreate: ApiService initialized.")

//        deleteButton.setOnClickListener {
//            val currentPosition = viewPager.currentItem
//            Log.d(
//                "FullScreenPostsActivity",
//                "Delete button: Current ViewPager position is $currentPosition."
//            )
//
//            val photoToDelete = photoUrls[currentPosition]
//            Log.d("FullScreenPostsActivity", "Delete button: Photo to delete URL: $photoToDelete")
//            deletePhoto(photoToDelete) {
//                Log.d(
//                    "FullScreenPostsActivity",
//                    "Delete button: Photo deletion successful. Updating adapter."
//                )
//                // Remove the photo from the list and notify the adapter
//                photoUrls.removeAt(currentPosition)
//                Log.d(
//                    "FullScreenPostsActivity",
//                    "Delete button: Photo removed from the list. Remaining photos: $photoUrls"
//                )
//                adapter.notifyItemRemoved(currentPosition)
//            }
//        }
//
//        displayButton.setOnClickListener {
//            val currentPosition = viewPager.currentItem
//            val photoToUpdate = photoUrls[currentPosition]
//            Log.d(
//                "FullScreenPostsActivity",
//                "Display button: Updating main photo to $photoToUpdate"
//            )
//            updateMainPhoto(photoToUpdate)
//        }
    }

    private fun deletePhoto(photoUrl: String, onSuccess: () -> Unit) {
        lifecycleScope.launch {
            try {
                val response = apiService.deletePhoto(mapOf("photoToDelete" to photoUrl))
                Log.d("FullScreenPostsActivity", "deletePhoto: API call response received.")
                if (response.isSuccessful) {
                    Log.d(
                        "FullScreenPostsActivity",
                        "deletePhoto: Photo deletion successful. Server response: ${response.body()}"
                    )
                    Toast.makeText(
                        this@FullScreenPostsActivity,
                        "Photo deleted successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                    onSuccess()
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e("DeletePhoto", "Failed: ${response.errorBody()?.string()}")
                    Log.e(
                        "FullScreenPostsActivity",
                        "deletePhoto: Photo deletion failed. Error: $errorBody"
                    )
                    Toast.makeText(
                        this@FullScreenPostsActivity,
                        "Failed to delete photo.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e(
                    "FullScreenPostsActivity",
                    "deletePhoto: Exception occurred during deletion. Exception: ${e.localizedMessage}"
                )
                Toast.makeText(
                    this@FullScreenPostsActivity,
                    "An error occurred.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun updateMainPhoto(photoUrl: String) {
        lifecycleScope.launch {
            try {
                val response = apiService.updateMainPhoto(mapOf("photoToUpdate" to photoUrl))
                if (response.isSuccessful) {
                    Log.d(
                        "FullScreenPostsActivity",
                        "Main photo updated successfully: ${response.body()}"
                    )
                    Toast.makeText(
                        this@FullScreenPostsActivity,
                        "Main photo updated successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Log.e("FullScreenPostsActivity", "Failed: ${response.errorBody()?.string()}")
                    Toast.makeText(
                        this@FullScreenPostsActivity,
                        "Already Updated.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e("FullScreenPostsActivity", "Exception: ${e.localizedMessage}")
                Toast.makeText(
                    this@FullScreenPostsActivity,
                    "An error occurred.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}