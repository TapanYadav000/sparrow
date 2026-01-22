package com.opensociety.sparrow.inboxdata

import android.util.Log
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import java.lang.reflect.Type


class LastMessageAdapter : JsonDeserializer<LastMessage> {
    override fun deserialize(json: JsonElement, typeOfT: Type, context: JsonDeserializationContext): LastMessage {
        if (json.isJsonObject && json.asJsonObject.size() == 0) {
            Log.e("LastMessageAdapter", "Received an empty JSON object")
            return LastMessage(
                id = "",
                attachment = emptyList(),
                chatId = "",
                sender = "",
                receiver = "",
                content = MessageContent.Text("Message your sparrow!"),
                timestamp = Timestamp(0, 0)
            )
        }

        val jsonObject = json.asJsonObject
        Log.d("LastMessageAdapter", "Deserializing: $json")

        val id = jsonObject.get("id")?.asString ?: ""
        val attachment = jsonObject.get("attachment")?.asJsonArray?.map { it } ?: emptyList()
        val chatId = jsonObject.get("chatId")?.asString ?: ""
        val sender = jsonObject.get("sender")?.asString ?: ""
        val receiver = jsonObject.get("receiver")?.asString ?: ""
        val timestamp = context.deserialize<Timestamp>(jsonObject.get("timestamp"), Timestamp::class.java)

        // Handle dynamic "content" field
        val contentElement = jsonObject.get("content")
        val content = if (contentElement != null) {
            MessageContent.fromJson(contentElement)
        } else {
            Log.e("LastMessageAdapter", "Content is null, setting default content")
            MessageContent.Text("Message your sparrow!")
        }

        return LastMessage(id, attachment, chatId, sender, receiver, content, timestamp)
    }
}



