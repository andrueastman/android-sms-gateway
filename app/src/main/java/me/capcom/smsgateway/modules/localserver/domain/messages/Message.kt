package me.capcom.smsgateway.modules.localserver.domain.messages

import com.google.gson.annotations.SerializedName
import me.capcom.smsgateway.domain.ProcessingState
import java.util.Date

open class Message(
    @SerializedName("id")
    val id: String,
    @SerializedName("deviceId")
    val deviceId: String,
    @SerializedName("state")
    val state: ProcessingState,
    @SerializedName("isHashed")
    val isHashed: Boolean,
    @SerializedName("isEncrypted")
    val isEncrypted: Boolean,
    @SerializedName("scheduleAt")
    val scheduleAt: Date?,
    @SerializedName("createdAt")
    val createdAt: Date,
    @SerializedName("textMessage")
    val textMessage: TextMessage?,
    @SerializedName("dataMessage")
    val dataMessage: DataMessage?,
    @SerializedName("mmsMessage")
    val mmsMessage: MmsMessage?,
    @SerializedName("hashedMessage")
    val hashedMessage: HashedMessage?,
    @SerializedName("recipients")
    val recipients: List<Recipient>,
    @SerializedName("states")
    val states: Map<ProcessingState, Date>,
) {
    data class Recipient(
        @SerializedName("phoneNumber")
        val phoneNumber: String,
        @SerializedName("state")
        val state: ProcessingState,
        @SerializedName("error")
        val error: String?,
    )
}
