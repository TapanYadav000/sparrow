package com.opensociety.sparrow.communitypost

import android.os.Parcel
import android.os.Parcelable
import com.google.firebase.Timestamp

data class ParcelableTimestamp(val seconds: Long, val nanoseconds: Int) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readLong(),
        parcel.readInt()
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeLong(seconds)
        parcel.writeInt(nanoseconds)
    }

    override fun describeContents(): Int = 0

    fun toTimestamp(): Timestamp = Timestamp(seconds, nanoseconds)

    companion object CREATOR : Parcelable.Creator<ParcelableTimestamp> {
        override fun createFromParcel(parcel: Parcel): ParcelableTimestamp {
            return ParcelableTimestamp(parcel)
        }

        override fun newArray(size: Int): Array<ParcelableTimestamp?> {
            return arrayOfNulls(size)
        }
    }
}
