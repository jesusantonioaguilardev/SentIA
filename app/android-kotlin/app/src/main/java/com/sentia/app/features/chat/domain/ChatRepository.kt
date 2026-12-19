package com.sentia.app.features.chat.domain

import com.sentia.app.core.error.Result
import kotlinx.coroutines.flow.Flow

enum class MessageRole { USER, ASSISTANT }

/** Mensaje de la conversación. */
data class ChatMessage(
    val id: String,
    val text: String,
    val role: MessageRole,
    val sentAtMillis: Long,
)

/** Conversación con el asistente a través del backend (`POST /v1/chat`, #44). */
interface ChatRepository {
    /**
     * `false` mientras el asistente no esté disponible (p. ej., sin endpoint
     * todavía). La UI lo dice claramente en vez de fingir respuestas.
     */
    val isAssistantAvailable: Boolean

    /** Mensajes de la conversación actual, en orden. */
    val messages: Flow<List<ChatMessage>>

    /** Envía un mensaje del usuario. */
    suspend fun send(text: String): Result<Unit>
}
