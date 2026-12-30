package com.Famdiba1.Huqsoz.data.repository

import com.Famdiba1.Huqsoz.data.local.FactoryPreferences
import com.Famdiba1.Huqsoz.domain.model.BoardOutcome
import com.Famdiba1.Huqsoz.domain.model.ProgressSnapshot
import com.Famdiba1.Huqsoz.domain.repository.ProgressRepository

class ProgressRepositoryImpl(
    private val preferences: FactoryPreferences
) : ProgressRepository {

    override fun snapshot(): ProgressSnapshot = ProgressSnapshot(
        bestScore = preferences.bestScore,
        starsPerBoard = preferences.stars(),
        boardsCleared = preferences.boardsCleared,
        cleanPours = preferences.cleanPours,
        contaminations = preferences.contaminations,
        purgesUsed = preferences.purgesUsed,
        bestCombo = preferences.bestCombo,
        expertCleared = preferences.expertCleared,
        blindShifts = preferences.blindShifts,
        lastBoardIndex = preferences.lastBoardIndex
    )

    override fun record(outcome: BoardOutcome) {
        if (outcome.score > preferences.bestScore) preferences.bestScore = outcome.score
        preferences.cleanPours = preferences.cleanPours + outcome.cleanPours
        preferences.contaminations = preferences.contaminations + outcome.contaminations
        preferences.purgesUsed = preferences.purgesUsed + outcome.purges
        if (outcome.bestCombo > preferences.bestCombo) preferences.bestCombo = outcome.bestCombo
        if (outcome.blindShift) preferences.blindShifts = preferences.blindShifts + 1
        preferences.lastBoardIndex = outcome.boardIndex
        if (!outcome.won) return
        val stars = preferences.stars().toMutableMap()
        val previous = stars[outcome.boardIndex] ?: 0
        if (previous == 0) {
            preferences.boardsCleared = preferences.boardsCleared + 1
            if (outcome.expert) preferences.expertCleared = preferences.expertCleared + 1
        }
        if (outcome.rating.earned > previous) {
            stars[outcome.boardIndex] = outcome.rating.earned
            preferences.writeStars(stars)
        }
    }

    override fun rememberBoard(boardIndex: Int) {
        preferences.lastBoardIndex = boardIndex
    }

    override fun clear() {
        preferences.wipeProgress()
    }
}
