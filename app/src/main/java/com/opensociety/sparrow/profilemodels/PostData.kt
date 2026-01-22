package com.opensociety.sparrow.profilemodels

import com.opensociety.sparrow.Models.Timestamp
import java.io.Serializable

data class PostData(
    val postURL: String,
    val avg_rating: Int,
    val caption: String,
    val location: String,
    val total_rating: Int,
    val userName: String,
    val timestamp: Timestamp
): Serializable
