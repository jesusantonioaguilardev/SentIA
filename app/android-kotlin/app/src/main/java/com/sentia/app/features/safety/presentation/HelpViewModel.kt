package com.sentia.app.features.safety.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentia.app.core.config.AppConfig
import com.sentia.app.core.config.Flavor
import com.sentia.app.core.error.Result
import com.sentia.app.features.safety.domain.SafetyResource
import com.sentia.app.features.safety.domain.SafetyRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Estado de la lista de recursos de ayuda. */
sealed interface HelpResources {
    data object Loading : HelpResources
    data class Loaded(val items: List<SafetyResource>, val fromCache: Boolean) : HelpResources

    /** Sin red y sin copia guardada: la pantalla indica qué hacer sin números. */
    data object Unavailable : HelpResources
}

data class HelpUiState(
    val resources: HelpResources = HelpResources.Loading,
    /** Marca de "pendiente de validación clínica", solo fuera de producción. */
    val showClinicalApproval: Boolean = false,
)

@HiltViewModel
class HelpViewModel @Inject constructor(
    config: AppConfig,
    private val repository: SafetyRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(HelpUiState(showClinicalApproval = config.flavor != Flavor.PROD))
    val state: StateFlow<HelpUiState> = _state.asStateFlow()

    init {
        load()
    }

    /** Vuelve a pedir los recursos (p. ej., al recuperar la conexión). */
    fun load() {
        // Si ya hay una lista visible, se conserva mientras se reintenta.
        if (_state.value.resources !is HelpResources.Loaded) {
            _state.update { it.copy(resources = HelpResources.Loading) }
        }
        viewModelScope.launch {
            val resources = when (val result = repository.resources()) {
                is Result.Ok -> HelpResources.Loaded(result.value.items, result.value.fromCache)
                is Result.Err -> HelpResources.Unavailable
            }
            _state.update { it.copy(resources = resources) }
        }
    }
}
