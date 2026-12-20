package com.sentia.app.app.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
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

    /** Margen lateral en pantallas anchas (tablet horizontal, escritorio). */
    val marginDesktop = 48.dp

    /** Separación estándar entre componentes. */
    val gutter = 16.dp

    /** Separación entre columnas y paneles a partir de tablet. */
    val gutterTablet = 24.dp
}

/**
 * Límites de las clases de tamaño de ventana de Material 3 (docs/04
 * §Responsive). Se comparan con el tamaño de la ventana, nunca del dispositivo.
 */
object Breakpoints {
    /** Ancho desde el que la ventana es Medium (plegable abierto, tablet vertical). */
    val mediumWidth = 600.dp

    /** Ancho desde el que la ventana es Expanded (tablet horizontal). */
    val expandedWidth = 840.dp

    /** Alto desde el que la ventana deja de ser Compact (bajo 480 dp: teléfono horizontal). */
    val mediumHeight = 480.dp
    val expandedHeight = 900.dp
}

/** Rellenos internos de componentes (DESIGN.md §Components). */
object Insets {
    /** Botones: 14 × 24 dp. */
    val buttonVertical = 14.dp
    val buttonHorizontal = Spacing.lg

    /** Chips: 8 × 16 dp. */
    val chipVertical = Spacing.sm
    val chipHorizontal = Spacing.md

    /** Tarjetas: 20 dp. */
    val card = Spacing.margin

    /** Burbujas de chat. */
    val bubbleVertical = Spacing.sm
    val bubbleHorizontal = Spacing.md
}

/** Radios de esquina: lenguaje orgánico de píldoras y curvas amplias. */
object Radii {
    val sm = 8.dp

    /** Campos de texto multilínea y filas de lista. */
    val base = 16.dp

    /** Bloques de reflexión (campo de texto largo). */
    val journal = 20.dp

    /** Tarjetas. */
    val md = 24.dp

    /** Tarjetas destacadas, hojas inferiores y diálogos. */
    val lg = 32.dp
    val xl = 48.dp
}

/** Formas compartidas; la píldora es la forma de todo lo interactivo. */
object SentiaShapes {
    val pill = CircleShape
    val field = RoundedCornerShape(Radii.journal)
    val card = RoundedCornerShape(Radii.md)
    val bubble = RoundedCornerShape(Radii.md)
    val notice = RoundedCornerShape(Radii.base)
    val sheet = RoundedCornerShape(topStart = Radii.lg, topEnd = Radii.lg)

    /** Formas de Material para los componentes que no envolvemos. */
    internal val material = Shapes(
        extraSmall = RoundedCornerShape(Radii.sm),
        small = RoundedCornerShape(Radii.base),
        medium = RoundedCornerShape(Radii.md),
        large = RoundedCornerShape(Radii.lg),
        extraLarge = RoundedCornerShape(Radii.xl),
    )
}

/** Bordes finos: la profundidad viene de capas tonales, no de líneas duras. */
object Borders {
    val hairline = 1.dp

    /** Anillo de foco de campos de texto. */
    val focus = 1.5.dp
}

/** Niveles de profundidad (DESIGN.md §Elevation & Depth). */
object Elevation {
    /** Lienzo. */
    val level0 = 0.dp

    /** Tarjetas: sin sombra; superficie blanca + borde fino. */
    val level1 = 0.dp

    /** Hojas y diálogos flotantes: sombra ambiental suave. */
    val level2 = 8.dp
}

/** Tamaños fijos de piezas de componentes. */
object Sizes {
    /** Contenedor de ícono en encabezados de tarjeta. */
    val iconContainer = 40.dp

    /** Marca de selección dentro de un chip. */
    val chipCheck = 14.dp

    /** Grosor de los indicadores de progreso. */
    val progressStroke = 4.dp

    /** Fracción máxima del ancho que ocupa una burbuja de chat. */
    const val BUBBLE_MAX_WIDTH_FRACTION = 0.8f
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
