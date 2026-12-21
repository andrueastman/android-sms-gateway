package me.capcom.smsgateway.modules.gateway

import com.google.gson.annotations.SerializedName
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.UserAgent
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.Url
import io.ktor.http.contentType
import io.ktor.http.hostWithPort
import io.ktor.serialization.gson.gson
import io.ktor.util.encodeBase64
import me.capcom.smsgateway.BuildConfig
import me.capcom.smsgateway.domain.ProcessingState
import me.capcom.smsgateway.extensions.configure
import me.capcom.smsgateway.modules.webhooks.domain.WebHookEvent
import java.util.Date

class GatewayApi(
    private val baseUrl: String,
    private val privateToken: String?
) {
    val hostname: String
        get() = Url(baseUrl).hostWithPort

    private val client = HttpClient(OkHttp) {
        install(UserAgent) {
            agent = "me.capcom.smsgateway/" + BuildConfig.VERSION_NAME
        }
        install(ContentNegotiation) {
            gson {
                configure()
            }
        }
        expectSuccess = true
    }

    suspend fun getDevice(token: String?): DeviceGetResponse {
        return client.get("$baseUrl/device") {
            token?.let { bearerAuth(it) }
        }.body()
    }

    suspend fun deviceRegister(
        request: DeviceRegisterRequest,
        credentials: Pair<String, String>?
    ): DeviceRegisterResponse {
        return client.post("$baseUrl/device") {
            when {
                credentials != null -> basicAuth(credentials.first, credentials.second)
                privateToken != null -> bearerAuth(privateToken)
            }
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun deviceRegister(
        request: DeviceRegisterRequest,
        code: String
    ): DeviceRegisterResponse {
        return client.post("$baseUrl/device") {
            header("Authorization", "Code $code")
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun devicePatch(token: String, request: DevicePatchRequest) {
        client.patch("$baseUrl/device") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }

    suspend fun getMessages(token: String, processingOrder: ProcessingOrder): List<Message> {
        return client.get("$baseUrl/message") {
            parameter("order", processingOrder)
            bearerAuth(token)
        }.body()
    }

    suspend fun patchMessages(token: String, request: List<MessagePatchRequest>) {
        client.patch("$baseUrl/message") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }

    suspend fun postInbox(token: String, messages: List<InboxMessage>) {
        client.post("$baseUrl/inbox") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(messages)
        }
    }

    suspend fun getWebHooks(token: String): List<WebHook> {
        return client.get("$baseUrl/webhooks") {
            bearerAuth(token)
        }.body()
    }

    suspend fun getUserCode(credentials: Pair<String, String>): GetUserCodeResponse {
        return client.get("$baseUrl/user/code") {
            basicAuth(credentials.first, credentials.second)
        }.body()
    }

    suspend fun changeUserPassword(token: String, request: PasswordChangeRequest) {
        client.patch("$baseUrl/user/password") {
            bearerAuth(token)
            contentType(ContentType.Application.Json)
            setBody(request)
        }
    }

    suspend fun getSettings(token: String): Map<String, *> {
        return client.get("$baseUrl/settings") {
            bearerAuth(token)
        }.body()
    }

    ///////////////////////////////////////////////////////////////////////////
    private fun HttpRequestBuilder.bearerAuth(token: String) {
        header(HttpHeaders.Authorization, "Bearer $token")
    }

    private fun HttpRequestBuilder.basicAuth(username: String, password: String) {
        header(HttpHeaders.Authorization, "Basic ${"$username:$password".encodeBase64()}")
    }

    ///////////////////////////////////////////////////////////////////////////
    data class DeviceGetResponse(
        @SerializedName("externalIp")
        val externalIp: String,
    )

    data class DeviceRegisterRequest(
        @SerializedName("name")
        val name: String,
        @SerializedName("pushToken")
        val pushToken: String?,
        @SerializedName("simCards")
        val simCards: List<SimCard>,
        @SerializedName("publicKey")
        val publicKey: String? = null,
        @SerializedName("keyVersion")
        val keyVersion: Int? = null,
        @SerializedName("pushTokenType")
        val pushTokenType: String? = null,
    )

    data class DeviceRegisterResponse(
        @SerializedName("id")
        val id: String,
        @SerializedName("token")
        val token: String,
        @SerializedName("login")
        val login: String,
        @SerializedName("password")
        val password: String?,
    )

    data class DevicePatchRequest(
        @SerializedName("id")
        val id: String,
        @SerializedName("pushToken")
        val pushToken: String?,
        @SerializedName("publicKey")
        val publicKey: String?,
        @SerializedName("keyVersion")
        val keyVersion: Int?,
        @SerializedName("simCards")
        val simCards: List<SimCard>?,
        @SerializedName("pushTokenType")
        val pushTokenType: String? = null,
    )

    data class MessagePatchRequest(
        @SerializedName("id")
        val id: String,
        @SerializedName("state")
        val state: ProcessingState,
        @SerializedName("recipients")
        val recipients: List<RecipientState>,
        @SerializedName("states")
        val states: Map<ProcessingState, Date>
    )

    data class PasswordChangeRequest(
        @SerializedName("currentPassword")
        val currentPassword: String,
        @SerializedName("newPassword")
        val newPassword: String
    )

    data class GetUserCodeResponse(
        @SerializedName("code")
        val code: String,
        @SerializedName("validUntil")
        val validUntil: Date
    )

    ////////////////////////////////////////////////////////////////////////////////////////////////
    sealed class MessageContent {
        class Text(
            @SerializedName("text")
            val text: String,
        ) : MessageContent()

        class Data(
            @SerializedName("data")
            val data: String,
            @SerializedName("port")
            val port: UShort,
        ) : MessageContent()

        class Mms(
            @SerializedName("subject")
            val subject: String?,
            @SerializedName("text")
            val text: String?,
            // Gson can leave this null when the field is omitted (text-only
            // MMS), despite the non-null Kotlin type. Normalize via the
            // public accessor below so callers never see null.
            @SerializedName("attachments")
            private val _attachments: List<Attachment>?,
        ) : MessageContent() {
            val attachments: List<Attachment>
                get() = _attachments.orEmpty()

            class Attachment(
                @SerializedName("contentType")
                val contentType: String,
                @SerializedName("name")
                val name: String?,
                @SerializedName("data")
                val data: String,
            )
        }
    }

    data class Message(
        @SerializedName("id")
        val id: String,
        @SerializedName("textMessage")
        val _textMessage: MessageContent.Text?,
        @SerializedName("dataMessage")
        val _dataMessage: MessageContent.Data?,
        @SerializedName("mmsMessage")
        val _mmsMessage: MessageContent.Mms?,
        @SerializedName("phoneNumbers")
        val phoneNumbers: List<String>,
        @SerializedName("simNumber")
        val simNumber: Int?,
        @SerializedName("withDeliveryReport")
        val withDeliveryReport: Boolean?,
        @SerializedName("isEncrypted")
        val isEncrypted: Boolean?,
        @SerializedName("validUntil")
        val validUntil: Date?,
        @SerializedName("scheduleAt")
        val scheduleAt: Date?,
        @SerializedName("priority")
        val priority: Byte?,
        @SerializedName("state")
        val state: MessageState?,
        @SerializedName("createdAt")
        val createdAt: Date?,

        @SerializedName("message")
        val _message: String?,
    ) {
        val content: MessageContent
            get() = this._dataMessage
                ?: this._textMessage
                ?: this._mmsMessage
                ?: _message?.let { MessageContent.Text(it) }
                ?: throw RuntimeException("Invalid message content")
    }

    data class RecipientState(
        @SerializedName("phoneNumber")
        val phoneNumber: String,
        @SerializedName("state")
        val state: ProcessingState,
        @SerializedName("error")
        val error: String?,
    )

    /**
     * Wire-level message state as reported by the gateway server. Mirrors the
     * server vocabulary exactly, including Cancelling - a server-side async
     * cancellation marker resolved in [me.capcom.smsgateway.modules.gateway.GatewayService]
     * that never enters the local domain (kept separate from the local
     * [ProcessingState], which never contains Cancelling).
     */
    enum class MessageState {
        @SerializedName("Pending")
        Pending,

        @SerializedName("Cancelling")
        Cancelling,

        @SerializedName("Cancelled")
        Cancelled,

        @SerializedName("Processed")
        Processed,

        @SerializedName("Sent")
        Sent,

        @SerializedName("Delivered")
        Delivered,

        @SerializedName("Failed")
        Failed
    }

    data class WebHook(
        @SerializedName("id")
        val id: String,
        @SerializedName("url")
        val url: String,
        @SerializedName("event")
        val event: WebHookEvent,
    )

    enum class ProcessingOrder {
        @SerializedName("lifo")
        LIFO,

        @SerializedName("fifo")
        FIFO;

        override fun toString(): String {
            return this.name.lowercase()
        }
    }

    data class SimCard(
        @SerializedName("slotIndex")
        val slotIndex: Int,
        @SerializedName("simNumber")
        val simNumber: Int,
        @SerializedName("phoneNumber")
        val phoneNumber: String?,
        @SerializedName("carrierName")
        val carrierName: String?,
        @SerializedName("iccid")
        val iccid: String?,
    )

    object InboxMessageType {
        const val SMS = "SMS"
        const val DATA_SMS = "DATA_SMS"
        const val MMS = "MMS"
        const val MMS_DOWNLOADED = "MMS_DOWNLOADED"
    }

    data class InboxMessage(
        @SerializedName("id")
        val id: String,
        @SerializedName("type")
        val type: String,
        @SerializedName("sender")
        val sender: String,
        @SerializedName("recipient")
        val recipient: String?,
        @SerializedName("simNumber")
        val simNumber: Int?,
        @SerializedName("content")
        val content: String,
        @SerializedName("isEncrypted")
        val isEncrypted: Boolean = true,
        @SerializedName("createdAt")
        val createdAt: Date,
        @SerializedName("attachments")
        val attachments: List<InboxMessageAttachment>?,
    )

    data class InboxMessageAttachment(
        @SerializedName("partId")
        val partId: Long,
        @SerializedName("contentType")
        val contentType: String,
        @SerializedName("name")
        val name: String,
        @SerializedName("size")
        val size: Long?,
        // the E2E envelope of the encrypted attachment data, not base64
        @SerializedName("data")
        val data: String,
    )
}
