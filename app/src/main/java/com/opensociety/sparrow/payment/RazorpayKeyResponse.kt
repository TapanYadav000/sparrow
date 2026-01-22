package com.opensociety.sparrow.payment

data class RazorpayKeyResponse(
    val status: String,
    val message: String,
    val data: KeyData
)
