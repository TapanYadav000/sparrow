package com.opensociety.sparrow.Models

import android.os.Parcel
import android.os.Parcelable

data class UserProfileGamma(
    val id: String,
    val data: UserPostReel,
    val postURL: String
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString()!!,
        parcel.readParcelable(UserPostReel::class.java.classLoader)!!,
        parcel.readString()!!
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeParcelable(data, flags)
        parcel.writeString(postURL)
    }

    override fun describeContents(): Int = 0
    fun getPostUrl(): String { // Changed return type to String
        return postURL
    }

    companion object CREATOR : Parcelable.Creator<UserProfileGamma> {
        override fun createFromParcel(parcel: Parcel): UserProfileGamma {
            return UserProfileGamma(parcel)
        }

        override fun newArray(size: Int): Array<UserProfileGamma?> {
            return arrayOfNulls(size)
        }
    }

}
