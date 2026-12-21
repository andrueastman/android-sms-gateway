package me.capcom.smsgateway.modules.localserver.domain.messages

import com.google.gson.annotations.SerializedName

data class TextMessage(
    @SerializedName("text")
    val text: String,
)
