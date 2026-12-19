package com.sentia.app.core.error

import androidx.annotation.StringRes
import com.sentia.app.R

/** Mensaje amable y localizado para mostrar un [Failure] en la UI. */
@get:StringRes
val Failure.messageRes: Int
    get() = when (this) {
        Failure.Network -> R.string.error_network
        is Failure.Server -> R.string.error_server
        Failure.Unexpected -> R.string.error_unexpected
    }
