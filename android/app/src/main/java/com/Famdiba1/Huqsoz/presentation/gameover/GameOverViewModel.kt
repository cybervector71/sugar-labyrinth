package com.Famdiba1.Huqsoz.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Famdiba1.Huqsoz.core.config.GameConfig
import com.Famdiba1.Huqsoz.data.local.OutcomeCache
import com.Famdiba1.Huqsoz.domain.model.ChapterSpec
import com.Famdiba1.Huqsoz.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameOverViewModel(
    private val outcomeCache: OutcomeCache,
    private val progressRepository: ProgressRepository,
    private val chapters: List<ChapterSpec>
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    fun load(outcomeId: Long) {
        viewModelScope.launch {
            val outcome = outcomeCache.get(outcomeId)
            val snapshot = progressRepository.snapshot()
            val chapterIndex = ((outcome?.boardIndex ?: 0) / GameConfig.SLOTS_PER_CHAPTER)
                .coerceIn(0, chapters.lastIndex)
            _state.update {
                it.copy(
                    outcome = outcome,
                    bestScore = snapshot.bestScore,
                    totalStars = snapshot.totalStars,
                    chapterNameRes = chapters[chapterIndex].nameRes
                )
            }
        }
    }
}
