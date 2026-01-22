package com.opensociety.sparrow.settings

data class AboutResponse(
    val status: String,
    val message: String,
    val data: List<AboutData>
)
