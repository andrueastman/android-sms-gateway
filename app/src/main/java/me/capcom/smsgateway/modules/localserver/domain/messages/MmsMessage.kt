package me.capcom.smsgateway.modules.localserver.domain.messages

import com.google.gson.annotations.SerializedName

data class MmsMessage(
    @SerializedName("subject")
    val subject: String? = null,
    @SerializedName("text")
    val text: String? = null,
    @SerializedName("attachments")
    val attachments: List<Attachment> = emptyList(),
) {
    data class Attachment(
        @SerializedName("contentType")
        val contentType: String,
        @SerializedName("data")
        val data: String,
        @SerializedName("name")
        val name: String? = null,
    ) {
        fun validate(index: Int) {
            if (contentType.isBlank()) {
                throw IllegalArgumentException("Attachment $index: contentType is required")
            }
            if (data.isBlank()) {
                throw IllegalArgumentException("Attachment $index: must provide data")
            }
        }
    }
}
