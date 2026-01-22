package com.opensociety.sparrow.communitypost

import android.os.Parcelable
import com.opensociety.sparrow.Models.Timestamp
import kotlinx.parcelize.Parcelize


data class ReplyTo(
    val id: String,
    val title: String,
    val content: String,
    val mediaUrl: String,
    val author: Author,
    val createdAt: Timestamp,
    val city: String,
    val collegeId: String,
    val dislike: List<String>,
    val slayScore: Int,
    val contentType: String,
    val like: List<String>,
    val comments: Int
)
