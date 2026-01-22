package com.opensociety.sparrow.payment

data class UserData(
    val username: String,
    val email: String,
    val isPaid: Boolean,
    val subscriptionStatus: String,
    val subscriptionExpiry: SubscriptionExpiry
)
