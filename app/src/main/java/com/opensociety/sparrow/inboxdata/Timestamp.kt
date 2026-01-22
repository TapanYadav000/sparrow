package com.opensociety.sparrow.inboxdata

import java.io.Serializable

data class Timestamp(
    val _seconds: Long,
    val _nanoseconds: Int
): Serializable {
    // Optionally, you can add methods to convert to/from other formats if needed
    fun toMillis(): Long {
        return _seconds * 1000 + _nanoseconds / 1000000
    }
}
