package com.opensociety.sparrow.Models

import android.util.Log

data class ApiResponse(
    val profile: ProfileData,
    val post: List<UserPostReel>,
    val likes: List<UserPostReel> = emptyList()// Ensure this matches the expected type
) {
    init {
        Log.d("ApiResponse", "Profile: $profile")
        Log.d("ApiResponse", "Post: ${post.size} items")
        post.forEachIndexed { index, userPostReel ->
            Log.d("ApiResponse", "Post[$index]: $userPostReel")
        }
        Log.d("ApiResponse", "Likes: ${likes.size} items")
        likes.forEachIndexed { index, userPostReel ->
            Log.d("ApiResponse", "Like[$index]: $userPostReel")
        }
    }
}

