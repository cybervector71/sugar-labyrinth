package com.Famdiba1.Huqsoz.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.Famdiba1.Huqsoz.core.config.GameConfig
import com.Famdiba1.Huqsoz.domain.model.ChapterSpec
import com.Famdiba1.Huqsoz.domain.repository.ProgressRepository
import com.Famdiba1.Huqsoz.domain.usecase.UnlockProgressUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(
    private val progressRepository: ProgressRepository,
    private val unlockProgress: UnlockProgressUseCase,
    private val chapters: List<ChapterSpec>
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val snapshot = progressRepository.snapshot()
            val next = unlockProgress.nextBoard(chapters, snapshot)
            val chapterIndex = (next / GameConfig.SLOTS_PER_CHAPTER).coerceIn(0, chapters.lastIndex)
            val chapter = chapters[chapterIndex]
            val slot = next % GameConfig.SLOTS_PER_CHAPTER
            val cleared = (0 until GameConfig.BOARDS_PER_CHAPTER).count {
                snapshot.cleared(chapterIndex * GameConfig.SLOTS_PER_CHAPTER + it)
            }
            _state.update {
                it.copy(
                    bestScore = snapshot.bestScore,
                    totalStars = snapshot.totalStars,
                    chapterNameRes = chapter.nameRes,
                    boardIndex = next,
                    boardInChapter = slot,
                    boardsPerChapter = GameConfig.BOARDS_PER_CHAPTER,
                    expertBoard = slot >= GameConfig.BOARDS_PER_CHAPTER,
                    chapterProgress = cleared.toFloat() / GameConfig.BOARDS_PER_CHAPTER.toFloat(),
                    chaptersUnlocked = chapters.count { spec ->
                        unlockProgress.chapterUnlocked(spec, snapshot)
                    },
                    loaded = true
                )
            }
        }
    }
}
