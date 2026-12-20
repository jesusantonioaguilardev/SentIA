package com.sentia.app.shared.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.sentia.app.app.theme.Borders
import com.sentia.app.app.theme.Elevation
import com.sentia.app.app.theme.Insets
import com.sentia.app.app.theme.SentiaShapes
import com.sentia.app.app.theme.SentiaTheme

enum class SentiaCardTone {
    /** Superficie blanca flotante. */
    DEFAULT,

    /** Lavado salvia: ejercicios de calma y refuerzo positivo. */
    CALM,

    /** Lavado lavanda: reflexión y privacidad. */
    REFLECTIVE,
}

/** Tarjeta (DESIGN.md §Cards): superficie tonal, borde finísimo, sin sombra. */
@Composable
fun SentiaCard(
    modifier: Modifier = Modifier,
    tone: SentiaCardTone = SentiaCardTone.DEFAULT,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val (container, onContainer) = cardColors(tone)
    val border = BorderStroke(Borders.hairline, SentiaTheme.colors.hairline)
    val body: @Composable () -> Unit = { Column(Modifier.padding(Insets.card), content = content) }

    if (onClick != null) {
        Surface(
            onClick = onClick,
            modifier = modifier,
            shape = SentiaShapes.card,
            color = container,
            contentColor = onContainer,
            tonalElevation = Elevation.level1,
            border = border,
            content = body,
        )
    } else {
        Surface(
            modifier = modifier,
            shape = SentiaShapes.card,
            color = container,
            contentColor = onContainer,
            tonalElevation = Elevation.level1,
            border = border,
            content = body,
        )
    }
}

@Composable
private fun cardColors(tone: SentiaCardTone): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    val extra = SentiaTheme.colors
    return when (tone) {
        SentiaCardTone.DEFAULT -> scheme.surfaceContainerLowest to scheme.onSurface
        SentiaCardTone.CALM -> extra.calmContainer to extra.onCalmContainer
        SentiaCardTone.REFLECTIVE -> extra.privacyContainer to extra.onPrivacyContainer
    }
}
