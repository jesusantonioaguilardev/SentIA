package com.sentia.app.shared.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.sentia.app.app.theme.SentiaShapes
import com.sentia.app.app.theme.SentiaTheme
import com.sentia.app.app.theme.Spacing

/**
 * Aviso discreto de que el contenido viene de una IA (docs/07, docs/08).
 * Recibe el texto: la redacción del aviso es texto legal y no vive aquí
 * [VALIDAR-LEGAL]. Tono lavanda de privacidad, nunca rojo.
 */
@Composable
fun AiNotice(
    text: String,
    modifier: Modifier = Modifier,
) {
    val colors = SentiaTheme.colors
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = colors.onPrivacyContainer,
        modifier = modifier
            .fillMaxWidth()
            .background(colors.privacyContainer, SentiaShapes.notice)
            .padding(Spacing.md),
    )
}
