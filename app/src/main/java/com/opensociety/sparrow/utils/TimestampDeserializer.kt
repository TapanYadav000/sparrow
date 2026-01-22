package com.opensociety.sparrow.utils

import android.util.Log
import com.google.gson.*
import com.opensociety.sparrow.Models.Timestamp
import java.lang.reflect.Type

class TimestampDeserializer : JsonDeserializer<Timestamp> {
    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): Timestamp {
        try {
            Log.d("TimestampDeserializer", "Received JSON: $json")

            return when {
                json.isJsonObject -> {
                    // Case 1: JSON object format {"_seconds": 1734345921, "_nanoseconds": 773000000}
                    val obj = json.asJsonObject
                    val seconds = obj.get("_seconds")?.asLong ?: 0L
                    val nanoseconds = obj.get("_nanoseconds")?.asInt ?: 0

                    Log.d("TimestampDeserializer", "Parsed object timestamp: _seconds=$seconds, _nanoseconds=$nanoseconds")

                    Timestamp(seconds, nanoseconds)
                }
                json.isJsonPrimitive && json.asJsonPrimitive.isNumber -> {
                    // Case 2: Single number format "timestamp": 1734345921
                    val seconds = json.asLong

                    Log.d("TimestampDeserializer", "Parsed number timestamp: _seconds=$seconds")

                    Timestamp(seconds, 0)
                }
                else -> {
                    Log.e("TimestampDeserializer", "Invalid timestamp format: $json")
                    throw JsonParseException("Invalid timestamp format: $json")
                }
            }
        } catch (e: Exception) {
            Log.e("TimestampDeserializer", "Error parsing timestamp: $json", e)
            throw JsonParseException("Error parsing timestamp: $json", e)
        }
    }
}

