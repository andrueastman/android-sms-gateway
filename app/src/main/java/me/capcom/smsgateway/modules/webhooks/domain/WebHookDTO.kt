package me.capcom.smsgateway.modules.webhooks.domain

import com.google.gson.annotations.SerializedName
import me.capcom.smsgateway.domain.EntitySource

data class WebHookDTO(
    @SerializedName("id")
    val id: String?,
    @SerializedName("deviceId")
    val deviceId: String?,
    @SerializedName("url")
    val url: String,
    @SerializedName("event")
    val event: WebHookEvent,
    @SerializedName("source")
    val source: EntitySource,
)
