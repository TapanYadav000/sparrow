package com.opensociety.sparrow

import android.os.Parcel
import android.os.Parcelable
import com.opensociety.sparrow.Models.UserPostReel
import com.opensociety.sparrow.Models.UserPostTimeStamp

class ReelPostDataWrapper(val data: UserPostReel) : Parcelable {
    constructor(parcel: Parcel) : this(
        UserPostReel(
            postURL = parcel.readString(),
            caption = parcel.readString(),
            location = parcel.readString(),
            userName = parcel.readString(),
            timestamp = parcel.readLong().let { seconds ->
                if (seconds == -1L) null else UserPostTimeStamp(seconds, parcel.readInt())
            },
            total_ratings = parcel.readValue(Int::class.java.classLoader) as? Int,
            avg_rating = parcel.readValue(Double::class.java.classLoader) as? Double
        )
    )

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(data.postURL)
        parcel.writeString(data.caption)
        parcel.writeString(data.location)
        parcel.writeString(data.userName)
        data.timestamp?.let {
            parcel.writeLong(it._seconds)
            parcel.writeInt(it._nanoseconds)
        } ?: run {
            parcel.writeLong(-1L) // Use -1 as an indicator of a null timestamp
        }
        parcel.writeValue(data.total_ratings)
        parcel.writeValue(data.avg_rating)
    }

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<ReelPostDataWrapper> {
        override fun createFromParcel(parcel: Parcel): ReelPostDataWrapper {
            return ReelPostDataWrapper(parcel)
        }

        override fun newArray(size: Int): Array<ReelPostDataWrapper?> {
            return arrayOfNulls(size)
        }
    }
}
