package me.capcom.smsgateway.modules.webhooks.payload

import com.google.gson.annotations.SerializedName
import java.util.Date

class MmsDownloadedPayload(
    messageId: String,
    sender: String,
    recipient: String?,
    simNumber: Int?,
    @SerializedName("body")
    val body: String?,
    @SerializedName("subject")
    val subject: String?,
    @SerializedName("attachments")
    val attachments: List<Attachment>,
    @SerializedName("receivedAt")
    val receivedAt: Date,
) : MessageEventPayload(messageId, sender, recipient, simNumber, sender) {
    class Attachment(
        @SerializedName("partId")
        val partId: Long,
        @SerializedName("contentType")
        val contentType: String,
        @SerializedName("name")
        val name: String?,
        @SerializedName("size")
        val size: Long?,
        @SerializedName("data")
        val data: String?,
    )
}
