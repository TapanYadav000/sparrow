package com.opensociety.sparrow.fragments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.opensociety.sparrow.FullScreenImageActivity
import com.opensociety.sparrow.FullScreenPostsActivity
import com.opensociety.sparrow.OtherUserProfileActivity
import com.opensociety.sparrow.ProfileFullScreenActivity
import com.opensociety.sparrow.R


class OtherUserFragment : Fragment() {

    companion object {
        private const val ARG_PHOTO_URL = "photo_url"
        private const val ARG_PHOTO_URLS = "photo_urls"

        fun newInstance(photoUrl: String, photoUrls: List<String>): OtherUserFragment {
            val fragment = OtherUserFragment()
            val args = Bundle().apply {
                putString(ARG_PHOTO_URL, photoUrl)
                putStringArrayList(ARG_PHOTO_URLS, ArrayList(photoUrls))
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_other_user, container, false)
        val imageView = view.findViewById<ImageView>(R.id.post_image)

        val photoUrl = arguments?.getString(ARG_PHOTO_URL)
        val photoUrls = arguments?.getStringArrayList(ARG_PHOTO_URLS)

        Log.d("UserPostsFragment", "Photo URL: $photoUrl")
        Log.d("UserPostsFragment", "All Photo URLs: $photoUrls")
        Glide.with(this).load(photoUrl).into(imageView)

        imageView.setOnClickListener {
            Log.d("UserPostsFragment", "Post image clicked")

            photoUrl?.let {
                val intent = Intent(requireContext(), ProfileFullScreenActivity::class.java).apply {
                    putExtra("CURRENT_IMAGE_URL", it)
                    putStringArrayListExtra("ALL_IMAGE_URLS", photoUrls)
                }

                Log.d("UserPostsFragment", "Starting FullScreenPostsActivity with URL: $it")
                Log.d(
                    "UserPostsFragment",
                    "Intent Extras: CURRENT_IMAGE_URL = $it, ALL_IMAGE_URLS = $photoUrls"
                )
                startActivity(intent)
            } ?: Log.e("UserPostsFragment", "Photo URL is null")
        }

        return view
    }
}