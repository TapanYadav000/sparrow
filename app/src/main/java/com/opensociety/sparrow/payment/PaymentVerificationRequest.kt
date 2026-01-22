package com.opensociety.sparrow.payment

data class PaymentVerificationRequest(
    val paymentId: String,
    val orderId: String,
    val signature: String
)
