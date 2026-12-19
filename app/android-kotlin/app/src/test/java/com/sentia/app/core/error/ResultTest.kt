package com.sentia.app.core.error

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.IOException

class ResultTest {
    @Test
    fun `guard devuelve Ok con el valor`() = runTest {
        assertEquals(Result.Ok(42), Result.guard { 42 })
    }

    @Test
    fun `guard convierte IOException en Failure Network`() = runTest {
        assertEquals(Result.Err(Failure.Network), Result.guard { throw IOException("sin red") })
    }

    @Test
    fun `guard convierte otros errores en Failure Unexpected`() = runTest {
        assertEquals(Result.Err(Failure.Unexpected), Result.guard { error("boom") })
    }

    @Test
    fun `guard conserva un Failure lanzado`() = runTest {
        val failure = Failure.Server(statusCode = 409, code = "CONSENT_REQUIRED")
        assertEquals(Result.Err(failure), Result.guard { throw failure })
    }

    @Test
    fun `guard no atrapa la cancelacion`() {
        assertThrows(CancellationException::class.java) {
            kotlinx.coroutines.runBlocking { Result.guard { throw CancellationException() } }
        }
    }
}
