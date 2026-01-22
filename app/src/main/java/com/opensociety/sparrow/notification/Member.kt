package com.opensociety.sparrow.notification

import android.os.Parcel
import android.os.Parcelable

data class Member(
    val username: String,
    val name: String? = null, // Allowing name to be nullable
    val mainPhotoUrl: String? = null // Allowing mainPhotoUrl to be nullable
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString() ?: "",
        parcel.readString(),
        parcel.readString()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(username)
        parcel.writeString(name)
        parcel.writeString(mainPhotoUrl)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<Member> {
        override fun createFromParcel(parcel: Parcel): Member {
            return Member(parcel)
        }

        override fun newArray(size: Int): Array<Member?> {
            return arrayOfNulls(size)
        }
    }
}

