package com.opensociety.sparrow.settings

data class TermsResponse(
    val status: String,
    val message: String,
    val data: List<TermsData>
)
