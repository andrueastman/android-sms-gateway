package me.capcom.smsgateway.modules.incoming.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

enum class IncomingMessageType {
    @SerializedName("SMS")
    SMS,
    @SerializedName("DATA_SMS")
    DATA_SMS,
    @SerializedName("MMS")
    MMS,
    @SerializedName("MMS_DOWNLOADED")
    MMS_DOWNLOADED,
}

@Entity(
    tableName = "incoming_messages",
    indices = [
        Index(value = ["createdAt"]),
        Index(value = ["type"]),
    ]
)
data class IncomingMessage(
    @PrimaryKey val id: String,
    val type: IncomingMessageType,
    val sender: String,
    val recipient: String?,
    val simNumber: Int?,
    val subscriptionId: Int?,
    val contentPreview: String,
    val createdAt: Long = System.currentTimeMillis(),
)
