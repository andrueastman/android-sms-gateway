package me.capcom.smsgateway.domain

import com.google.gson.annotations.SerializedName
import me.capcom.smsgateway.BuildConfig
import me.capcom.smsgateway.modules.health.domain.CheckResult
import me.capcom.smsgateway.modules.health.domain.HealthResult
import me.capcom.smsgateway.modules.health.domain.Status

class HealthResponse(
    healthResult: HealthResult,

    @SerializedName("version")
    val version: String = BuildConfig.VERSION_NAME,
    @SerializedName("releaseId")
    val releaseId: Int = BuildConfig.VERSION_CODE,
) {
    @SerializedName("status")
    val status: Status = healthResult.status
    @SerializedName("checks")
    val checks: Map<String, CheckResult> = healthResult.checks
}
