package com.opensociety.sparrow.Models

import java.io.Serializable
import java.util.Date

data class Timestamp(
    val _seconds: Long,
    val _nanoseconds: Int
): Serializable {
    fun toDate(): Date {
        return Date(_seconds * 1000 + _nanoseconds / 1000000)
    }
}
