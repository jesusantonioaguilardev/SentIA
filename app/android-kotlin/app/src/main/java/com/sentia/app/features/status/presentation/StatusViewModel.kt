package com.sentia.app.features.status.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sentia.app.core.config.AppConfig
import com.sentia.app.core.error.Failure
import com.sentia.app.core.error.Result
import com.sentia.app.features.status.domain.ServerStatus
import com.sentia.app.features.status.domain.StatusRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Resultado de la consulta al servidor. */
sealed interface ServerCheck {
    data object Loading : ServerCheck
    data class Ready(val status: ServerStatus) : ServerCheck
    data class Error(val failure: Failure) : ServerCheck
}

/** Estado de la pantalla de estado. */
data class StatusUiState(
    val environment: String,
    val check: ServerCheck = ServerCheck.Loading,
)

@HiltViewModel
class StatusViewModel @Inject constructor(
    config: AppConfig,
    private val repository: StatusRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(StatusUiState(environment = config.flavor.name.lowercase()))
    val state: StateFlow<StatusUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    /** Vuelve a consultar el servidor. */
    fun refresh() {
        _state.update { it.copy(check = ServerCheck.Loading) }
        viewModelScope.launch {
            val check = when (val result = repository.check()) {
                is Result.Ok -> ServerCheck.Ready(result.value)
                is Result.Err -> ServerCheck.Error(result.failure)
            }
            _state.update { it.copy(check = check) }
        }
    }
}
