package me.capcom.smsgateway.modules.localserver.routes

import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.get
import kotlinx.coroutines.CancellationException
import me.capcom.smsgateway.modules.localserver.SentSmsProvider
import me.capcom.smsgateway.modules.localserver.auth.AuthScopes
import me.capcom.smsgateway.modules.localserver.auth.requireScope

class SentRoutes(private val provider: SentSmsProvider) {
    fun register(routing: Route) {
        routing.get {
            if (!requireScope(AuthScopes.MessagesRead)) return@get
            val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 50
            val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0
            if (limit !in 1..500) {
                call.respond(HttpStatusCode.BadRequest, mapOf("message" to "limit must be between 1 and 500"))
                return@get
            }
            if (offset < 0) {
                call.respond(HttpStatusCode.BadRequest, mapOf("message" to "offset must be >= 0"))
                return@get
            }
            try {
                val page = provider.select(limit, offset)
                call.response.headers.append("X-Total-Count", page.total.toString())
                call.respond(page.items)
            } catch (e: CancellationException) {
                throw e
            } catch (e: SecurityException) {
                call.respond(HttpStatusCode.Forbidden, mapOf("message" to "READ_SMS permission is required"))
            } catch (e: Exception) {
                call.respond(HttpStatusCode.InternalServerError, mapOf("message" to "Failed to retrieve sent messages: ${e.message}"))
            }
        }
    }
}
