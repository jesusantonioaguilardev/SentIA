package com.sentia.app.features.chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentia.app.core.error.Failure
import com.sentia.app.core.error.Result
import com.sentia.app.features.chat.domain.ChatMessage
import com.sentia.app.features.chat.domain.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Estado de la pantalla de chat. */
data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val draft: String = "",
    val isAssistantAvailable: Boolean = false,
    val failure: Failure? = null,
) {
    val canSend: Boolean get() = draft.isNotBlank()
}

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ChatRepository,
) : ViewModel() {
    private val local = MutableStateFlow(ChatUiState(isAssistantAvailable = repository.isAssistantAvailable))

    val state: StateFlow<ChatUiState> = combine(local, repository.messages) { state, messages ->
        state.copy(messages = messages)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), local.value)

    fun onDraftChange(text: String) = local.update { it.copy(draft = text, failure = null) }

    fun send() {
        val text = local.value.draft.trim()
        if (text.isEmpty()) return
        local.update { it.copy(draft = "", failure = null) }
        viewModelScope.launch {
            val result = repository.send(text)
            if (result is Result.Err) {
                // Se devuelve el texto al campo para no perder lo escrito.
                local.update { it.copy(draft = text, failure = result.failure) }
            }
        }
    }
}
