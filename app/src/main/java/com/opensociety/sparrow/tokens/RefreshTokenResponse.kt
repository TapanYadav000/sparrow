package com.opensociety.sparrow.tokens

data class RefreshTokenResponse(
    val jwt: String?,
    val refreshToken: String?
)
