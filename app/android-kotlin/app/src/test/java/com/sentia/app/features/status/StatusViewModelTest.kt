package com.sentia.app.features.status

import com.sentia.app.core.config.AppConfig
import com.sentia.app.core.config.Flavor
import com.sentia.app.core.error.Failure
import com.sentia.app.core.error.Result
import com.sentia.app.features.status.domain.ServerStatus
import com.sentia.app.features.status.domain.StatusRepository
import com.sentia.app.features.status.presentation.ServerCheck
import com.sentia.app.features.status.presentation.StatusViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StatusViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val config = AppConfig(flavor = Flavor.DEV, apiBaseUrl = "http://localhost", appVersion = "0.1.0")
    private val status = ServerStatus(databaseUp = true, environment = "dev", version = "0.1.0")

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private class FakeRepository(var next: Result<ServerStatus>) : StatusRepository {
        override suspend fun check() = next
    }

    @Test
    fun `empieza cargando y muestra el estado`() = runTest(dispatcher) {
        val viewModel = StatusViewModel(config, FakeRepository(Result.Ok(status)))
        assertEquals(ServerCheck.Loading, viewModel.state.value.check)
        assertEquals("dev", viewModel.state.value.environment)

        advanceUntilIdle()
        assertEquals(ServerCheck.Ready(status), viewModel.state.value.check)
    }

    @Test
    fun `refresh tras un error vuelve a consultar`() = runTest(dispatcher) {
        val repository = FakeRepository(Result.Err(Failure.Network))
        val viewModel = StatusViewModel(config, repository)
        advanceUntilIdle()
        assertEquals(ServerCheck.Error(Failure.Network), viewModel.state.value.check)

        repository.next = Result.Ok(status)
        viewModel.refresh()
        advanceUntilIdle()
        assertEquals(ServerCheck.Ready(status), viewModel.state.value.check)
    }
}
