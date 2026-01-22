package com.opensociety.sparrow.verification

data class VerificationRequestData(
    val username: String,
    val documentURL: String,
    val submittedAt: SubmittedAt,
    val status: String,
    val reviewedBy: String?,
    val reviewedAt: String?,
    val remarks: String?,
    val rejectionReason: String?
)
