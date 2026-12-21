package me.capcom.smsgateway.modules.health.domain

import com.google.gson.annotations.SerializedName

data class HealthResult(
    @SerializedName("status")
    val status: Status,
    @SerializedName("checks")
    val checks: Map<String, CheckResult>
)
