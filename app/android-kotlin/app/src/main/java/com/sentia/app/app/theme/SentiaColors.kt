package com.sentia.app.app.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Colores del diseño "Serena & Calma" que no existen en `ColorScheme`.
 * Uso: `SentiaTheme.colors`.
 */
@Immutable
data class SentiaColors(
    /** Fondo y texto de insignias de privacidad. */
    val privacyContainer: Color,
    val onPrivacyContainer: Color,
    /** Superficies de calma / refuerzo positivo (salvia). */
    val calmContainer: Color,
    val onCalmContainer: Color,
    /**
     * Avisos suaves (ámbar) y señales emocionales sensibles (rosa apagado).
     * Ninguno es una alarma: el rojo (`colorScheme.error`) queda solo para crisis y errores.
     */
    val notice: Color,
    val sensitive: Color,
    /** Borde finísimo de tarjetas y sombra ambiental. */
    val hairline: Color,
    val ambientShadow: Color,
) {
    companion object {
        val Light = SentiaColors(
            privacyContainer = Color(0x66EFDBFF), // tertiary-fixed al 40 %
            onPrivacyContainer = Color(0xFF504062),
            calmContainer = Color(0xFFBCEBC2),
            onCalmContainer = Color(0xFF416C4B),
            notice = Color(0xFFD98E52),
            sensitive = Color(0xFFC26767),
            hairline = Color(0x0F2C3539),
            ambientShadow = Color(0x0D2C3539),
        )

        /** POR VALIDAR (ADR-0008): derivado, sin diseño propio. */
        val Dark = SentiaColors(
            privacyContainer = Color(0xFF504062),
            onPrivacyContainer = Color(0xFFEFDBFF),
            calmContainer = Color(0xFF254F31),
            onCalmContainer = Color(0xFFBEEEC5),
            notice = Color(0xFFF0B07F),
            sensitive = Color(0xFFE59A9A),
            hairline = Color(0x1FE9F2F7),
            ambientShadow = Color(0x40000000),
        )
    }
}

internal val LocalSentiaColors = staticCompositionLocalOf { SentiaColors.Light }
