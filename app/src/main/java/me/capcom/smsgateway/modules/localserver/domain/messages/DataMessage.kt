package me.capcom.smsgateway.modules.localserver.domain.messages

import com.google.gson.annotations.SerializedName

data class DataMessage(
    @SerializedName("data")
    val data: String,  // Base64-encoded payload
    @SerializedName("port")
    val port: Int,      // Destination port (0-65535)
)
