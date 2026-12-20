package com.sentia.app.features.status.domain

import com.sentia.app.core.error.Result

/** Estado del backend según `GET /v1/health`. */
data class ServerStatus(
    /** `false` si el servidor responde pero no alcanza la base de datos. */
    val databaseUp: Boolean,
    /** Entorno reportado por el servidor (`dev`, `staging`, `prod`). */
    val environment: String,
    /** Versión del backend. */
    val version: String,
)

/** Consulta el estado del backend. */
interface StatusRepository {
    /** Devuelve el estado del servidor o un fallo de red/servidor. */
    suspend fun check(): Result<ServerStatus>
}
