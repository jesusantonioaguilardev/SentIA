package com.sentia.app.features.safety.data

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/**
 * Última respuesta de `GET /v1/safety/resources`, guardada tal cual para que la
 * ayuda funcione sin conexión. Son datos públicos (servicios de ayuda), sin
 * datos personales; nunca se escribe aquí nada que no venga del servidor.
 */
interface SafetyResourceCache {
    suspend fun read(): String?
    suspend fun write(json: String)
}

class FileSafetyResourceCache @Inject constructor(
    @ApplicationContext private val context: Context,
) : SafetyResourceCache {
    private val file: File get() = File(context.filesDir, "safety_resources.json")

    override suspend fun read(): String? = withContext(Dispatchers.IO) {
        runCatching { file.takeIf { it.exists() }?.readText() }.getOrNull()
    }

    override suspend fun write(json: String) = withContext(Dispatchers.IO) {
        // Escritura atómica: un archivo a medias dejaría la ayuda sin copia.
        val tmp = File(context.filesDir, "safety_resources.json.tmp")
        tmp.writeText(json)
        if (!tmp.renameTo(file)) {
            file.delete()
            tmp.renameTo(file)
        }
        Unit
    }
}
