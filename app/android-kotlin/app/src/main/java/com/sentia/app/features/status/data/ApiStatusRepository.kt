package com.sentia.app.features.status.data

import com.sentia.api.apis.HealthApi
import com.sentia.api.models.HealthDto
import com.sentia.app.core.error.Failure
import com.sentia.app.core.error.Result
import com.sentia.app.core.network.toServerFailure
import com.sentia.app.features.status.domain.ServerStatus
import com.sentia.app.features.status.domain.StatusRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

/** [StatusRepository] sobre el cliente generado de la API. */
class ApiStatusRepository @Inject constructor(
    private val api: HealthApi,
    private val json: Json,
) : StatusRepository {
    // Leer errorBody() bloquea: se hace fuera del hilo principal.
    override suspend fun check(): Result<ServerStatus> = Result.guard {
        withContext(Dispatchers.IO) { parse() }
    }

    private suspend fun parse(): ServerStatus {
        val response = api.healthCheck()
        val body = when {
            response.isSuccessful -> response.body()
            // 503 también trae cuerpo: el servidor responde pero la BD no.
            response.code() == 503 -> response.errorBody()?.string()?.let {
                json.decodeFromString<HealthDto>(it)
            }
            else -> throw response.toServerFailure(json)
        } ?: throw Failure.Unexpected
        return ServerStatus(
            databaseUp = body.database == HealthDto.Database.UP,
            environment = body.environment.value,
            version = body.version,
        )
    }
}
