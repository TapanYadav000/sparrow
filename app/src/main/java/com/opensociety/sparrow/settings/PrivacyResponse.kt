package com.opensociety.sparrow.settings

data class PrivacyResponse(
    val status: String,
    val message: String,
    val data: List<PrivacyData>
)
