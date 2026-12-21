package me.capcom.smsgateway.domain

import com.google.gson.annotations.SerializedName

sealed class MessageContent {
    data class Text(
        @SerializedName("text")
        val text: String,
    ) : MessageContent() {
        override fun toString(): String {
            return text
        }
    }

    data class Data(
        @SerializedName("data")
        val data: String,
        @SerializedName("port")
        val port: UShort,
    ) : MessageContent() {
        override fun toString(): String {
            return "$data:$port"
        }
    }

    data class Mms(
        @SerializedName("subject")
        val subject: String?,
        @SerializedName("text")
        val text: String?,
        @SerializedName("attachments")
        val attachments: List<Attachment>,
    ) : MessageContent() {
        data class Attachment(
            @SerializedName("contentType")
            val contentType: String,
            @SerializedName("name")
            val name: String?,
            @SerializedName("data")
            val data: String,
        )

        override fun toString(): String {
            val lines = mutableListOf<String>()

            subject?.let { lines.add(it) }
            text?.let { lines.add(it) }
            if (attachments.isNotEmpty()) {
                lines.add("Attachments: ${attachments.size}")
            }

            return lines.joinToString("\r\n")
        }
    }
}
