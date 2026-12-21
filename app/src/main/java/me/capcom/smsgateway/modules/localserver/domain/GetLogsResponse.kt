package me.capcom.smsgateway.modules.localserver.domain

import com.google.gson.JsonElement
import com.google.gson.annotations.SerializedName
import me.capcom.smsgateway.modules.logs.db.LogEntry
import java.util.Date

data class GetLogsResponse(
    @SerializedName("priority")
    val priority: LogEntry.Priority,
    @SerializedName("module")
    val module: String,
    @SerializedName("message")
    val message: String,
    @SerializedName("id")
    val id: Long = 0,
    @SerializedName("context")
    val context: JsonElement? = null,
    @SerializedName("createdAt")
    val createdAt: Date,
) {
    companion object {
        fun from(log: LogEntry) = GetLogsResponse(
            priority = log.priority,
            module = log.module,
            message = log.message,
            id = log.id,
            context = log.context,
            createdAt = Date(log.createdAt)
        )
    }
}
