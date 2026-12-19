package com.sentia.app.core.error

import java.io.IOException

/**
 * Error de dominio. La UI lo traduce a un mensaje amable y localizado;
 * nunca muestra detalles técnicos al usuario.
 */
sealed class Failure : Exception() {
    /** Sin conexión o tiempo de espera agotado. */
    data object Network : Failure()

    /** El servidor respondió con un error. [code] es `error.code` de la API (docs/05). */
    data class Server(val statusCode: Int? = null, val code: String? = null) : Failure()

    /** Cualquier otro error no previsto. */
    data object Unexpected : Failure()

    companion object {
        /** Convierte cualquier excepción de la capa de datos en un [Failure]. */
        fun from(error: Throwable): Failure = when (error) {
            is Failure -> error
            is IOException -> Network
            else -> Unexpected
        }
    }
}
