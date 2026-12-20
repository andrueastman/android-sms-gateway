package me.capcom.smsgateway.modules.localserver.domain

import com.google.gson.GsonBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Date

class SentSmsTest {
    @Test
    fun `maps stable sent id recipient and nullable body`() {
        val item = SentSmsRow(42, "+15551234567", null, 1234, null, 1).toSentSms()
        assertEquals("sent:42", item.id)
        assertEquals("SMS", item.type)
        assertEquals("+15551234567", item.recipient)
        assertEquals("", item.contentPreview)
        assertEquals(1234L, item.createdAt.time)
        assertEquals(1, item.simNumber)
    }

    @Test
    fun `uses date sent when date is zero or missing`() {
        assertEquals(5678L, SentSmsRow(1, null, "body", 0, 5678, null).toSentSms().createdAt.time)
        assertEquals(5678L, SentSmsRow(1, null, "body", null, 5678, null).toSentSms().createdAt.time)
    }

    @Test
    fun `date takes precedence over date sent`() {
        assertEquals(1234L, SentSmsRow(1, null, "body", 1234, 5678, null).toSentSms().createdAt.time)
    }

    @Test
    fun `pagination retains total before slicing`() {
        val page = listOf(
            SentSmsRow(3, null, "newest", 3, null, null),
            SentSmsRow(2, null, "middle", 2, null, null),
            SentSmsRow(1, null, "oldest", 1, null, null),
        ).page(limit = 1, offset = 1)
        assertEquals(3, page.total)
        assertEquals(listOf("sent:2"), page.items.map { it.id })
    }

    @Test
    fun `serialized sent item keeps backend contract field names`() {
        val json = GsonBuilder()
            .setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSXXX")
            .create()
            .toJson(
                SentSms(
                    id = "sent:42",
                    recipient = "+15551234567",
                    contentPreview = "hello",
                    createdAt = Date(1234),
                    simNumber = 1,
                )
            )

        listOf("id", "type", "recipient", "contentPreview", "createdAt", "simNumber")
            .forEach { assertTrue("missing $it in $json", json.contains("\"$it\":")) }
        listOf("a", "b", "c", "d", "e", "f")
            .forEach { assertTrue("unexpected obfuscated key $it in $json", !json.contains("\"$it\":")) }
    }

    @Test(expected = IllegalArgumentException::class)
    fun `pagination rejects invalid limit`() {
        emptyList<SentSmsRow>().page(limit = 0, offset = 0)
    }
}
