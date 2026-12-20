package me.capcom.smsgateway.modules.localserver

import android.content.ContentResolver
import android.provider.Telephony
import me.capcom.smsgateway.modules.localserver.domain.SentSmsPage
import me.capcom.smsgateway.modules.localserver.domain.SentSmsRow
import me.capcom.smsgateway.modules.localserver.domain.page

class SentSmsProvider(private val contentResolver: ContentResolver) {
    fun select(limit: Int, offset: Int): SentSmsPage {
        val rows = mutableListOf<SentSmsRow>()
        contentResolver.query(
            Telephony.Sms.Sent.CONTENT_URI,
            arrayOf("_id", "address", "body", "date", "date_sent", "sub_id"),
            "type = ?",
            arrayOf(Telephony.Sms.MESSAGE_TYPE_SENT.toString()),
            "date DESC, _id DESC",
        )?.use { cursor ->
            val idIndex = cursor.getColumnIndex("_id")
            val addressIndex = cursor.getColumnIndex("address")
            val bodyIndex = cursor.getColumnIndex("body")
            val dateIndex = cursor.getColumnIndex("date")
            val dateSentIndex = cursor.getColumnIndex("date_sent")
            val subIdIndex = cursor.getColumnIndex("sub_id")
            while (cursor.moveToNext()) {
                if (idIndex < 0 || cursor.isNull(idIndex)) continue
                rows += SentSmsRow(
                    id = cursor.getLong(idIndex),
                    address = addressIndex.takeIf { it >= 0 && !cursor.isNull(it) }?.let(cursor::getString),
                    body = bodyIndex.takeIf { it >= 0 && !cursor.isNull(it) }?.let(cursor::getString),
                    date = dateIndex.takeIf { it >= 0 && !cursor.isNull(it) }?.let(cursor::getLong),
                    dateSent = dateSentIndex.takeIf { it >= 0 && !cursor.isNull(it) }?.let(cursor::getLong),
                    simNumber = subIdIndex.takeIf { it >= 0 && !cursor.isNull(it) }?.let(cursor::getInt),
                )
            }
        }
        return rows.page(limit, offset)
    }
}
