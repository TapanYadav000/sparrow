package com.opensociety.sparrow.Models

data class VerifyOtpRequest(
    val otp: String,
    val phoneNumber: String
)
