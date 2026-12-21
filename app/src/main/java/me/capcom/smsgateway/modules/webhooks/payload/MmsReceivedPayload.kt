package me.capcom.smsgateway.modules.webhooks.payload

import com.google.gson.annotations.SerializedName
import java.util.Date

class MmsReceivedPayload(
    messageId: String,
    sender: String,
    recipient: String?,
    simNumber: Int?,
    @SerializedName("transactionId")
    val transactionId: String,
    @SerializedName("subject")
    val subject: String?,
    @SerializedName("size")
    val size: Long,
    @SerializedName("contentClass")
    val contentClass: String?,
    @SerializedName("receivedAt")
    val receivedAt: Date,
) : MessageEventPayload(messageId, sender, recipient, simNumber, sender)