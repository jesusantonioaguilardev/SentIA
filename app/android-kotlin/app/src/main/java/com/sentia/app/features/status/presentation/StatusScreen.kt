package com.sentia.app.features.status.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sentia.app.R
import com.sentia.app.app.theme.A11y
import com.sentia.app.app.theme.Layout
import com.sentia.app.app.theme.Spacing
import com.sentia.app.core.error.messageRes

@Composable
fun StatusScreen(onOpenChat: () -> Unit, viewModel: StatusViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    StatusContent(state = state, onRetry = viewModel::refresh, onOpenChat = onOpenChat)
}

@Composable
internal fun StatusContent(state: StatusUiState, onRetry: () -> Unit, onOpenChat: () -> Unit) {
    Scaffold { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.margin, vertical = Spacing.lg),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = Layout.maxContentWidth).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = stringResource(R.string.status_title),
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.status_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(R.string.status_environment, state.environment),
                    style = MaterialTheme.typography.labelLarge,
                )
                CheckResult(state.check)
                if (state.check !is ServerCheck.Loading) {
                    OutlinedButton(
                        onClick = onRetry,
                        modifier = Modifier.heightIn(min = A11y.minTouchTarget),
                    ) {
                        Text(stringResource(R.string.status_retry))
                    }
                }
                // Acceso temporal hasta que exista la navegación principal (Etapa 1).
                TextButton(
                    onClick = onOpenChat,
                    modifier = Modifier.heightIn(min = A11y.minTouchTarget),
                ) {
                    Text(stringResource(R.string.status_open_chat))
                }
            }
        }
    }
}

@Composable
private fun CheckResult(check: ServerCheck) {
    val message = when (check) {
        ServerCheck.Loading -> stringResource(R.string.status_checking)
        is ServerCheck.Ready -> stringResource(
            if (check.status.databaseUp) R.string.status_server_ok else R.string.status_server_degraded,
        )
        is ServerCheck.Error -> stringResource(check.failure.messageRes)
    }
    val color = when (check) {
        is ServerCheck.Error -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.onSurface
    }
    if (check is ServerCheck.Loading) CircularProgressIndicator()
    // El resultado se anuncia a lectores de pantalla al cambiar (docs/04 §Accesibilidad).
    Text(
        text = message,
        style = MaterialTheme.typography.bodyLarge,
        color = color,
        textAlign = TextAlign.Center,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
}
