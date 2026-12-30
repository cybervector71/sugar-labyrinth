package com.Famdiba1.Huqsoz.presentation.gameover

import com.Famdiba1.Huqsoz.domain.model.BoardOutcome

data class GameOverUiState(
    val outcome: BoardOutcome? = null,
    val bestScore: Int = 0,
    val totalStars: Int = 0,
    val chapterNameRes: Int = 0
)
