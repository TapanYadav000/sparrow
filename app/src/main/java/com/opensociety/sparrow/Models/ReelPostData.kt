package com.opensociety.sparrow.Models

import java.io.Serializable

data class ReelPostData(
    val mainPhotoUrl: String?, // "userphotos/Tony/e791f60c-a712-4bbc-befb-ef1ac5ab986c"
    val orientation: String,
    val gender: String, // "Male", "Female"
    val city: String, // "", "Delhi", "Los Angeles", etc.
    val bio: String, // "Say,Hello.", "Self Destruction", etc.
    val photosUrl: List<String>, // List of photo URLs
    val lovelang: String, // "Physical Touch", "Words Of Affirmations", etc.
    val collegeName: String, // "", "Coders' valley", etc.
    val personality: String, // "ENTJ", "INTJ", etc.
    val interest: List<String>, // ["Football", "Pop", "Drama"], etc.
    val dob: String, // "11/12/2024", "11/12/1996", etc.
    val name: String, // "Tony Paul", "Tylor Durden", etc.
    val timestamp: Timestamp, // Timestamp values like "_seconds": 1733870749
    val collegeId: String, // college IDs, e.g., "672cf88721400e300e538457"
) : Serializable