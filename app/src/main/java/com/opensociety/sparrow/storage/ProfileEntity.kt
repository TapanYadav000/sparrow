package com.opensociety.sparrow.storage

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "profile")
@TypeConverters(Converters::class)
data class ProfileEntity(
    @PrimaryKey val id: String,
    val name: String,
    val bio: String,
    val mainPhotoUrl: String,
    val photosUrl: List<String>,
    val collegeName: String,
    val collegeId: String,
    val interests: List<String>,
    val connections: Int
)