package com.opensociety.sparrow.collegename

data class CollegeResponse(
    val status: String,
    val message: String,
    val data: List<College>
)
