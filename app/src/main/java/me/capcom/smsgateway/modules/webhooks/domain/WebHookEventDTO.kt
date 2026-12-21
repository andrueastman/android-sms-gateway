package me.capcom.smsgateway.modules.webhooks.domain

import com.google.gson.annotations.SerializedName

data class WebHookEventDTO(
    @SerializedName("id")
    val id: String,
    @SerializedName("webhookId")
    val webhookId: String,
    @SerializedName("event")
    val event: WebHookEvent,
    @SerializedName("deviceId")
    val deviceId: String,
    @SerializedName("payload")
    val payload: Any,
)
