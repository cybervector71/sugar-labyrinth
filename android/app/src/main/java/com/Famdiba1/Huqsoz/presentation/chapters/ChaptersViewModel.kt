package com.Famdiba1.Huqsoz.presentation.chapters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Famdiba1.Huqsoz.core.config.GameConfig
import com.Famdiba1.Huqsoz.domain.model.ChapterSpec
import com.Famdiba1.Huqsoz.domain.repository.ProgressRepository
import com.Famdiba1.Huqsoz.domain.usecase.UnlockProgressUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BoardPill(
    val boardIndex: Int,
    val slot: Int,
    val expert: Boolean,
    val unlocked: Boolean,
    val stars: Int
)

data class ChapterRow(
    val nameRes: Int,
    val subtitleRes: Int,
    val line: Int,
    val unlocked: Boolean,
    val starsToUnlock: Int,
    val stars: Int,
    val maxStars: Int,
    val pills: List<BoardPill>
)

data class ChaptersUiState(
    val rows: List<ChapterRow> = emptyList(),
    val totalStars: Int = 0
)

class ChaptersViewModel(
    private val progressRepository: ProgressRepository,
    private val unlockProgress: UnlockProgressUseCase,
    private val chapters: List<ChapterSpec>
) : ViewModel() {

    private val _state = MutableStateFlow(ChaptersUiState())
    val state: StateFlow<ChaptersUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val snapshot = progressRepository.snapshot()
            val rows = chapters.map { chapter ->
                val first = chapter.index * GameConfig.SLOTS_PER_CHAPTER
                val pills = (0 until GameConfig.SLOTS_PER_CHAPTER).map { slot ->
                    BoardPill(
                        boardIndex = first + slot,
                        slot = slot,
                        expert = slot >= GameConfig.BOARDS_PER_CHAPTER,
                        unlocked = unlockProgress.boardUnlocked(chapter, slot, snapshot),
                        stars = snapshot.starsFor(first + slot)
                    )
                }
                ChapterRow(
                    nameRes = chapter.nameRes,
                    subtitleRes = chapter.subtitleRes,
                    line = chapter.index + 1,
                    unlocked = unlockProgress.chapterUnlocked(chapter, snapshot),
                    starsToUnlock = chapter.starsToUnlock,
                    stars = unlockProgress.chapterStars(chapter, snapshot),
                    maxStars = GameConfig.SLOTS_PER_CHAPTER * 3,
                    pills = pills
                )
            }
            _state.value = ChaptersUiState(rows = rows, totalStars = snapshot.totalStars)
        }
    }
}
