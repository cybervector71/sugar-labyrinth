package com.Famdiba1.Huqsoz.presentation.menu

data class MenuUiState(
    val bestScore: Int = 0,
    val totalStars: Int = 0,
    val chapterNameRes: Int = 0,
    val boardIndex: Int = 0,
    val boardInChapter: Int = 0,
    val boardsPerChapter: Int = 6,
    val expertBoard: Boolean = false,
    val chapterProgress: Float = 0f,
    val chaptersUnlocked: Int = 1,
    val loaded: Boolean = false
)
