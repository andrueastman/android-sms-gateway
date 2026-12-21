package me.capcom.smsgateway.modules.webhooks.payload

import com.google.gson.annotations.SerializedName
import me.capcom.smsgateway.modules.localserver.domain.SimCard

data class AppStartedPayload(
    @SerializedName("simCards")
    val simCards: List<SimCard>,
)
