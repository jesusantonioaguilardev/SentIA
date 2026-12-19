package com.sentia.app.features.chat.data

import com.sentia.app.core.error.Result
import com.sentia.app.features.chat.domain.ChatMessage
import com.sentia.app.features.chat.domain.ChatRepository
import com.sentia.app.features.chat.domain.MessageRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject

/**
 * REPOSITORIO FALSO — solo para ver la pantalla mientras no exista
 * `POST /v1/chat` (#44).
 *
 * - **No** genera ni simula respuestas del asistente: solo muestra lo que
 *   escribe el usuario.
 * - No envía nada a ningún servidor y no guarda nada en disco: los mensajes
 *   viven en memoria y se pierden al cerrar la app.
 *
 * TODO(etapa-2): reemplazar por el repositorio sobre el cliente generado
 * cuando exista el endpoint (#44) y borrar esta clase.
 */
class PreviewChatRepository @Inject constructor() : ChatRepository {
    override val isAssistantAvailable: Boolean = false

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    override val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    override suspend fun send(text: String): Result<Unit> {
        val message = ChatMessage(
            id = UUID.randomUUID().toString(),
            text = text,
            role = MessageRole.USER,
            sentAtMillis = System.currentTimeMillis(),
        )
        _messages.update { it + message }
        return Result.Ok(Unit)
    }
}
