package me.capcom.smsgateway.modules.localserver.routes

import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import me.capcom.smsgateway.domain.ProcessingState
import me.capcom.smsgateway.modules.incoming.db.IncomingMessageType
import me.capcom.smsgateway.modules.localserver.domain.messages.Message
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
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
    fun `message response retains API field names`() {
        val json = gson.toJson(
            Message(
                id = "message-42",
                deviceId = "device-1",
                state = ProcessingState.Sent,
                isHashed = false,
                isEncrypted = false,
                scheduleAt = null,
                createdAt = Date(1234),
                textMessage = null,
                dataMessage = null,
                mmsMessage = null,
                hashedMessage = null,
                recipients = listOf(
                    Message.Recipient("+15551234567", ProcessingState.Sent, null)
                ),
                states = mapOf(ProcessingState.Sent to Date(1234)),
            )
        )

        val keys = JsonParser.parseString(json).asJsonObject.keySet()
        assertEquals(
            setOf(
                "id", "deviceId", "state", "isHashed", "isEncrypted", "scheduleAt",
                "createdAt", "textMessage", "dataMessage", "mmsMessage", "hashedMessage",
                "recipients", "states"
            ),
            keys,
        )
    }
}
