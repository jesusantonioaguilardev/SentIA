package com.sentia.app.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Tema "Serena & Calma" (ADR-0008). Sigue el modo del sistema; el ajuste
 * manual llega con Ajustes en la Etapa 1.
 */
@Composable
fun SentiaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalSentiaColors provides if (darkTheme) SentiaColors.Dark else SentiaColors.Light,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = SentiaTypography,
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
