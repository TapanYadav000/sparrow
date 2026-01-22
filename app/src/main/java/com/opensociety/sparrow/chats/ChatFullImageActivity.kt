package com.opensociety.sparrow.chats // Adjust to your actual package name

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.opensociety.sparrow.R

class ChatFullImageActivity : AppCompatActivity() {

    companion object {
        private const val REQUEST_CODE_PERMISSION = 1001
    }

    private lateinit var imageView: ImageView // Declare imageView as a class-level variable

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_chat_full_image)

        // Find the ImageView for full-screen image
        imageView = findViewById(R.id.fullScreenImageView) // Assign to the class variable
        Log.d("ChatFullImageActivity", "ImageView found: $imageView")

        // Retrieve image URL from intent
        val imageUrl = intent.getStringExtra("imageUri")
        Log.d("ChatFullImageActivity", "Received imageUri: $imageUrl")

        if (imageUrl != null) {
            // Check for permissions to read external storage
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED) {
                loadImage(imageUrl)
            } else {
                ActivityCompat.requestPermissions(this,
                    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                    REQUEST_CODE_PERMISSION)
            }
        } else {
            Log.e("ChatFullImageActivity", "No imageUri found in intent")
        }

        // Set click listener to close the full-screen view when image is clicked
        imageView.setOnClickListener {
            Log.d("ChatFullImageActivity", "ImageView clicked, closing activity")
            finish()
        }
    }

    private fun loadImage(imageUrl: String) {
        Glide.with(this)
            .load(imageUrl)
            .listener(object : RequestListener<Drawable> {
                override fun onLoadFailed(
                    e: GlideException?,
                    model: Any?,
                    target: Target<Drawable>,
                    isFirstResource: Boolean
                ): Boolean {
                    Log.e("ChatFullImageActivity", "Glide failed to load image: $imageUrl", e)
                    return false // Let Glide handle the error
                }

                override fun onResourceReady(
                    resource: Drawable,
                    model: Any,
                    target: Target<Drawable>?,
                    dataSource: DataSource,
                    isFirstResource: Boolean
                ): Boolean {
                    Log.d("ChatFullImageActivity", "Glide successfully loaded image: $imageUrl")
                    return false // Let Glide handle displaying the image
                }
            })
            .into(imageView)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_PERMISSION) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // Permission granted, try loading the image again
                val imageUrl = intent.getStringExtra("imageUri")
                if (imageUrl != null) {
                    loadImage(imageUrl)
                }
            } else {
                Log.e("ChatFullImageActivity", "Permission denied to read external storage")
            }
        }
    }
}

