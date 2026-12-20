package com.sentia.app.features.status

import com.sentia.api.apis.HealthApi
import com.sentia.api.models.HealthDto
import com.sentia.app.core.error.Failure
import com.sentia.app.core.error.Result
import com.sentia.app.core.network.NetworkModule
import com.sentia.app.features.status.data.ApiStatusRepository
import com.sentia.app.features.status.domain.ServerStatus
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class ApiStatusRepositoryTest {
    private val json = NetworkModule.provideJson()
    private val jsonType = "application/json".toMediaType()

    private fun repository(response: suspend () -> Response<HealthDto>) =
        ApiStatusRepository(
            api = object : HealthApi {
                override suspend fun healthCheck() = response()
            },
            json = json,
        )

    @Test
    fun `200 devuelve el estado del servidor`() = runTest {
        val dto = HealthDto(
            status = HealthDto.Status.OK,
            database = HealthDto.Database.UP,
            environment = HealthDto.Environment.DEV,
            version = "0.1.0",
        )
        val result = repository { Response.success(dto) }.check()
        assertEquals(Result.Ok(ServerStatus(databaseUp = true, environment = "dev", version = "0.1.0")), result)
    }

    @Test
    fun `503 con cuerpo indica base de datos caida`() = runTest {
        val body = """{"status":"degraded","database":"down","environment":"dev","version":"0.1.0"}"""
        val result = repository { Response.error(503, body.toResponseBody(jsonType)) }.check()
        assertEquals(Result.Ok(ServerStatus(databaseUp = false, environment = "dev", version = "0.1.0")), result)
    }

    @Test
    fun `otro error del servidor conserva el codigo de la API`() = runTest {
        val body = """{"error":{"code":"RATE_LIMITED","message":"x","traceId":"t"}}"""
        val result = repository { Response.error(429, body.toResponseBody(jsonType)) }.check()
        assertEquals(Result.Err(Failure.Server(statusCode = 429, code = "RATE_LIMITED")), result)
    }

    @Test
    fun `sin conexion devuelve Failure Network`() = runTest {
        val result = repository { throw IOException("sin red") }.check()
        assertEquals(Result.Err(Failure.Network), result)
    }
}
