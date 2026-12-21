package me.capcom.smsgateway.domain

import com.google.gson.annotations.SerializedName

enum class EntitySource {
    @SerializedName("Local")
    Local,
    @SerializedName("Cloud")
    Cloud,

    @Deprecated("Not used anymore")
    @SerializedName("Gateway")
    Gateway,
}
