package com.sentia.app.shared.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sentia.app.app.theme.A11y
import com.sentia.app.app.theme.Elevation
import com.sentia.app.app.theme.Insets
import com.sentia.app.app.theme.SentiaShapes

enum class SentiaButtonVariant {
    /** Acción principal de la pantalla (una por pantalla). */
    PRIMARY,

    /** Acción alternativa con relleno suave. */
    SECONDARY,

    /** Acción discreta, sin relleno. */
    GHOST,
}

/** Botón píldora del sistema "Serena & Calma" (DESIGN.md §Buttons). */
@Composable
fun SentiaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: SentiaButtonVariant = SentiaButtonVariant.PRIMARY,
    enabled: Boolean = true,
) {
    val sized = modifier.heightIn(min = A11y.minTouchTarget)
    val padding = PaddingValues(horizontal = Insets.buttonHorizontal, vertical = Insets.buttonVertical)
    val label: @Composable () -> Unit = { Text(text = text, style = MaterialTheme.typography.labelLarge) }
    val colors = MaterialTheme.colorScheme

    when (variant) {
        SentiaButtonVariant.PRIMARY -> Button(
            onClick = onClick,
            modifier = sized,
            enabled = enabled,
            shape = SentiaShapes.pill,
            contentPadding = padding,
            elevation = ButtonDefaults.buttonElevation(defaultElevation = Elevation.level0),
            colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
        ) { label() }

        SentiaButtonVariant.SECONDARY -> Button(
            onClick = onClick,
            modifier = sized,
            enabled = enabled,
            shape = SentiaShapes.pill,
            contentPadding = padding,
            elevation = ButtonDefaults.buttonElevation(defaultElevation = Elevation.level0),
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.surfaceContainerHigh,
                contentColor = colors.primary,
            ),
        ) { label() }

        SentiaButtonVariant.GHOST -> TextButton(
            onClick = onClick,
            modifier = sized,
            enabled = enabled,
            shape = SentiaShapes.pill,
            contentPadding = padding,
            colors = ButtonDefaults.textButtonColors(contentColor = colors.onSurfaceVariant),
        ) { label() }
    }
}
