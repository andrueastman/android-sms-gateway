package me.capcom.smsgateway.modules.webhooks.payload

import com.google.gson.annotations.SerializedName

abstract class BatchEventPayload<T : MessageEventPayload>(
    @SerializedName("messages")
    val messages: List<T>,
)