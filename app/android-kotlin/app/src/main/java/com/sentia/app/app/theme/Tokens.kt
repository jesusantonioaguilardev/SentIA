package com.sentia.app.app.theme

import androidx.compose.ui.unit.dp

// Tokens de diseño del sistema "Serena & Calma" (docs/design/DESIGN.md).
// Los composables usan estos valores, no números mágicos.

object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 36.dp
    val xxl = 56.dp

    /** Margen lateral de pantalla en teléfono. */
    val margin = 20.dp

    /** Margen lateral en tablet. */
    val marginTablet = 32.dp

    /** Separación estándar entre componentes. */
    val gutter = 16.dp
}

/** Radios de esquina: lenguaje orgánico de píldoras y curvas amplias. */
object Radii {
    val sm = 8.dp

    /** Campos de texto y filas de lista. */
    val base = 16.dp

    /** Tarjetas. */
    val md = 24.dp

    /** Tarjetas destacadas, hojas inferiores y diálogos. */
    val lg = 32.dp
    val xl = 48.dp
}

/** Tamaños mínimos de accesibilidad (WCAG 2.1 AA, docs/04). */
object A11y {
    /** Área táctil mínima. */
    val minTouchTarget = 48.dp
}

/** Ancho máximo del contenido en tablet (docs/04 §Responsive). */
object Layout {
    val maxContentWidth = 720.dp
}
