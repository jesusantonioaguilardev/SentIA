package com.sentia.app.features.safety.data

import com.sentia.api.apis.SafetyApi
import com.sentia.api.models.SafetyResourceDto
import com.sentia.app.core.error.Failure
import com.sentia.app.core.error.Result
import com.sentia.app.features.safety.domain.SafetyLinks
import com.sentia.app.features.safety.domain.SafetyResource
import com.sentia.app.features.safety.domain.SafetyResources
import com.sentia.app.features.safety.domain.SafetyRepository
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import javax.inject.Inject

/**
 * Pide los recursos al backend con un tiempo de espera corto y, si falla, usa
 * la última respuesta guardada: la ayuda no debe depender de la red. Misma
 * lógica que `features/safety` de Flutter, salvo que no hay copia escrita a
 * mano en la app: todo viene de `GET /v1/safety/resources`.
 */
class ApiSafetyRepository @Inject constructor(
    private val api: SafetyApi,
    private val cache: SafetyResourceCache,
    private val json: Json,
) : SafetyRepository {
    private val serializer = ListSerializer(SafetyResourceDto.serializer())

    override suspend fun resources(): Result<SafetyResources> {
        fetch()?.let { dtos ->
            // La copia guardada es solo una conveniencia: si falla, igual se muestran.
            runCatching { cache.write(json.encodeToString(serializer, dtos)) }
            return Result.Ok(SafetyResources(items = dtos.map(::toDomain), fromCache = false))
        }
        val cached = cache.read()
            ?.let { runCatching { json.decodeFromString(serializer, it) }.getOrNull() }
            ?.takeIf { it.isNotEmpty() }
            ?: return Result.Err(Failure.Network)
        return Result.Ok(SafetyResources(items = cached.map(::toDomain), fromCache = true))
    }

    /** Recursos del servidor, o `null` si no hubo red, hubo error o vino vacío. */
    private suspend fun fetch(): List<SafetyResourceDto>? = try {
        withTimeout(TIMEOUT_MS) {
            val response = api.safetyResources(country = COUNTRY)
            response.body().takeIf { response.isSuccessful && !it.isNullOrEmpty() }
        }
    } catch (e: TimeoutCancellationException) {
        null
    } catch (e: kotlin.coroutines.cancellation.CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }

    // Se filtra aquí para que valga igual con datos del servidor y de la copia guardada.
    private fun toDomain(dto: SafetyResourceDto) = SafetyResource(
        name = dto.name,
        description = dto.description,
        phone = SafetyLinks.dialablePhoneOrNull(dto.phone),
        hours = dto.hours,
        verifiedSourceUrl = SafetyLinks.httpsUrlOrNull(dto.verifiedSourceUrl),
        verifiedAt = dto.verifiedAt,
        clinicallyApproved = dto.clinicalApproval == SafetyResourceDto.ClinicalApproval.APPROVED,
    )

    private companion object {
        // MVP solo en México (docs/08), igual que la app Flutter.
        const val COUNTRY = "MX"
        const val TIMEOUT_MS = 4_000L
    }
}
