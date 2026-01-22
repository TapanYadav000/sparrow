package com.opensociety.sparrow.verification

data class VerificationStatusResponse(
    val status: String,
    val message: String,
    val data: VerificationData
)
