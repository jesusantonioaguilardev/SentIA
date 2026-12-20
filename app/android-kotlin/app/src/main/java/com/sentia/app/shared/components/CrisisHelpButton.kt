package com.sentia.app.shared.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sentia.app.R
import com.sentia.app.app.theme.A11y

/**
 * Botón "Ayuda inmediata" (docs/08): visible en chat, voz y resultados, a un
 * toque de la pantalla de ayuda. Zona protegida. Usa rojo porque el rojo del
 * sistema de diseño queda reservado para crisis y errores.
 */
@Composable
fun CrisisHelpButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(onClick = onClick, modifier = modifier.heightIn(min = A11y.minTouchTarget)) {
        Text(
            text = stringResource(R.string.help_crisis_button),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.error,
        )
    }
}
