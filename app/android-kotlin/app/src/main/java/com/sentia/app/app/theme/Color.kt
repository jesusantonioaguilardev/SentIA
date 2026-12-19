package com.sentia.app.app.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Paleta "Serena & Calma" — fuente de verdad: docs/design/DESIGN.md.
// Misma paleta que app/lib/app/theme/app_colors.dart (Flutter).

internal val LightColors = lightColorScheme(
    primary = Color(0xFF1E536F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF3A6B88),
    onPrimaryContainer = Color(0xFFCAE8FF),
    inversePrimary = Color(0xFF9CCDED),
    secondary = Color(0xFF3D6847),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFBCEBC2),
    onSecondaryContainer = Color(0xFF416C4B),
    tertiary = Color(0xFF58476A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFF705F83),
    onTertiaryContainer = Color(0xFFF0DEFF),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFF3FBFF),
    onBackground = Color(0xFF141D21),
    surface = Color(0xFFF3FBFF),
    onSurface = Color(0xFF141D21),
    surfaceVariant = Color(0xFFDBE4E9),
    onSurfaceVariant = Color(0xFF41484D),
    surfaceTint = Color(0xFF326380),
    inverseSurface = Color(0xFF293236),
    inverseOnSurface = Color(0xFFE9F2F7),
    outline = Color(0xFF71787E),
    outlineVariant = Color(0xFFC1C7CE),
    surfaceDim = Color(0xFFD2DBE0),
    surfaceBright = Color(0xFFF3FBFF),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFECF5FA),
    surfaceContainer = Color(0xFFE6EFF4),
    surfaceContainerHigh = Color(0xFFE0EAEF),
    surfaceContainerHighest = Color(0xFFDBE4E9),
)

// POR VALIDAR (ADR-0008): el diseño solo define el modo claro; esta deriva de
// los mismos tonos con contraste AA (ver ThemeContrastTest).
// TODO(etapa-1): validar con diseño.
internal val DarkColors = darkColorScheme(
    primary = Color(0xFF9CCDED),
    onPrimary = Color(0xFF00344B),
    primaryContainer = Color(0xFF1E536F),
    onPrimaryContainer = Color(0xFFC6E7FF),
    secondary = Color(0xFFA3D2AA),
    onSecondary = Color(0xFF0B3818),
    secondaryContainer = Color(0xFF254F31),
    onSecondaryContainer = Color(0xFFBEEEC5),
    tertiary = Color(0xFFD4BEE8),
    onTertiary = Color(0xFF392A4B),
    tertiaryContainer = Color(0xFF504062),
    onTertiaryContainer = Color(0xFFEFDBFF),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0F171A),
    onBackground = Color(0xFFE9F2F7),
    surface = Color(0xFF0F171A),
    onSurface = Color(0xFFE9F2F7),
    onSurfaceVariant = Color(0xFFC1C7CE),
    outline = Color(0xFF8B9BA3),
    outlineVariant = Color(0xFF41484D),
    surfaceContainerLowest = Color(0xFF0A1114),
    surfaceContainerLow = Color(0xFF172024),
    surfaceContainer = Color(0xFF1B2428),
    surfaceContainerHigh = Color(0xFF232E33),
    surfaceContainerHighest = Color(0xFF2C3539),
)
