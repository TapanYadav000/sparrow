package com.opensociety.sparrow.communitypost.response

data class EventDetails(
    val date: String?, // or use a more specific date type if needed
    val time: String?,
    val location: String,
    val registrationLink: String
)

