package com.opensociety.sparrow.searchmodels

data class SearchResponse(
    val status: String,
    val message: String,
    val data: List<SearchUserData>
)
