package com.sentia.app.core.network

import com.sentia.app.core.error.Failure
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import retrofit2.Response

/** Formato de error de la API: `{ error: { code, message, traceId } }` (docs/05). */
@Serializable
private data class ApiErrorBody(val error: ApiError? = null) {
    @Serializable
    data class ApiError(val code: String? = null)
}

/**
 * Convierte una respuesta no exitosa en [Failure.Server] con el `error.code`
 * de la API, si viene. Nunca expone el mensaje técnico a la UI.
 */
internal fun Response<*>.toServerFailure(json: Json): Failure.Server {
    val code = runCatching {
        errorBody()?.string()?.let { json.decodeFromString<ApiErrorBody>(it).error?.code }
    }.getOrNull()
    return Failure.Server(statusCode = code(), code = code)
}
