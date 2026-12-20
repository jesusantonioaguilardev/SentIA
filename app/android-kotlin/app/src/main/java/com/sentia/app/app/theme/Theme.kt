package com.sentia.app.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/** Preferencia de tema. La opción en Ajustes llega con esa pantalla (Etapa 1). */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** true si el tema resuelto es oscuro. */
fun ThemeMode.isDark(systemIsDark: Boolean): Boolean = when (this) {
    ThemeMode.SYSTEM -> systemIsDark
    ThemeMode.LIGHT -> false
    ThemeMode.DARK -> true
}

/**
 * Tema "Serena & Calma" (ADR-0008). Por defecto sigue el modo del sistema.
 * El modo oscuro es derivado y está **por validar** con diseño (ADR-0008).
 */
@Composable
fun SentiaTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val dark = themeMode.isDark(isSystemInDarkTheme())
    CompositionLocalProvider(
        LocalSentiaColors provides if (dark) SentiaColors.Dark else SentiaColors.Light,
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = SentiaTypography,
            shapes = SentiaShapes.material,
            content = content,
        )
    }
}

object SentiaTheme {
    /** Colores extra del diseño que no están en `MaterialTheme.colorScheme`. */
    val colors: SentiaColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSentiaColors.current
}
