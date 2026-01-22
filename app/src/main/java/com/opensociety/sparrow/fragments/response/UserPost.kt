package com.opensociety.sparrow.fragments.response

import com.opensociety.sparrow.Models.Timestamp
import com.opensociety.sparrow.communitypost.Author
import com.opensociety.sparrow.communitypost.ReplyTo
import com.opensociety.sparrow.communitypost.response.AcademicHelpDetails
import com.opensociety.sparrow.communitypost.response.Category
import com.opensociety.sparrow.communitypost.response.Engagement
import com.opensociety.sparrow.communitypost.response.EventDetails
import com.opensociety.sparrow.communitypost.response.Location
import com.opensociety.sparrow.communitypost.response.OpportunityDetails

data class UserPost(
    val id: String,
    val title: String,
    val content: String,
    val mediaUrl: String,
    val replyTo: ReplyTo?, // or use `Any?` if `replyTo` can be more complex
    val author: Author,
    val createdAt: Timestamp,
    val updatedAt: String?, // or use `Timestamp?` if Firestore format
    val location: Location,
    val category: Category,
    val like: List<String>,
    val dislike: List<String>,
    val engagement: Engagement,
    val contentType: String,
    val isAnonymous: Boolean,
    val eventDetails: EventDetails,
    val opportunityDetails: OpportunityDetails,
    val academicHelpDetails: AcademicHelpDetails
)
