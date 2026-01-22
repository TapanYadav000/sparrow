package com.opensociety.sparrow.payment

data class OrderDataResponse(
    val id: String,
    val amount: Int,
    val currency: String
)
