package com.opensociety.sparrow.inboxdata

data class DataModel(
    val status: String,
    val message: String,
    val data: ChatData
)
