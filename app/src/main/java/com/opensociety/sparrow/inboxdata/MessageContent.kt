package com.opensociety.sparrow.inboxdata

import com.google.gson.Gson
import com.google.gson.JsonElement

// Define a sealed class for Content
sealed class MessageContent {
    data class Text(val content: String) : MessageContent()
    data class ComplexContent(val content: String, val sender: Sender, val localMessageId: String) : MessageContent()

    companion object {
        fun fromJson(json: JsonElement): MessageContent {
            return if (json.isJsonPrimitive && json.asJsonPrimitive.isString) {
                Text(json.asString)
            } else if (json.isJsonObject) {
                val contentObj = json.asJsonObject
                ComplexContent(
                    content = contentObj.get("content").asString,
                    sender = Gson().fromJson(contentObj.get("sender"), Sender::class.java),
                    localMessageId = contentObj.get("localMessageId").asString
                )
            } else {
                throw IllegalStateException("Unexpected content type")
            }
        }
    }
}



