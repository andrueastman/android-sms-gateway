package me.capcom.smsgateway.modules.webhooks.payload

import com.google.gson.annotations.SerializedName

abstract class MessageEventPayload(
    @SerializedName("messageId")
    val messageId: String,
    @SerializedName("sender")
    val sender: String?,
    @SerializedName("recipient")
    val recipient: String?,
    @SerializedName("simNumber")
    val simNumber: Int?,

    @Deprecated("Use sender for received events, recipient for sent events")
    @SerializedName("phoneNumber")
    val phoneNumber: String,
)
