package com.opensociety.sparrow

import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide

class FullScreenImageActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_full_screen_image)

        val imageView = findViewById<ImageView>(R.id.full_screen_image_view)

        // Retrieve the image URL from the intent
        val imageUrl = intent.getStringExtra("IMAGE_URL")
        Log.d("FullScreenImageActivity", "Received image URL: $imageUrl")

        if (imageUrl != null) {
            // Load the image into the ImageView
            Log.d("FullScreenImageActivity", "Loading image into ImageView")
            Glide.with(this).load(imageUrl).into(imageView)
        } else {
            Log.e("FullScreenImageActivity", "Image URL is null")
        }
    }
}