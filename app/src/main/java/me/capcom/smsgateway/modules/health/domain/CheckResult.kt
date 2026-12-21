package me.capcom.smsgateway.modules.health.domain

import com.google.gson.annotations.SerializedName

data class CheckResult(
    @SerializedName("status")
    val status: Status,
    @SerializedName("observedValue")
    val observedValue: Long,
    @SerializedName("observedUnit")
    val observedUnit: String,
    @SerializedName("description")
    val description: String,
)
