package com.sentia.app.features.safety.domain

import java.net.URI

/**
 * Filtros para lo que la pantalla de ayuda abre fuera de la app. Los datos
 * vienen del servidor o de la copia guardada, así que no se confía en ellos:
 * lo que no pasa el filtro se descarta y su botón no se muestra.
 */
object SafetyLinks {
    private val phoneChars = Regex("[0-9 +-]+")

    /** El enlace si es `https://` con host; cualquier otro esquema da `null`. */
    fun httpsUrlOrNull(raw: String?): String? {
        val uri = raw?.trim()?.let { runCatching { URI(it) }.getOrNull() } ?: return null
        return raw.trim().takeIf { uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrEmpty() }
    }

    /** El teléfono si solo trae dígitos, espacios, guiones y `+` (y al menos un dígito). */
    fun dialablePhoneOrNull(raw: String?): String? =
        raw?.trim()?.takeIf { phoneChars.matches(it) && it.any(Char::isDigit) }
}
