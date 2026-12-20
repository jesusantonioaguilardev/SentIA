package com.sentia.app.features.safety.domain

import com.sentia.app.core.error.Result

/**
 * Recurso de ayuda en crisis (docs/08). Siempre viene del backend
 * (`GET /v1/safety/resources`), que lo verifica en una fuente oficial;
 * nunca se escribe a mano en el código.
 */
data class SafetyResource(
    val name: String,
    val description: String?,
    /** Número marcable: solo dígitos, espacios, guiones y `+` ([SafetyLinks]). */
    val phone: String?,
    val hours: String?,
    /** Fuente oficial, solo `https://` ([SafetyLinks]); `null` si el servidor mandó otra cosa. */
    val verifiedSourceUrl: String?,
    /** Fecha de verificación tal como la envía el servidor (ISO 8601). */
    val verifiedAt: String,
    /** Aprobado por el responsable clínico [VALIDAR-CLÍNICO]. */
    val clinicallyApproved: Boolean,
)

/** Lista de recursos y si viene del servidor o de la última copia guardada. */
data class SafetyResources(
    val items: List<SafetyResource>,
    /** `true` si no hubo conexión y se usó la última respuesta guardada del servidor. */
    val fromCache: Boolean,
)

/** Recursos de ayuda en crisis. */
interface SafetyRepository {
    /**
     * Pide los recursos al backend; sin red, devuelve la última respuesta
     * guardada. Solo falla si no hay red y nunca se descargaron.
     */
    suspend fun resources(): Result<SafetyResources>
}
