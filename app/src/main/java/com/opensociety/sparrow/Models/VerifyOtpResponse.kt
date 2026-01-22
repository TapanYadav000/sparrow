package com.opensociety.sparrow.Models

import com.google.gson.annotations.SerializedName

data class VerifyOtpResponse(
    @SerializedName("msg") val msg: String,
    @SerializedName("JWT") val jwt: String,
    @SerializedName("refereshtoken") val refereshtoken: String
)
