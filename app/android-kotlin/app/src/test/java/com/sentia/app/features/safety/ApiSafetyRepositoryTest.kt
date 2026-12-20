package com.sentia.app.features.safety

import com.sentia.api.apis.SafetyApi
import com.sentia.api.models.SafetyResourceDto
import com.sentia.app.core.error.Failure
import com.sentia.app.core.error.Result
import com.sentia.app.core.network.NetworkModule
import com.sentia.app.features.safety.data.ApiSafetyRepository
import com.sentia.app.features.safety.data.SafetyResourceCache
import com.sentia.app.features.safety.domain.SafetyResources
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class ApiSafetyRepositoryTest {
    private val json = NetworkModule.provideJson()

    // Datos de prueba ficticios: no son servicios reales.
    private val dto = SafetyResourceDto(
        name = "Servicio de prueba",
        verifiedSourceUrl = "https://example.invalid",
        verifiedAt = "2026-01-01",
        clinicalApproval = SafetyResourceDto.ClinicalApproval.APPROVED,
        phone = "0000000000",
    )

    private class MemoryCache(var stored: String? = null) : SafetyResourceCache {
        override suspend fun read() = stored
        override suspend fun write(json: String) {
            stored = json
        }
    }

    private fun repository(cache: SafetyResourceCache, call: suspend (String?) -> Response<List<SafetyResourceDto>>) =
        ApiSafetyRepository(
            api = object : SafetyApi {
                override suspend fun safetyResources(country: String?) = call(country)
            },
            cache = cache,
            json = json,
        )

    @Test
    fun `con red devuelve los recursos de MX y guarda la copia`() = runTest {
        val cache = MemoryCache()
        var country: String? = null
        val result = repository(cache) { country = it; Response.success(listOf(dto)) }.resources()

        assertEquals("MX", country)
        val value = (result as Result.Ok<SafetyResources>).value
        assertEquals(false, value.fromCache)
        assertEquals("Servicio de prueba", value.items.single().name)
        assertTrue(value.items.single().clinicallyApproved)
        assertTrue(cache.stored!!.contains("Servicio de prueba"))
    }

    @Test
    fun `sin red usa la ultima copia guardada`() = runTest {
        val cache = MemoryCache()
        repository(cache) { Response.success(listOf(dto)) }.resources()

        val result = repository(cache) { throw IOException("sin red") }.resources()
        val value = (result as Result.Ok<SafetyResources>).value
        assertTrue(value.fromCache)
        assertEquals("Servicio de prueba", value.items.single().name)
    }

    @Test
    fun `si el servidor tarda demasiado usa la copia`() = runTest {
        val cache = MemoryCache()
        repository(cache) { Response.success(listOf(dto)) }.resources()

        val result = repository(cache) { awaitCancellation() }.resources()
        assertTrue((result as Result.Ok<SafetyResources>).value.fromCache)
    }

    @Test
    fun `un error o una lista vacia del servidor no borran la copia`() = runTest {
        val cache = MemoryCache()
        repository(cache) { Response.success(listOf(dto)) }.resources()
        val saved = cache.stored

        repository(cache) { Response.success(emptyList()) }.resources()
        repository(cache) { Response.error(500, "{}".toResponseBody("application/json".toMediaType())) }.resources()
        assertEquals(saved, cache.stored)
    }

    @Test
    fun `sin red ni copia falla con Failure Network`() = runTest {
        val cache = MemoryCache()
        val result = repository(cache) { throw IOException("sin red") }.resources()
        assertEquals(Result.Err(Failure.Network), result)
        assertNull(cache.stored)
    }

    @Test
    fun `descarta enlaces que no son https y telefonos no marcables`() = runTest {
        val unsafe = dto.copy(verifiedSourceUrl = "javascript:alert(1)", phone = "000*000#")
        val result = repository(MemoryCache()) { Response.success(listOf(unsafe)) }.resources()

        val item = (result as Result.Ok<SafetyResources>).value.items.single()
        assertEquals("Servicio de prueba", item.name)
        assertNull(item.verifiedSourceUrl)
        assertNull(item.phone)
    }

    @Test
    fun `la copia guardada pasa por el mismo filtro`() = runTest {
        val cache = MemoryCache()
        repository(cache) { Response.success(listOf(dto.copy(verifiedSourceUrl = "http://example.invalid"))) }.resources()

        val result = repository(cache) { throw IOException("sin red") }.resources()
        val value = (result as Result.Ok<SafetyResources>).value
        assertTrue(value.fromCache)
        assertNull(value.items.single().verifiedSourceUrl)
    }

    @Test
    fun `una copia corrupta se trata como ausente`() = runTest {
        val result = repository(MemoryCache("no es json")) { throw IOException("sin red") }.resources()
        assertEquals(Result.Err(Failure.Network), result)
    }
}
