package com.Famdiba1.Huqsoz.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Famdiba1.Huqsoz.domain.model.GameSettings
import com.Famdiba1.Huqsoz.domain.repository.ProgressRepository
import com.Famdiba1.Huqsoz.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val settings: GameSettings = GameSettings(),
    val confirmReset: Boolean = false,
    val resetDone: Boolean = false
)

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(settings = settingsRepository.settings()) }
        }
    }

    fun togglePatterns() {
        applyChange { current -> current.copy(colourblindPatterns = !current.colourblindPatterns) }
    }

    fun togglePreview() {
        applyChange { current -> current.copy(dryRunPreview = !current.dryRunPreview) }
    }

    fun toggleExpert() {
        applyChange { current -> current.copy(expertBudget = !current.expertBudget) }
    }

    fun askReset() {
        _state.update { it.copy(confirmReset = true) }
    }

    fun dismissReset() {
        _state.update { it.copy(confirmReset = false) }
    }

    fun confirmReset() {
        viewModelScope.launch {
            progressRepository.clear()
            _state.update { it.copy(confirmReset = false, resetDone = true) }
        }
    }

    private fun applyChange(change: (GameSettings) -> GameSettings) {
        viewModelScope.launch {
            val updated = change(_state.value.settings)
            settingsRepository.save(updated)
            _state.update { it.copy(settings = updated) }
        }
    }
}
