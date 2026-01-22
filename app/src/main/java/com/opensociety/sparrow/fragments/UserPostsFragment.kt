package com.opensociety.sparrow.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.opensociety.sparrow.FullScreenPostsActivity
import com.opensociety.sparrow.R
import com.opensociety.sparrow.profile.PostActivity
import com.opensociety.sparrow.profile.PostFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class UserPostsFragment : Fragment() {

    companion object {
        private const val ARG_PHOTO_URL = "photo_url"
        private const val ARG_PHOTO_URLS = "photo_urls"
        private const val ARG_IS_LAST_PHOTO = "is_last_photo"

        fun newInstance(photoUrl: String,photoUrls: List<String>, isLastPhoto: Boolean): UserPostsFragment {
            val fragment = UserPostsFragment()
            val args = Bundle().apply {
                putString(ARG_PHOTO_URL, photoUrl)
                putStringArrayList(ARG_PHOTO_URLS, ArrayList(photoUrls))
                putBoolean(ARG_IS_LAST_PHOTO, isLastPhoto)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_user_posts, container, false)
        val imageView = view.findViewById<ImageView>(R.id.post_image)
        val photoUrl = arguments?.getString(ARG_PHOTO_URL)
        val photoUrls = arguments?.getStringArrayList(ARG_PHOTO_URLS)
        val isLastPhoto = arguments?.getBoolean(ARG_IS_LAST_PHOTO) ?: false
        val addPhotoButton = view.findViewById<ImageButton>(R.id.add_photo_button)

        Log.d("UserPostsFragment", "Is this the last photo? $isLastPhoto")
        // Log the total number of photos
        photoUrls?.let {
            Log.d("UserPostsFragment", "Total number of photos available: ${it.size}")
        } ?: Log.w("UserPostsFragment", "Photo URLs list is null")


//        photoUrl?.let {
//            Log.d("UserPostsFragment", "Total number of photos available: ${it}")
//        } ?: Log.w("UserPostsFragment", "Photo URLs list is null")

        Log.d("UserPostsFragment", "Photo URL: $photoUrl")
        Log.d("UserPostsFragment", "All Photo URLs: $photoUrls")
        // If there's no photo URL, hide the imageView
        if (photoUrl.isNullOrEmpty()) {
            imageView.visibility = View.GONE
        } else {
            Glide.with(this).load(photoUrl).into(imageView)
        }

        // Show or hide the "Add Photo" button based on the `isLastPhoto` flag
        if (isLastPhoto) {
            addPhotoButton.visibility = View.VISIBLE
            addPhotoButton.setOnClickListener {
                // Open PostActivity when the "Add Photo" button is clicked
                val intent = Intent(requireContext(), PostActivity::class.java)
                startActivity(intent)
                Log.d("UserPostsFragment", "Navigating to PostActivity")
            }
        } else {
            addPhotoButton.visibility = View.GONE
        }


        imageView.setOnClickListener {
            Log.d("UserPostsFragment", "Post image clicked")

            photoUrl?.let {
                val intent = Intent(requireContext(), FullScreenPostsActivity::class.java).apply {
                    putExtra("CURRENT_IMAGE_URL", it)
                    putStringArrayListExtra("ALL_IMAGE_URLS", photoUrls)
                }

                Log.d("UserPostsFragment", "Starting FullScreenPostsActivity with URL: $it")
                Log.d("UserPostsFragment", "Intent Extras: CURRENT_IMAGE_URL = $it, ALL_IMAGE_URLS = $photoUrls")
                startActivity(intent)
            } ?: Log.e("UserPostsFragment", "Photo URL is null")
        }

        return view
    }
}














