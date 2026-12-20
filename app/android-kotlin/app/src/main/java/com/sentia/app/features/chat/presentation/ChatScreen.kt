package com.sentia.app.features.chat.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sentia.app.R
import com.sentia.app.app.theme.A11y
import com.sentia.app.app.theme.Layout
import com.sentia.app.app.theme.Radii
import com.sentia.app.app.theme.SentiaTheme
import com.sentia.app.app.theme.Spacing
import com.sentia.app.core.error.messageRes
import com.sentia.app.features.chat.domain.ChatMessage
import com.sentia.app.features.chat.domain.MessageRole
import com.sentia.app.shared.components.CrisisHelpButton

@Composable
fun ChatScreen(onHelp: () -> Unit, viewModel: ChatViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ChatContent(state = state, onDraftChange = viewModel::onDraftChange, onSend = viewModel::send, onHelp = onHelp)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChatContent(
    state: ChatUiState,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
    onHelp: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.chat_title)) },
                // Ayuda de crisis a un toque, siempre visible en el chat (docs/08).
                actions = { CrisisHelpButton(onClick = onHelp) },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(modifier = Modifier.widthIn(max = Layout.maxContentWidth).weight(1f)) {
                if (!state.isAssistantAvailable) PreviewBanner()
                Messages(messages = state.messages, modifier = Modifier.weight(1f))
                state.failure?.let {
                    Text(
                        text = stringResource(it.messageRes),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = Spacing.margin),
                    )
                }
                Composer(
                    draft = state.draft,
                    canSend = state.canSend,
                    onDraftChange = onDraftChange,
                    onSend = onSend,
                )
            }
        }
    }
}

@Composable
private fun PreviewBanner() {
    val colors = SentiaTheme.colors
    Text(
        text = stringResource(R.string.chat_preview_banner),
        style = MaterialTheme.typography.bodySmall,
        color = colors.onPrivacyContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.margin, vertical = Spacing.sm)
            .background(colors.privacyContainer, RoundedCornerShape(Radii.base))
            .padding(Spacing.md),
    )
}

@Composable
private fun Messages(messages: List<ChatMessage>, modifier: Modifier = Modifier) {
    if (messages.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.chat_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(Spacing.margin),
            )
        }
        return
    }
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) { listState.animateScrollToItem(messages.lastIndex) }
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = Spacing.margin, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        items(messages, key = { it.id }) { MessageBubble(it) }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val isUser = message.role == MessageRole.USER
    val author = stringResource(if (isUser) R.string.chat_author_user else R.string.chat_author_assistant)
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isUser) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Text(
            text = message.text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .widthIn(max = Layout.maxContentWidth * 0.8f)
                .background(
                    color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = RoundedCornerShape(Radii.md),
                )
                .padding(horizontal = Spacing.md, vertical = Spacing.sm)
                .semantics { contentDescription = "$author: ${message.text}" },
        )
    }
}

@Composable
private fun Composer(
    draft: String,
    canSend: Boolean,
    onDraftChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.margin, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        OutlinedTextField(
            value = draft,
            onValueChange = onDraftChange,
            placeholder = { Text(stringResource(R.string.chat_input_hint)) },
            shape = RoundedCornerShape(Radii.base),
            maxLines = 5,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Default,
            ),
            modifier = Modifier.weight(1f),
        )
        TextButton(
            onClick = onSend,
            enabled = canSend,
            modifier = Modifier.heightIn(min = A11y.minTouchTarget),
        ) {
            Text(stringResource(R.string.chat_send))
        }
    }
}
