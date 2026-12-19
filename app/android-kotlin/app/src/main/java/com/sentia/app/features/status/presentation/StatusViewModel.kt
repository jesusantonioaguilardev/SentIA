package com.sentia.app.features.status.presentation

import androidx.lifecycle.ViewModel
import com.sentia.app.core.config.AppConfig
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** Estado de la pantalla de estado. */
data class StatusUiState(val environment: String)

@HiltViewModel
class StatusViewModel @Inject constructor(config: AppConfig) : ViewModel() {
    private val _state = MutableStateFlow(StatusUiState(environment = config.flavor.name.lowercase()))
    val state: StateFlow<StatusUiState> = _state.asStateFlow()
}
