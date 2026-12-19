package com.sentia.app.features.auth.domain

import com.sentia.app.core.error.Result

/**
 * Cuenta y sesión contra el backend (docs/05). Al iniciar sesión o
 * registrarse, los tokens quedan guardados y la sesión de la app reacciona.
 *
 * Misma interfaz que la app Flutter (`features/auth/domain/auth_repository.dart`).
 * Sin implementación local: nada de contraseñas en el cliente.
 * TODO(etapa-1): implementación sobre el cliente generado (`AuthApi`) y
 * almacenamiento seguro de tokens (zona protegida: confirmar antes).
 */
interface AuthRepository {
    /** Crea la cuenta. [birthYear] es autodeclarado (solo +18, docs/12). */
    suspend fun register(email: String, password: String, birthYear: Int): Result<Unit>

    suspend fun login(email: String, password: String): Result<Unit>

    /** Pide el enlace de restablecimiento. Responde igual exista o no la cuenta. */
    suspend fun requestPasswordReset(email: String): Result<Unit>

    /** Cierra la sesión de este dispositivo. Borra los tokens aunque falle la red. */
    suspend fun logout()

    /** Cierra la sesión en todos los dispositivos. */
    suspend fun logoutAll(): Result<Unit>
}
