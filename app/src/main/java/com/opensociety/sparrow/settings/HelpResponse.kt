package com.opensociety.sparrow.settings

data class HelpResponse(
    val status: String,
    val message: String,
    val data: List<HelpData>
)
