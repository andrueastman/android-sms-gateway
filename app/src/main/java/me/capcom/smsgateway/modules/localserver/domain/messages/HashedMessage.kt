package me.capcom.smsgateway.modules.localserver.domain.messages

import com.google.gson.annotations.SerializedName

data class HashedMessage(
    @SerializedName("hash")
    val hash: String,
)
