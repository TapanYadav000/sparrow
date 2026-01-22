package com.opensociety.sparrow.communitypost

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class Author(
    val name: String,
    val mainPhotoUrl: String,
    val username: String,
    val isVerified: String
)
