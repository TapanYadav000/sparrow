package com.opensociety.sparrow.Models

import com.opensociety.sparrow.collegename.CollegeInfo
import com.opensociety.sparrow.collegename.CollegeRequest

data class User(
//    var image: String? = null,
    var first_name: String? = null,
    var last_name: String? = null,
    var username: String? = null,
    var password: String? = null,
    var fcmToken: String? = null,
    var phoneNumber: String? = null,
    var firstname: String? = null,
    var lastname: String? = null,
    var college: CollegeInfo
)


