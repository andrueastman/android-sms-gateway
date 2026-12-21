package me.capcom.smsgateway.modules.localserver.domain

import com.google.gson.annotations.SerializedName
import java.util.Date

/**
 * Represents a device known to the local server.
 *
 * Wire contract, kept in parity with the server's `smsgateway.Device`
 * (`client-go/smsgateway/domain_devices.go`): [publicKey] and [keyVersion] are
 * nullable and are omitted from the response when null, mirroring the Go
 * `omitempty` pointers, and are always emitted together.
 *
 * JSON key order is deliberately not part of this contract: objects are
 * unordered, and the serializer emits fields in the JVM's `getDeclaredFields()`
 * order, which the platform does not guarantee. The two key fields are declared
 * last only because they were added last.
 *
 * `deletedAt` is intentionally absent: the server omits it for every listed
 * device, so including it would not change the response.
 */
data class Device(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("createdAt")
    val createdAt: Date,
    @SerializedName("updatedAt")
    val updatedAt: Date,
    @SerializedName("lastSeen")
    val lastSeen: Date,
    @SerializedName("simCards")
    val simCards: List<SimCard> = emptyList(),
    @SerializedName("publicKey")
    val publicKey: String? = null,
    @SerializedName("keyVersion")
    val keyVersion: Int? = null,
)
