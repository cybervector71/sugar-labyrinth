package com.Famdiba1.Huqsoz.domain.model

data class ChapterSpec(
    val index: Int,
    val nameRes: Int,
    val subtitleRes: Int,
    val cols: Int,
    val rows: Int,
    val flavours: List<Flavour>,
    val minTanks: Int,
    val maxTanks: Int,
    val maxQuota: Int,
    val conveyors: Int,
    val tees: Int,
    val slack: Int,
    val pressureMax: Int,
    val starsToUnlock: Int
)

data class BoardSpec(
    val boardIndex: Int,
    val chapter: ChapterSpec,
    val boardInChapter: Int,
    val expert: Boolean
)

data class GameSettings(
    val colourblindPatterns: Boolean = false,
    val dryRunPreview: Boolean = true,
    val expertBudget: Boolean = false
)

data class ProgressSnapshot(
    val bestScore: Int,
    val starsPerBoard: Map<Int, Int>,
    val boardsCleared: Int,
    val cleanPours: Int,
    val contaminations: Int,
    val purgesUsed: Int,
    val bestCombo: Int,
    val expertCleared: Int,
    val blindShifts: Int,
    val lastBoardIndex: Int
) {
    val totalStars: Int
        get() = starsPerBoard.values.sum()

    fun starsFor(boardIndex: Int): Int = starsPerBoard[boardIndex] ?: 0

    fun cleared(boardIndex: Int): Boolean = starsFor(boardIndex) > 0
}
