package me.capcom.smsgateway.modules.webhooks.payload

import com.google.gson.annotations.SerializedName
import java.util.Date

sealed class SmsEventPayload(
    messageId: String,
    sender: String?,
    recipient: String?,
    simNumber: Int?,

    phoneNumber: String,
) : MessageEventPayload(messageId, sender, recipient, simNumber, phoneNumber) {

    class SmsSent(
        messageId: String,
        sender: String?,
        recipient: String,
        simNumber: Int?,
        @SerializedName("partsCount")
        val partsCount: Int,
        @SerializedName("sentAt")
        val sentAt: Date,
    ) : SmsEventPayload(messageId, sender, recipient, simNumber, recipient)

    class SmsDelivered(
        messageId: String,
        sender: String?,
        recipient: String,
        simNumber: Int?,
        @SerializedName("deliveredAt")
        val deliveredAt: Date,
    ) : SmsEventPayload(messageId, sender, recipient, simNumber, recipient)

    class SmsFailed(
        messageId: String,
        sender: String?,
        recipient: String,
        simNumber: Int?,
        @SerializedName("failedAt")
        val failedAt: Date,
        @SerializedName("reason")
        val reason: String,
    ) : SmsEventPayload(messageId, sender, recipient, simNumber, recipient)

    class SmsReceived(
        messageId: String,
        sender: String,
        recipient: String?,
        simNumber: Int?,
        @SerializedName("message")
        val message: String,
        @SerializedName("receivedAt")
        val receivedAt: Date,
    ) : SmsEventPayload(messageId, sender, recipient, simNumber, sender)

    class SmsDataReceived(
        messageId: String,
        sender: String,
        recipient: String?,
        simNumber: Int?,
        @SerializedName("data")
        val data: String,
        @SerializedName("receivedAt")
        val receivedAt: Date,
    ) : SmsEventPayload(messageId, sender, recipient, simNumber, sender)

    class SmsCancelled(
        messageId: String,
        sender: String?,
        recipient: String,
        simNumber: Int?,
        @SerializedName("cancelledAt")
        val cancelledAt: Date,
    ) : SmsEventPayload(messageId, sender, recipient, simNumber, recipient)
}