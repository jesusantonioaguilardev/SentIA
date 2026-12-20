package com.sentia.app.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.sentia.app.app.theme.Insets
import com.sentia.app.app.theme.SentiaShapes
import com.sentia.app.app.theme.Sizes

/**
 * Burbuja de chat. [authorLabel] se anuncia al lector de pantalla para que
 * quede claro quién habla (la persona o el asistente de IA).
 */
@Composable
fun MessageBubble(
    text: String,
    fromUser: Boolean,
    authorLabel: String,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = if (fromUser) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = maxWidth * Sizes.BUBBLE_MAX_WIDTH_FRACTION)
                .background(
                    color = if (fromUser) colors.primary else colors.surfaceContainerHigh,
                    shape = SentiaShapes.bubble,
                )
                .padding(horizontal = Insets.bubbleHorizontal, vertical = Insets.bubbleVertical)
                .semantics(mergeDescendants = true) { contentDescription = "$authorLabel: $text" },
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = if (fromUser) colors.onPrimary else colors.onSurface,
            )
        }
    }
}
