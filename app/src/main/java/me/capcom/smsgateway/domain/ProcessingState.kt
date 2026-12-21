package me.capcom.smsgateway.domain

import com.google.gson.annotations.SerializedName

enum class ProcessingState {
    @SerializedName("Pending")
    Pending,
    @SerializedName("Cancelled")
    Cancelled,
    @SerializedName("Processed")
    Processed,
    @SerializedName("Sent")
    Sent,
    @SerializedName("Delivered")
    Delivered,
    @SerializedName("Failed")
    Failed
}
