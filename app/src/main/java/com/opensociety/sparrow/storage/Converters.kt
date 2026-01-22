package com.opensociety.sparrow.storage

import androidx.room.TypeConverter
import com.opensociety.sparrow.inboxdata.Timestamp

class Converters {
    @TypeConverter
    fun fromString(value: String): List<String> {
        return value.split(",").map { it.trim() }
    }

    @TypeConverter
    fun fromList(list: List<String>): String {
        return list.joinToString(",")
    }

    @TypeConverter
    fun fromTimestamp(timestamp: Timestamp): Long {
        return timestamp.toMillis()  // Convert to UNIX timestamp in milliseconds
    }

    @TypeConverter
    fun toTimestamp(millis: Long): Timestamp {
        val seconds = millis / 1000
        val nanos = (millis % 1000) * 1000000
        return Timestamp(seconds, nanos.toInt())
    }
}
