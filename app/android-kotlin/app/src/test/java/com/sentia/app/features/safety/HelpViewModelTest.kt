package com.sentia.app.features.safety

import com.sentia.app.core.config.AppConfig
import com.sentia.app.core.config.Flavor
import com.sentia.app.core.error.Failure
import com.sentia.app.core.error.Result
import com.sentia.app.features.safety.domain.SafetyRepository
import com.sentia.app.features.safety.domain.SafetyResource
import com.sentia.app.features.safety.domain.SafetyResources
import com.sentia.app.features.safety.presentation.HelpResources
import com.sentia.app.features.safety.presentation.HelpViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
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
class HelpViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    // Datos de prueba ficticios: no son servicios reales.
    private val resource = SafetyResource(
        name = "Servicio de prueba",
        description = null,
        phone = "0000000000",
        hours = null,
        verifiedSourceUrl = "https://example.invalid",
        verifiedAt = "2026-01-01",
        clinicallyApproved = false,
    )

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private class FakeRepository(var next: Result<SafetyResources>) : SafetyRepository {
        var calls = 0
        override suspend fun resources(): Result<SafetyResources> {
            calls++
            return next
        }
    }

    private fun config(flavor: Flavor) = AppConfig(flavor = flavor, apiBaseUrl = "http://localhost", appVersion = "0.1.0")

    @Test
    fun `carga los recursos del servidor`() = runTest(dispatcher) {
        val viewModel = HelpViewModel(config(Flavor.DEV), FakeRepository(Result.Ok(SafetyResources(listOf(resource), fromCache = false))))
        assertEquals(HelpResources.Loading, viewModel.state.value.resources)

        advanceUntilIdle()
        assertEquals(HelpResources.Loaded(listOf(resource), fromCache = false), viewModel.state.value.resources)
    }

    @Test
    fun `sin red muestra la copia guardada marcada como tal`() = runTest(dispatcher) {
        val viewModel = HelpViewModel(config(Flavor.DEV), FakeRepository(Result.Ok(SafetyResources(listOf(resource), fromCache = true))))
        advanceUntilIdle()

        val loaded = viewModel.state.value.resources as HelpResources.Loaded
        assertTrue(loaded.fromCache)
    }

    @Test
    fun `sin red ni copia queda en Unavailable y reintentar vuelve a pedir`() = runTest(dispatcher) {
        val repository = FakeRepository(Result.Err(Failure.Network))
        val viewModel = HelpViewModel(config(Flavor.DEV), repository)
        advanceUntilIdle()
        assertEquals(HelpResources.Unavailable, viewModel.state.value.resources)

        repository.next = Result.Ok(SafetyResources(listOf(resource), fromCache = false))
        viewModel.load()
        advanceUntilIdle()
        assertEquals(2, repository.calls)
        assertEquals(HelpResources.Loaded(listOf(resource), fromCache = false), viewModel.state.value.resources)
    }

    @Test
    fun `reintentar con una lista visible no la oculta`() = runTest(dispatcher) {
        val repository = FakeRepository(Result.Ok(SafetyResources(listOf(resource), fromCache = true)))
        val viewModel = HelpViewModel(config(Flavor.DEV), repository)
        advanceUntilIdle()

        viewModel.load()
        // Antes de que responda el repositorio, la lista sigue en pantalla.
        assertTrue(viewModel.state.value.resources is HelpResources.Loaded)
    }

    @Test
    fun `la marca de validacion clinica solo se muestra fuera de produccion`() = runTest(dispatcher) {
        val ok = Result.Ok(SafetyResources(listOf(resource), fromCache = false))
        assertTrue(HelpViewModel(config(Flavor.DEV), FakeRepository(ok)).state.value.showClinicalApproval)
        assertTrue(HelpViewModel(config(Flavor.STAGING), FakeRepository(ok)).state.value.showClinicalApproval)
        assertFalse(HelpViewModel(config(Flavor.PROD), FakeRepository(ok)).state.value.showClinicalApproval)
    }
}
