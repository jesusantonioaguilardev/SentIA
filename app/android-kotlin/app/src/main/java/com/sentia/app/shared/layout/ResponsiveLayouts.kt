package com.sentia.app.shared.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Elige contenido por clase de ancho. [medium] y [expanded] caen al tamaño
 * anterior si no se dan, así una pantalla puede empezar solo con [compact].
 */
@Composable
fun ResponsiveLayout(
    compact: @Composable () -> Unit,
    medium: (@Composable () -> Unit)? = null,
    expanded: (@Composable () -> Unit)? = null,
) {
    when (currentWindowSize.width) {
        SizeClass.COMPACT -> compact()
        SizeClass.MEDIUM -> (medium ?: compact)()
        SizeClass.EXPANDED -> (expanded ?: medium ?: compact)()
    }
}

/**
 * Columna de lectura centrada: margen lateral según la clase de ancho y ancho
 * máximo legible en tablet. No mide alturas: el contenido crece con el texto
 * del sistema. Los insets (barras, teclado) los pone el `Scaffold` o la pantalla.
 */
@Composable
fun ConstrainedContent(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val window = currentWindowSize
    Box(
        modifier = modifier.fillMaxWidth().padding(horizontal = window.margin),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(Modifier.widthIn(max = window.maxContentWidth).fillMaxWidth()) { content() }
    }
}

/**
 * Rejilla de tarjetas: 1, 2 o 3 por fila según la clase de ancho. Las filas
 * crecen con su contenido (sin alturas fijas). Para listas largas usar
 * `LazyVerticalGrid` con `GridCells.Fixed(currentWindowSize.cardColumns)`.
 */
@Composable
fun ResponsiveGrid(
    itemCount: Int,
    modifier: Modifier = Modifier,
    item: @Composable (index: Int) -> Unit,
) {
    val window = currentWindowSize
    val columns = window.cardColumns
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(window.gutter)) {
        for (rowStart in 0 until itemCount step columns) {
            Row(horizontalArrangement = Arrangement.spacedBy(window.gutter)) {
                for (index in rowStart until rowStart + columns) {
                    Box(Modifier.weight(1f)) { if (index < itemCount) item(index) }
                }
            }
        }
    }
}

/**
 * Lista + detalle. En Expanded van lado a lado (la lista con 1 parte del
 * ancho, el detalle con 2). En Compact y Medium se muestra uno a la vez:
 * el detalle si [showDetail], si no la lista; la navegación atrás es de la pantalla.
 */
@Composable
fun ListDetailLayout(
    showDetail: Boolean,
    list: @Composable () -> Unit,
    detail: @Composable () -> Unit,
    modifier: Modifier = Modifier,
) {
    val window = currentWindowSize
    if (window.showsTwoPanes) {
        Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(window.gutter)) {
            Box(Modifier.weight(LIST_PANE_WEIGHT).fillMaxHeight()) { list() }
            Box(Modifier.weight(DETAIL_PANE_WEIGHT).fillMaxHeight()) { detail() }
        }
    } else {
        Box(modifier = modifier.fillMaxWidth()) { if (showDetail) detail() else list() }
    }
}

private const val LIST_PANE_WEIGHT = 1f
private const val DETAIL_PANE_WEIGHT = 2f
