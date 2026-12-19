package com.sentia.app.features.chat

import com.sentia.app.core.error.Failure
import com.sentia.app.core.error.Result
import com.sentia.app.features.chat.data.PreviewChatRepository
import com.sentia.app.features.chat.domain.ChatMessage
import com.sentia.app.features.chat.domain.ChatRepository
import com.sentia.app.features.chat.domain.MessageRole
import com.sentia.app.features.chat.presentation.ChatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `el repositorio de vista previa no responde como asistente`() = runTest(dispatcher) {
        val repository = PreviewChatRepository()
        assertFalse(repository.isAssistantAvailable)

        repository.send("hola")
        repository.send("¿sigues ahí?")

        val messages = repository.messages.first()
        assertEquals(listOf("hola", "¿sigues ahí?"), messages.map { it.text })
        assertTrue(messages.all { it.role == MessageRole.USER })
    }

    @Test
    fun `enviar agrega el mensaje y limpia el borrador`() = runTest(dispatcher) {
        val viewModel = ChatViewModel(PreviewChatRepository())
        backgroundScope.launch { viewModel.state.collect {} }
        assertFalse(viewModel.state.value.isAssistantAvailable)

        viewModel.onDraftChange("  me siento cansado  ")
        viewModel.send()

        assertEquals("", viewModel.state.value.draft)
        assertEquals(listOf("me siento cansado"), viewModel.state.value.messages.map { it.text })
    }

    @Test
    fun `no envia mensajes vacios`() = runTest(dispatcher) {
        val viewModel = ChatViewModel(PreviewChatRepository())
        backgroundScope.launch { viewModel.state.collect {} }

        viewModel.onDraftChange("   ")
        assertFalse(viewModel.state.value.canSend)
        viewModel.send()

        assertTrue(viewModel.state.value.messages.isEmpty())
    }

    @Test
    fun `si falla el envio conserva el texto y muestra el error`() = runTest(dispatcher) {
        val failing = object : ChatRepository {
            override val isAssistantAvailable = true
            override val messages = MutableStateFlow(emptyList<ChatMessage>())
            override suspend fun send(text: String) = Result.Err(Failure.Network)
        }
        val viewModel = ChatViewModel(failing)
        backgroundScope.launch { viewModel.state.collect {} }

        viewModel.onDraftChange("hola")
        viewModel.send()

        assertEquals("hola", viewModel.state.value.draft)
        assertEquals(Failure.Network, viewModel.state.value.failure)
    }
}
