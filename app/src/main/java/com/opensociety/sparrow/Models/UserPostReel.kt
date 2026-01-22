package com.opensociety.sparrow.Models

import android.os.Parcel
import android.os.Parcelable
import android.util.Log

data class UserPostReel(
    val postURL: String?,
    val caption: String?,
    val location: String?,
    val userName: String?,
    val timestamp: UserPostTimeStamp?,
    val total_ratings: Int?,
    val avg_rating: Double?
) : Parcelable {
    constructor(parcel: Parcel) : this(
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readString(),
        parcel.readTypedObject(UserPostTimeStamp.CREATOR),
        parcel.readValue(Int::class.java.classLoader) as? Int,
        parcel.readValue(Double::class.java.classLoader) as? Double
    ) {
        Log.d("UserPostReel", "postURL: $postURL")
        Log.d("UserPostReel", "caption: $caption")
        Log.d("UserPostReel", "location: $location")
        Log.d("UserPostReel", "userName: $userName")
        Log.d("UserPostReel", "timestamp: $timestamp")
        Log.d("UserPostReel", "total_ratings: $total_ratings")
        Log.d("UserPostReel", "avg_rating: $avg_rating")
    }

    override fun writeToParcel(parcel: Parcel, flags: Int) {
        parcel.writeString(postURL)
        parcel.writeString(caption)
        parcel.writeString(location)
        parcel.writeString(userName)
        parcel.writeTypedObject(timestamp, flags)
        parcel.writeValue(total_ratings)
        parcel.writeValue(avg_rating)
    }

    override fun describeContents(): Int = 0

    override fun hashCode(): Int {
        Log.d("UserPostReel", "Calculating hashCode")
        var result = postURL?.hashCode() ?: 0
        result = 31 * result + (caption?.hashCode() ?: 0)
        result = 31 * result + (location?.hashCode() ?: 0)
        result = 31 * result + (userName?.hashCode() ?: 0)
        result = 31 * result + (timestamp?.hashCode() ?: 0)
        result = 31 * result + (total_ratings ?: 0)
        result = 31 * result + (avg_rating?.hashCode() ?: 0)
        return result
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as UserPostReel

        if (postURL != other.postURL) return false
        if (caption != other.caption) return false
        if (location != other.location) return false
        if (userName != other.userName) return false
        if (timestamp != other.timestamp) return false
        if (total_ratings != other.total_ratings) return false
        if (avg_rating != other.avg_rating) return false

        return true
    }

    companion object CREATOR : Parcelable.Creator<UserPostReel> {
        override fun createFromParcel(parcel: Parcel): UserPostReel {
            return UserPostReel(parcel)
        }

        override fun newArray(size: Int): Array<UserPostReel?> {
            return arrayOfNulls(size)
        }
    }

    fun getPostUrl(): String? = postURL
}



