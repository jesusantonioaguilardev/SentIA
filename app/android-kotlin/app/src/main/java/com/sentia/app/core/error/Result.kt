package com.sentia.app.core.error

import kotlin.coroutines.cancellation.CancellationException

/**
 * Resultado de una operación que puede fallar. Los repositorios devuelven
 * `Result` en vez de lanzar excepciones (docs/04).
 */
sealed interface Result<out T> {
    data class Ok<out T>(val value: T) : Result<T>
    data class Err(val failure: Failure) : Result<Nothing>

    companion object {
        /** Ejecuta [action] y convierte cualquier excepción en [Err]. */
        suspend fun <T> guard(action: suspend () -> T): Result<T> = try {
            Ok(action())
        } catch (e: CancellationException) {
            // La cancelación de corrutinas no es un fallo de dominio.
            throw e
        } catch (e: Throwable) {
            Err(Failure.from(e))
        }
    }
}
