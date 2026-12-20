package me.capcom.smsgateway.modules.localserver.domain

import java.util.Date

data class SentSms(
    val id: String,
    val type: String = "SMS",
    val sender: String? = null,
    val recipient: String?,
    val contentPreview: String,
    val createdAt: Date,
    val simNumber: Int? = null,
)

data class SentSmsRow(
    val id: Long,
    val address: String?,
    val body: String?,
    val date: Long?,
    val dateSent: Long?,
    val simNumber: Int?,
)

data class SentSmsPage(val total: Int, val items: List<SentSms>)

fun List<SentSmsRow>.page(limit: Int, offset: Int): SentSmsPage {
    require(limit in 1..500) { "limit must be between 1 and 500" }
    require(offset >= 0) { "offset must be >= 0" }
    return SentSmsPage(size, drop(offset).take(limit).map(SentSmsRow::toSentSms))
}

fun SentSmsRow.toSentSms(): SentSms = SentSms(
    id = "sent:$id",
    recipient = address,
    contentPreview = body.orEmpty(),
    createdAt = Date((date?.takeIf { it != 0L } ?: dateSent ?: 0L).coerceAtLeast(0L)),
    simNumber = simNumber,
)
