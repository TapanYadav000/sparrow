package com.opensociety.sparrow.Models

import android.os.Parcel
import android.os.Parcelable
import com.opensociety.sparrow.ReelPostDataWrapper

class UserProfileGammaParcelable(
    val id: String,
    val data: ReelPostDataWrapper
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString()!!,
        parcel.readParcelable(ReelPostDataWrapper::class.java.classLoader)!!
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeParcelable(data, flags)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<UserProfileGammaParcelable> {
        override fun createFromParcel(parcel: Parcel): UserProfileGammaParcelable {
            return UserProfileGammaParcelable(parcel)
        }

        override fun newArray(size: Int): Array<UserProfileGammaParcelable?> {
            return arrayOfNulls(size)
        }
    }
}
