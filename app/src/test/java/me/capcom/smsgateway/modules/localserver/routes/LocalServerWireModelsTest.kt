package me.capcom.smsgateway.modules.localserver.routes

import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.google.gson.annotations.SerializedName
import me.capcom.smsgateway.domain.EntitySource
import me.capcom.smsgateway.domain.HealthResponse
import me.capcom.smsgateway.domain.MessageContent
import me.capcom.smsgateway.domain.ProcessingState
import me.capcom.smsgateway.domain.WebhookDelivery
import me.capcom.smsgateway.modules.events.ExternalEventType
import me.capcom.smsgateway.modules.gateway.GatewayApi
import me.capcom.smsgateway.modules.gateway.GatewaySettings
import me.capcom.smsgateway.modules.gateway.events.MessageCancelledEvent
import me.capcom.smsgateway.modules.gateway.inbox.EncryptedAttachment
import me.capcom.smsgateway.modules.health.domain.CheckResult
import me.capcom.smsgateway.modules.health.domain.HealthResult
import me.capcom.smsgateway.modules.health.domain.Status
import me.capcom.smsgateway.modules.incoming.db.IncomingMessageType
import me.capcom.smsgateway.modules.localserver.domain.Device
import me.capcom.smsgateway.modules.localserver.domain.GetLogsResponse
import me.capcom.smsgateway.modules.localserver.domain.InboxRefreshRequest
import me.capcom.smsgateway.modules.localserver.domain.SentSms
import me.capcom.smsgateway.modules.localserver.domain.SimCard
import me.capcom.smsgateway.modules.localserver.domain.TokenRequest
import me.capcom.smsgateway.modules.localserver.domain.TokenResponse
import me.capcom.smsgateway.modules.localserver.domain.messages.DataMessage
import me.capcom.smsgateway.modules.localserver.domain.messages.HashedMessage
import me.capcom.smsgateway.modules.localserver.domain.messages.Message
import me.capcom.smsgateway.modules.localserver.domain.messages.MmsMessage
import me.capcom.smsgateway.modules.localserver.domain.messages.PostMessageRequest
import me.capcom.smsgateway.modules.localserver.domain.messages.TextMessage
import me.capcom.smsgateway.modules.logs.db.LogEntry
import me.capcom.smsgateway.modules.messages.MessagesSettings
import me.capcom.smsgateway.modules.receiver.events.MessagesExportRequestedEvent
import me.capcom.smsgateway.modules.webhooks.domain.WebHookDTO
import me.capcom.smsgateway.modules.webhooks.domain.WebHookEvent
import me.capcom.smsgateway.modules.webhooks.domain.WebHookEventDTO
import me.capcom.smsgateway.modules.webhooks.payload.AppStartedPayload
import me.capcom.smsgateway.modules.webhooks.payload.BatchEventPayload
import me.capcom.smsgateway.modules.webhooks.payload.MessageEventPayload
import me.capcom.smsgateway.modules.webhooks.payload.MmsDownloadedPayload
import me.capcom.smsgateway.modules.webhooks.payload.MmsReceivedPayload
import me.capcom.smsgateway.modules.webhooks.payload.SmsEventPayload
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.lang.reflect.Modifier
import java.util.Date
import java.util.TimeZone

class LocalServerWireModelsTest {
    private lateinit var gson: com.google.gson.Gson
    private lateinit var defaultTimeZone: TimeZone

    @Before
    fun pinTimeZone() {
        defaultTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
        gson = GsonBuilder()
            .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
            .create()
    }

    @After
    fun restoreTimeZone() {
        TimeZone.setDefault(defaultTimeZone)
    }

    @Test
    fun `all local server wire models declare explicit SerializedName on every field`() {
        val wireModelClasses = listOf(
            // Local server responses & requests
            HealthResponse::class.java,
            HealthResult::class.java,
            CheckResult::class.java,
            Device::class.java,
            SimCard::class.java,
            SentSms::class.java,
            GetLogsResponse::class.java,
            TokenRequest::class.java,
            TokenResponse::class.java,
            InboxRefreshRequest::class.java,
            InboxRoutes.InboxMessage::class.java,
            InboxRoutes.AttachmentRef::class.java,
            Message::class.java,
            Message.Recipient::class.java,
            TextMessage::class.java,
            DataMessage::class.java,
            MmsMessage::class.java,
            MmsMessage.Attachment::class.java,
            HashedMessage::class.java,
            PostMessageRequest::class.java,
            WebHookDTO::class.java,
            // Room/storage JSON backing local server routes
            MessageContent.Text::class.java,
            MessageContent.Data::class.java,
            MessageContent.Mms::class.java,
            MessageContent.Mms.Attachment::class.java,
            // Outbound webhook payloads registered via local server
            WebHookEventDTO::class.java,
            MessageEventPayload::class.java,
            BatchEventPayload::class.java,
            AppStartedPayload::class.java,
            SmsEventPayload.SmsSent::class.java,
            SmsEventPayload.SmsDelivered::class.java,
            SmsEventPayload.SmsFailed::class.java,
            SmsEventPayload.SmsReceived::class.java,
            SmsEventPayload.SmsDataReceived::class.java,
            SmsEventPayload.SmsCancelled::class.java,
            MmsReceivedPayload::class.java,
            MmsDownloadedPayload::class.java,
            MmsDownloadedPayload.Attachment::class.java,
            // Cloud Gateway API DTOs and push/SSE event payloads
            GatewayApi.DeviceGetResponse::class.java,
            GatewayApi.DeviceRegisterRequest::class.java,
            GatewayApi.DeviceRegisterResponse::class.java,
            GatewayApi.DevicePatchRequest::class.java,
            GatewayApi.MessagePatchRequest::class.java,
            GatewayApi.PasswordChangeRequest::class.java,
            GatewayApi.GetUserCodeResponse::class.java,
            GatewayApi.MessageContent.Text::class.java,
            GatewayApi.MessageContent.Data::class.java,
            GatewayApi.MessageContent.Mms::class.java,
            GatewayApi.MessageContent.Mms.Attachment::class.java,
            GatewayApi.Message::class.java,
            GatewayApi.RecipientState::class.java,
            GatewayApi.WebHook::class.java,
            GatewayApi.SimCard::class.java,
            GatewayApi.InboxMessage::class.java,
            GatewayApi.InboxMessageAttachment::class.java,
            EncryptedAttachment::class.java,
            MessageCancelledEvent.Payload::class.java,
            MessagesExportRequestedEvent.Payload::class.java,
        )

        val missing = mutableListOf<String>()
        for (clazz in wireModelClasses) {
            val instanceFields = clazz.declaredFields.filter { field ->
                !Modifier.isStatic(field.modifiers) &&
                    !Modifier.isTransient(field.modifiers) &&
                    !field.isSynthetic
            }
            assertTrue("${clazz.name} should have at least one serialized field", instanceFields.isNotEmpty())
            for (field in instanceFields) {
                if (field.getAnnotation(SerializedName::class.java) == null) {
                    missing += "${clazz.name}#${field.name}"
                }
            }
        }

        assertEquals("Wire model fields missing @SerializedName", emptyList<String>(), missing)
    }

    @Test
    fun `all local server wire enums declare explicit SerializedName on every constant`() {
        val wireEnums = listOf(
            Status::class.java,
            ProcessingState::class.java,
            EntitySource::class.java,
            WebhookDelivery::class.java,
            IncomingMessageType::class.java,
            LogEntry.Priority::class.java,
            WebHookEvent::class.java,
            MessagesSettings.Period::class.java,
            MessagesSettings.SimSelectionMode::class.java,
            MessagesSettings.ProcessingOrder::class.java,
            GatewaySettings.NotificationChannel::class.java,
            GatewayApi.MessageState::class.java,
            GatewayApi.ProcessingOrder::class.java,
            ExternalEventType::class.java,
        )

        val missing = mutableListOf<String>()
        for (enumClass in wireEnums) {
            val enumFields = enumClass.declaredFields.filter { it.isEnumConstant }
            assertTrue("${enumClass.name} should have enum constants", enumFields.isNotEmpty())
            for (field in enumFields) {
                if (field.getAnnotation(SerializedName::class.java) == null) {
                    missing += "${enumClass.name}.${field.name}"
                }
            }
        }

        assertEquals("Wire enum constants missing @SerializedName", emptyList<String>(), missing)
    }

    @Test
    fun `health response retains API field names`() {
        val json = gson.toJson(
            HealthResponse(
                healthResult = HealthResult(
                    status = Status.PASS,
                    checks = mapOf(
                        "battery:level" to CheckResult(
                            status = Status.PASS,
                            observedValue = 85,
                            observedUnit = "percent",
                            description = "Battery level",
                        )
                    )
                ),
                version = "1.0.0",
                releaseId = 1,
            )
        )

        val obj = JsonParser.parseString(json).asJsonObject
        assertEquals(setOf("version", "releaseId", "status", "checks"), obj.keySet())
        assertEquals("pass", obj.get("status").asString)
        val check = obj.getAsJsonObject("checks").getAsJsonObject("battery:level")
        assertEquals(
            setOf("status", "observedValue", "observedUnit", "description"),
            check.keySet()
        )
    }

    @Test
    fun `device response retains API field names`() {
        val json = gson.toJson(
            Device(
                id = "device-1",
                name = "Google/Pixel",
                createdAt = Date(1000),
                updatedAt = Date(2000),
                lastSeen = Date(3000),
                simCards = listOf(
                    SimCard(0, 1, "+15551234567", "Carrier", "8901234")
                ),
                publicKey = "pub-key",
                keyVersion = 2,
            )
        )

        val obj = JsonParser.parseString(json).asJsonObject
        assertEquals(
            setOf("id", "name", "createdAt", "updatedAt", "lastSeen", "simCards", "publicKey", "keyVersion"),
            obj.keySet()
        )
        val sim = obj.getAsJsonArray("simCards")[0].asJsonObject
        assertEquals(
            setOf("slotIndex", "simNumber", "phoneNumber", "carrierName", "iccid"),
            sim.keySet()
        )
    }

    @Test
    fun `token response retains snake_case API field names`() {
        val json = gson.toJson(
            TokenResponse(
                id = "jti-1",
                tokenType = "Bearer",
                accessToken = "access-jwt",
                expiresAt = Date(1234),
                refreshToken = "refresh-jwt",
            )
        )

        val obj = JsonParser.parseString(json).asJsonObject
        assertEquals(
            setOf("id", "token_type", "access_token", "expires_at", "refresh_token"),
            obj.keySet()
        )
    }

    @Test
    fun `logs response retains API field names`() {
        val json = gson.toJson(
            GetLogsResponse(
                priority = LogEntry.Priority.WARN,
                module = "localserver",
                message = "sample",
                id = 9,
                context = JsonParser.parseString("""{"k":"v"}"""),
                createdAt = Date(1234),
            )
        )

        val obj = JsonParser.parseString(json).asJsonObject
        assertEquals(
            setOf("priority", "module", "message", "id", "context", "createdAt"),
            obj.keySet()
        )
        assertEquals("WARN", obj.get("priority").asString)
    }

    @Test
    fun `inbox response retains API field names`() {
        val json = gson.toJson(
            InboxRoutes.InboxMessage(
                id = "inbox-42",
                type = IncomingMessageType.SMS,
                sender = "+15551234567",
                recipient = "+15557654321",
                simNumber = 1,
                contentPreview = "sample",
                createdAt = Date(1234),
                attachments = listOf(
                    InboxRoutes.AttachmentRef(7, "image.jpg", 99, "image/jpeg")
                ),
            )
        )

        assertEquals(
            JsonParser.parseString(
                """{"id":"inbox-42","type":"SMS","sender":"+15551234567","recipient":"+15557654321","simNumber":1,"contentPreview":"sample","createdAt":"1970-01-01T00:00:01.234Z","attachments":[{"partId":7,"name":"image.jpg","size":99,"contentType":"image/jpeg"}]}"""
            ),
            JsonParser.parseString(json),
        )
    }

    @Test
    fun `message response retains nested content API field names`() {
        val json = gson.toJson(
            Message(
                id = "message-42",
                deviceId = "device-1",
                state = ProcessingState.Sent,
                isHashed = false,
                isEncrypted = false,
                scheduleAt = Date(5678),
                createdAt = Date(1234),
                textMessage = TextMessage("hello"),
                dataMessage = DataMessage("AQID", 5000),
                mmsMessage = MmsMessage(
                    subject = "subj",
                    text = "body",
                    attachments = listOf(MmsMessage.Attachment("image/png", "AAAA", "pic.png")),
                ),
                hashedMessage = HashedMessage("deadbeef"),
                recipients = listOf(
                    Message.Recipient("+15551234567", ProcessingState.Failed, "timeout")
                ),
                states = mapOf(ProcessingState.Sent to Date(1234)),
            )
        )

        val obj = JsonParser.parseString(json).asJsonObject
        assertEquals(
            setOf(
                "id", "deviceId", "state", "isHashed", "isEncrypted", "scheduleAt",
                "createdAt", "textMessage", "dataMessage", "mmsMessage", "hashedMessage",
                "recipients", "states"
            ),
            obj.keySet(),
        )
        assertEquals(setOf("text"), obj.getAsJsonObject("textMessage").keySet())
        assertEquals(setOf("data", "port"), obj.getAsJsonObject("dataMessage").keySet())
        assertEquals(setOf("subject", "text", "attachments"), obj.getAsJsonObject("mmsMessage").keySet())
        assertEquals(
            setOf("contentType", "data", "name"),
            obj.getAsJsonObject("mmsMessage").getAsJsonArray("attachments")[0].asJsonObject.keySet()
        )
        assertEquals(setOf("hash"), obj.getAsJsonObject("hashedMessage").keySet())
        assertEquals(
            setOf("phoneNumber", "state", "error"),
            obj.getAsJsonArray("recipients")[0].asJsonObject.keySet()
        )
    }

    @Test
    fun `request models deserialize from API JSON field names`() {
        val tokenReq = gson.fromJson(
            """{"ttl":3600,"scopes":["messages:send","messages:read"]}""",
            TokenRequest::class.java
        )
        assertEquals(3600L, tokenReq.ttl)
        assertEquals(listOf("messages:send", "messages:read"), tokenReq.scopes)

        val postReq = gson.fromJson(
            """{"id":"m1","textMessage":{"text":"hi"},"phoneNumbers":["+15551234567"],"simNumber":1,"withDeliveryReport":true,"isEncrypted":false,"priority":10,"deviceId":"dev1","ttl":60}""",
            PostMessageRequest::class.java
        )
        assertEquals("m1", postReq.id)
        assertEquals("hi", postReq.textMessage?.text)
        assertEquals(listOf("+15551234567"), postReq.phoneNumbers)
        assertNotNull(postReq.validUntil)

        val refreshReq = gson.fromJson(
            """{"since":"1970-01-01T00:00:01.000Z","until":"1970-01-01T00:00:02.000Z","messageTypes":["SMS","MMS"],"webhookDelivery":"Batch"}""",
            InboxRefreshRequest::class.java
        )
        assertEquals(setOf(IncomingMessageType.SMS, IncomingMessageType.MMS), refreshReq.messageTypes)
        assertEquals(WebhookDelivery.Batch, refreshReq.webhookDelivery)
    }

    @Test
    fun `webhook DTO and event payloads retain API field names`() {
        val dtoJson = gson.toJson(
            WebHookDTO(
                id = "wh-1",
                deviceId = "dev-1",
                url = "https://example.com/hook",
                event = WebHookEvent.SmsReceived,
                source = EntitySource.Local,
            )
        )
        val dtoObj = JsonParser.parseString(dtoJson).asJsonObject
        assertEquals(setOf("id", "deviceId", "url", "event", "source"), dtoObj.keySet())
        assertEquals("sms:received", dtoObj.get("event").asString)
        assertEquals("Local", dtoObj.get("source").asString)

        val eventJson = gson.toJson(
            WebHookEventDTO(
                id = "evt-1",
                webhookId = "wh-1",
                event = WebHookEvent.SmsReceived,
                deviceId = "dev-1",
                payload = SmsEventPayload.SmsReceived(
                    messageId = "msg-1",
                    sender = "+15551234567",
                    recipient = "+15557654321",
                    simNumber = 1,
                    message = "hello",
                    receivedAt = Date(1234),
                )
            )
        )
        val eventObj = JsonParser.parseString(eventJson).asJsonObject
        assertEquals(setOf("id", "webhookId", "event", "deviceId", "payload"), eventObj.keySet())
        assertEquals(
            setOf("messageId", "sender", "recipient", "simNumber", "phoneNumber", "message", "receivedAt"),
            eventObj.getAsJsonObject("payload").keySet()
        )
    }
}
