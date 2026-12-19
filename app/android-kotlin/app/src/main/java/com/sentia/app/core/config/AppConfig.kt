package com.sentia.app.core.config

/** Entorno con el que se compiló la app (flavor de Gradle). */
enum class Flavor { DEV, STAGING, PROD }

/** Configuración que depende del flavor. Sin secretos: solo datos públicos. */
data class AppConfig(
    val flavor: Flavor,
    val apiBaseUrl: String,
    val appVersion: String,
) {
    companion object {
        /** Traduce el nombre del flavor de Gradle (`dev`, `staging`, `prod`). */
        fun flavorFrom(name: String): Flavor =
            Flavor.entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
                ?: error("Flavor desconocido: $name")
    }
}
