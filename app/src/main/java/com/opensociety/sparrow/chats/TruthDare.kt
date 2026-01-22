package com.opensociety.sparrow.chats

import com.opensociety.sparrow.gamemessage.TruthAndDareRequest
import com.opensociety.sparrow.gamemessage.TruthAndDareResponse

data class TruthDare(
    val status: String,
    val message: String,
    val data: TruthAndDareResponse
)
