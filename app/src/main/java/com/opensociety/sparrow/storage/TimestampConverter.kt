package com.opensociety.sparrow.storage

import androidx.room.TypeConverter

class TimestampConverter {
    @TypeConverter
    fun fromTimestampString(value: String?): Long {
        return value?.toLongOrNull() ?: System.currentTimeMillis()
    }

    @TypeConverter
    fun toTimestampString(timestamp: Long?): String {
        return timestamp?.toString() ?: System.currentTimeMillis().toString()
    }
}
