package com.sentia.app.app.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

// Escala tipográfica de docs/design/DESIGN.md (variantes móviles).
// TODO(etapa-1): fuente Plus Jakarta Sans; empaquetarla o usar fuentes
// descargables requiere aprobar el recurso/dependencia. Hoy: fuente del sistema.
// Es el único lugar donde se elige la fuente: cambiarla aquí cambia toda la app.
private val Family = FontFamily.Default

private fun style(size: Int, weight: Int, lineHeight: Int, letterSpacing: Double) = TextStyle(
    fontFamily = Family,
    fontSize = size.sp,
    fontWeight = FontWeight(weight),
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.em,
)

internal val SentiaTypography = Typography(
    displaySmall = style(30, 600, 38, -0.015),
    headlineLarge = style(24, 600, 32, -0.01),
    headlineMedium = style(20, 600, 28, -0.01),
    headlineSmall = style(17, 600, 24, 0.0),
    titleLarge = style(20, 600, 28, -0.01),
    titleMedium = style(17, 600, 24, 0.0),
    bodyLarge = style(18, 400, 28, 0.0),
    bodyMedium = style(15, 400, 24, 0.0),
    bodySmall = style(13, 400, 20, 0.01),
    labelLarge = style(15, 500, 20, 0.01),
    labelMedium = style(13, 500, 18, 0.02),
    labelSmall = style(11, 600, 14, 0.04),
)
