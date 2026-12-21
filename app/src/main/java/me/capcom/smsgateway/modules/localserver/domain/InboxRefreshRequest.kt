package me.capcom.smsgateway.modules.localserver.domain

import com.google.gson.annotations.SerializedName
import me.capcom.smsgateway.domain.WebhookDelivery
import me.capcom.smsgateway.modules.incoming.db.IncomingMessageType
import java.util.Date

data class InboxRefreshRequest(
    @SerializedName("since")
    val since: Date,
    @SerializedName("until")
    val until: Date,
    @SerializedName("messageTypes")
    val messageTypes: Set<IncomingMessageType>? = null,
    @Deprecated("Replaced with webhookDelivery")
    @SerializedName("triggerWebhooks")
    val triggerWebhooks: Boolean? = null,
    @SerializedName("webhookDelivery")
    val webhookDelivery: WebhookDelivery? = null,
) {
    val period: Pair<Date, Date>
        get() = since to until

    fun validate(): InboxRefreshRequest {
        if (since == null) {
            throw IllegalArgumentException("since is required")
        }

        if (until == null) {
            throw IllegalArgumentException("until is required")
        }

        if (since.after(until)) {
            throw IllegalArgumentException("since must be before until")
        }

        val allowed = setOf(IncomingMessageType.SMS, IncomingMessageType.MMS)
        if (messageTypes != null && messageTypes.isEmpty()) {
            throw IllegalArgumentException("messageTypes must not be empty")
        }

        val invalidTypes = (messageTypes ?: emptySet()) - allowed
        if (invalidTypes.isNotEmpty()) {
            throw IllegalArgumentException(
                "messageTypes contains unsupported values: ${invalidTypes.joinToString(",")}"
            )
        }
        return this
    }
}
