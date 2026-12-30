package com.Famdiba1.Huqsoz.presentation.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Famdiba1.Huqsoz.domain.model.ProgressSnapshot
import com.Famdiba1.Huqsoz.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class StatsUiState(
    val snapshot: ProgressSnapshot = ProgressSnapshot(
        bestScore = 0,
        starsPerBoard = emptyMap(),
        boardsCleared = 0,
        cleanPours = 0,
        contaminations = 0,
        purgesUsed = 0,
        bestCombo = 0,
        expertCleared = 0,
        blindShifts = 0,
        lastBoardIndex = 0
    ),
    val loaded: Boolean = false
)

class StatsViewModel(
    private val progressRepository: ProgressRepository
) : ViewModel() {

    private val _state = MutableStateFlow(StatsUiState())
    val state: StateFlow<StatsUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.value = StatsUiState(snapshot = progressRepository.snapshot(), loaded = true)
        }
    }
}
