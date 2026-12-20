package com.sentia.app.shared.layout

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import com.sentia.app.app.theme.Breakpoints
import com.sentia.app.app.theme.Layout
import com.sentia.app.app.theme.Spacing

/** Clase de tamaño de ventana de Material 3 en un eje. */
enum class SizeClass { COMPACT, MEDIUM, EXPANDED }

/**
 * Tamaño de ventana resuelto a clases y a las medidas de layout que le
 * corresponden. Las pantallas deciden con esto, nunca con dp fijos.
 */
@Immutable
data class WindowSize(
    val width: SizeClass,
    val height: SizeClass,
) {
    /** Margen lateral de la pantalla. */
    val margin: Dp
        get() = when (width) {
            SizeClass.COMPACT -> Spacing.margin
            SizeClass.MEDIUM -> Spacing.marginTablet
            SizeClass.EXPANDED -> Spacing.marginDesktop
        }

    /** Separación entre columnas y paneles. */
    val gutter: Dp
        get() = if (width == SizeClass.COMPACT) Spacing.gutter else Spacing.gutterTablet

    /**
     * Columnas de tarjetas. DESIGN.md usa rejillas de 4 / 8 / 12 columnas y
     * cada tarjeta ocupa 4: en la práctica, 1 / 2 / 3 tarjetas por fila.
     */
    val cardColumns: Int
        get() = when (width) {
            SizeClass.COMPACT -> 1
            SizeClass.MEDIUM -> 2
            SizeClass.EXPANDED -> 3
        }

    /** Lista y detalle caben lado a lado. */
    val showsTwoPanes: Boolean
        get() = width == SizeClass.EXPANDED

    /** Poco alto (teléfono en horizontal): reducir espacios verticales y evitar cabeceras altas. */
    val isShort: Boolean
        get() = height == SizeClass.COMPACT

    /** Ancho máximo de una columna de lectura (≈ 60 caracteres en cuerpo). */
    val maxContentWidth: Dp
        get() = Layout.maxContentWidth

    companion object {
        val Phone = WindowSize(SizeClass.COMPACT, SizeClass.MEDIUM)

        fun fromDp(width: Dp, height: Dp) = WindowSize(
            width = when {
                width < Breakpoints.mediumWidth -> SizeClass.COMPACT
                width < Breakpoints.expandedWidth -> SizeClass.MEDIUM
                else -> SizeClass.EXPANDED
            },
            height = when {
                height < Breakpoints.mediumHeight -> SizeClass.COMPACT
                height < Breakpoints.expandedHeight -> SizeClass.MEDIUM
                else -> SizeClass.EXPANDED
            },
        )
    }
}

// Sin proveedor se asume teléfono vertical: el caso más restrictivo en ancho.
private val LocalWindowSize = staticCompositionLocalOf { WindowSize.Phone }

/** Tamaño de ventana actual, provisto por [ProvideWindowSize]. */
val currentWindowSize: WindowSize
    @Composable
    @ReadOnlyComposable
    get() = LocalWindowSize.current

/**
 * Mide el espacio disponible en la raíz y publica su [WindowSize]. Va una
 * sola vez, en la raíz de la app (y en las previews). Se recalcula al rotar,
 * plegar/desplegar o entrar en pantalla dividida.
 */
@Composable
fun ProvideWindowSize(content: @Composable () -> Unit) {
    BoxWithConstraints {
        CompositionLocalProvider(LocalWindowSize provides WindowSize.fromDp(maxWidth, maxHeight)) {
            content()
        }
    }
}
