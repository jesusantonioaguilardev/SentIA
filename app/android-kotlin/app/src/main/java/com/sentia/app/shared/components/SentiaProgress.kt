package com.sentia.app.shared.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import com.sentia.app.app.theme.Sizes

/**
 * Progreso con avance conocido (p. ej. pregunta 3 de 8). [progress] va de 0 a 1.
 * Siempre en azul tranquilo: el progreso nunca se pinta como alarma.
 */
@Composable
fun SentiaProgressBar(
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    LinearProgressIndicator(
        progress = progress,
        modifier = modifier.fillMaxWidth().height(Sizes.progressStroke),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        strokeCap = StrokeCap.Round,
        gapSize = Sizes.progressStroke,
        drawStopIndicator = {},
    )
}

/** Espera sin avance conocido. */
@Composable
fun SentiaLoading(modifier: Modifier = Modifier) {
    CircularProgressIndicator(
        modifier = modifier,
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        strokeWidth = Sizes.progressStroke,
        strokeCap = StrokeCap.Round,
    )
}
