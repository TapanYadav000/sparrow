package com.opensociety.sparrow.collegename

import com.google.gson.annotations.SerializedName

data class College(
    @SerializedName("_id") val id: String,
    val name: String,
    val city: String
)
