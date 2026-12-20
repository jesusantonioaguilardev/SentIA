package com.sentia.app.features.safety.presentation

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.core.net.toUri
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sentia.app.R
import com.sentia.app.app.theme.Layout
import com.sentia.app.app.theme.Spacing
import com.sentia.app.features.safety.domain.SafetyLinks
import com.sentia.app.features.safety.domain.SafetyResource
import com.sentia.app.shared.components.SentiaButton
import com.sentia.app.shared.components.SentiaButtonVariant
import com.sentia.app.shared.components.SentiaCard
import com.sentia.app.shared.components.SentiaTopBar
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * "Ayuda inmediata" (docs/08). Zona protegida: accesible sin sesión, con
 * llamada a un toque y sin depender de la red. Los textos definitivos los
 * aprueba el responsable clínico [VALIDAR-CLÍNICO].
 */
@Composable
fun HelpScreen(onBack: () -> Unit, viewModel: HelpViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    HelpContent(state = state, onBack = onBack, onRetry = viewModel::load)
}

@Composable
internal fun HelpContent(state: HelpUiState, onBack: () -> Unit, onRetry: () -> Unit) {
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val dialFailed = stringResource(R.string.help_call_failed)
    val openFailed = stringResource(R.string.help_open_failed)
    val open: (Intent, String) -> Unit = { intent, failure ->
        if (!context.tryStart(intent)) scope.launch { snackbar.showSnackbar(failure) }
    }

    Scaffold(
        topBar = {
            SentiaTopBar(
                title = stringResource(R.string.help_title),
                navigationIcon = {
                    SentiaButton(
                        text = stringResource(R.string.help_back),
                        onClick = onBack,
                        variant = SentiaButtonVariant.GHOST,
                    )
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = Layout.maxContentWidth)
                    .fillMaxWidth()
                    .padding(Spacing.margin),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                when (val resources = state.resources) {
                    HelpResources.Loading -> CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
                    is HelpResources.Loaded -> {
                        // La invitación a llamar solo tiene sentido si hay servicios en pantalla.
                        Text(text = stringResource(R.string.help_intro), style = MaterialTheme.typography.bodyLarge)
                        if (resources.fromCache) {
                            Text(
                                text = stringResource(R.string.help_offline_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        resources.items.forEach { resource ->
                            ResourceCard(
                                resource = resource,
                                showClinicalApproval = state.showClinicalApproval,
                                onCall = { phone ->
                                    SafetyLinks.dialablePhoneOrNull(phone)?.let {
                                        open(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", it, null)), dialFailed)
                                    }
                                },
                                onOpenSource = { url ->
                                    SafetyLinks.httpsUrlOrNull(url)?.let {
                                        open(Intent(Intent.ACTION_VIEW, it.toUri()), openFailed)
                                    }
                                },
                            )
                        }
                    }
                    HelpResources.Unavailable -> Unavailable(onRetry)
                }
            }
        }
    }
}

/** Sin red y sin copia: se dice qué hacer, sin escribir ningún número. */
@Composable
private fun Unavailable(onRetry: () -> Unit) {
    SentiaCard {
        Text(
            text = stringResource(R.string.help_unavailable),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
        )
        SentiaButton(
            text = stringResource(R.string.help_retry),
            onClick = onRetry,
            variant = SentiaButtonVariant.SECONDARY,
            modifier = Modifier.padding(top = Spacing.md),
        )
    }
}

@Composable
private fun ResourceCard(
    resource: SafetyResource,
    showClinicalApproval: Boolean,
    onCall: (String) -> Unit,
    onOpenSource: (String) -> Unit,
) {
    SentiaCard(modifier = Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            Text(
                text = resource.name,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() },
            )
            resource.description?.let { Text(text = it, style = MaterialTheme.typography.bodyMedium) }
            resource.hours?.let {
                Text(text = stringResource(R.string.help_hours, it), style = MaterialTheme.typography.bodySmall)
            }
            resource.phone?.let { phone ->
                SentiaButton(
                    text = stringResource(R.string.help_call, formatPhone(phone)),
                    onClick = { onCall(phone) },
                    modifier = Modifier.fillMaxWidth().padding(top = Spacing.sm),
                )
            }
            Text(
                text = stringResource(R.string.help_verified, formatDate(resource.verifiedAt)),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Spacing.sm),
            )
            resource.verifiedSourceUrl?.let { url ->
                SentiaButton(
                    text = stringResource(R.string.help_open_source),
                    onClick = { onOpenSource(url) },
                    variant = SentiaButtonVariant.GHOST,
                )
            }
            if (showClinicalApproval && !resource.clinicallyApproved) {
                Text(
                    text = stringResource(R.string.help_pending_clinical),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

private fun Context.tryStart(intent: Intent): Boolean = try {
    startActivity(intent)
    true
} catch (e: ActivityNotFoundException) {
    false
}

/** 0000000000 → 000 000 0000 (ejemplo ficticio; solo para mostrar, se marca el original). */
internal fun formatPhone(digits: String): String =
    if (digits.length == 10) "${digits.take(3)} ${digits.substring(3, 6)} ${digits.substring(6)}" else digits

/** `2026-10-25` (o ISO con hora) → fecha media en español; si no se entiende, tal cual. */
internal fun formatDate(iso: String): String = runCatching {
    val date = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).apply { isLenient = false }.parse(iso.take(10))!!
    DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.forLanguageTag("es-MX")).format(date)
}.getOrDefault(iso)
