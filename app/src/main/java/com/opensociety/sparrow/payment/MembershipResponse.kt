package com.opensociety.sparrow.payment

data class MembershipResponse(
    val status: String,
    val message: String,
    val data: UserData
)
