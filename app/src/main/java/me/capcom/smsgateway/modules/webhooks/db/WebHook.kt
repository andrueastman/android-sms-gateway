package me.capcom.smsgateway.modules.webhooks.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import me.capcom.smsgateway.domain.EntitySource
import me.capcom.smsgateway.modules.webhooks.domain.WebHookEvent

@Entity
data class WebHook(
    @PrimaryKey
    @SerializedName("id")
    val id: String,
    @SerializedName("url")
    val url: String,
    @SerializedName("event")
    val event: WebHookEvent,
    @SerializedName("source")
    val source: EntitySource,
)
