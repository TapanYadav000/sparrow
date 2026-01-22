package com.opensociety.sparrow.Models

import android.os.Parcel
import android.os.Parcelable

data class UserPostTimeStamp(val _seconds: Long, val _nanoseconds: Int) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readLong(),
        parcel.readInt()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeLong(_seconds)
        parcel.writeInt(_nanoseconds)
    }

    override fun describeContents(): Int = 0

    companion object CREATOR : Parcelable.Creator<UserPostTimeStamp> {
        override fun createFromParcel(parcel: Parcel): UserPostTimeStamp {
            return UserPostTimeStamp(parcel)
        }

        override fun newArray(size: Int): Array<UserPostTimeStamp?> {
            return arrayOfNulls(size)
        }
    }
}
