package com.opensociety.sparrow.profilemodels

import java.io.Serializable

data class ProfileDetails(
    val college: College,
    val superlike: List<Any>,
    val interest: List<String>,
    val titles: List<Title>,
    val name: String,
    val bio: String,
    val connections: Int,
    val level: Level,
    val mainPhotoUrl: String = null.toString(),
    val photosUrl: List<String>? = null,
    val collegeTitle:String,
    val verificationStatus:String,
    val isVerified: Boolean = false,
    val isAnonymous: Boolean = false
): Serializable