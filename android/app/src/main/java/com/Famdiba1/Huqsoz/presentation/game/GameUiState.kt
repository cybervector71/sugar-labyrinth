package com.Famdiba1.Huqsoz.presentation.game

import com.Famdiba1.Huqsoz.domain.model.Board
import com.Famdiba1.Huqsoz.domain.model.FlowResult
import com.Famdiba1.Huqsoz.domain.model.GameSettings

enum class GamePhase { LOADING, IDLE, POURING, FINISHED }

data class GameUiState(
    val board: Board? = null,
    val flow: FlowResult = FlowResult(emptyList(), emptySet(), emptyMap()),
    val filled: Map<Int, Int> = emptyMap(),
    val marked: Set<Int> = emptySet(),
    val movesLeft: Int = 0,
    val pressure: Int = 0,
    val combo: Int = 1,
    val score: Int = 0,
    val phase: GamePhase = GamePhase.LOADING,
    val pourFraction: Float = 0f,
    val purgeEnabled: Boolean = false,
    val paused: Boolean = false,
    val chapterNameRes: Int = 0,
    val settings: GameSettings = GameSettings()
) {
    val unitsShipped: Int
        get() = filled.values.sum()

    val unitsRequired: Int
        get() = board?.totalUnits ?: 0

    val planComplete: Boolean
        get() {
            val current = board ?: return false
            return current.tanks.all { (filled[it.cell] ?: 0) >= it.quota }
        }
}

sealed interface GameEvent {
    data class Finished(val outcomeId: Long) : GameEvent
}
