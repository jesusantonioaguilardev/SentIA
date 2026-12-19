package com.sentia.app.shared.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.sentia.app.app.theme.Borders
import com.sentia.app.app.theme.SentiaShapes
import com.sentia.app.app.theme.SentiaTheme
import com.sentia.app.app.theme.Sizes

enum class SentiaChipTone {
    /** Salvia: estados de calma. */
    CALM,

    /** Lavanda: estados de atención plena / reflexión. */
    MINDFUL,
}

/**
 * Chip píldora de ánimo o categoría (DESIGN.md §Chips). La selección se
 * marca con color **y** con una marca de verificación (no solo color, docs/04).
 */
@Composable
fun SentiaChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: SentiaChipTone = SentiaChipTone.CALM,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    val extra = SentiaTheme.colors
    val (selectedContainer, selectedContent) = when (tone) {
        SentiaChipTone.CALM -> extra.calmContainer to extra.onCalmContainer
        SentiaChipTone.MINDFUL -> extra.privacyContainer to extra.onPrivacyContainer
    }
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        leadingIcon = if (selected) {
            { CheckMark(color = selectedContent) }
        } else {
            null
        },
        shape = SentiaShapes.pill,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = scheme.surfaceContainerLowest,
            labelColor = scheme.onSurfaceVariant,
            selectedContainerColor = selectedContainer,
            selectedLabelColor = selectedContent,
            selectedLeadingIconColor = selectedContent,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = extra.hairline,
            selectedBorderColor = selectedContainer,
            borderWidth = Borders.hairline,
            selectedBorderWidth = Borders.hairline,
        ),
    )
}

/** Marca dibujada: evita depender de la librería de íconos (dependencia nueva). */
@Composable
private fun CheckMark(color: Color) {
    Canvas(Modifier.size(Sizes.chipCheck)) {
        val path = Path().apply {
            moveTo(size.width * 0.15f, size.height * 0.55f)
            lineTo(size.width * 0.42f, size.height * 0.8f)
            lineTo(size.width * 0.88f, size.height * 0.25f)
        }
        drawPath(path, color, style = Stroke(width = Borders.focus.toPx(), cap = StrokeCap.Round))
    }
}
