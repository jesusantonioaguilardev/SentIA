package com.sentia.app.core.routing

/** Rutas de la app; los features navegan con estas constantes sin importar `app/`. */
object Routes {
    const val STATUS = "status"
    const val CHAT = "chat"

    /** Ayuda inmediata: accesible siempre, sin sesión ni conexión (docs/08). */
    const val HELP = "help"
}
