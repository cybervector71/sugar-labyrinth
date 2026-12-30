package com.Famdiba1.Huqsoz.domain.usecase

import com.Famdiba1.Huqsoz.core.config.GameConfig
import com.Famdiba1.Huqsoz.domain.model.Board
import com.Famdiba1.Huqsoz.domain.model.PourResult

class ApplyPourUseCase(private val resolveFlow: ResolveFlowUseCase) {

    operator fun invoke(board: Board, filled: Map<Int, Int>, combo: Int): PourResult {
        val flow = resolveFlow(board)
        var units = 0
        var badTanks = 0
        val delivered = mutableSetOf<Int>()
        for (tank in board.tanks) {
            val arriving = flow.tankFlavours[tank.cell].orEmpty()
            val already = filled[tank.cell] ?: 0
            when {
                arriving.isEmpty() -> Unit
                arriving.size > 1 -> badTanks++
                arriving.first() != tank.flavour -> badTanks++
                already >= tank.quota -> Unit
                else -> {
                    units++
                    delivered.add(tank.cell)
                }
            }
        }
        val pressureGain = GameConfig.PRESSURE_PER_POUR +
            GameConfig.PRESSURE_PER_BAD_TANK * badTanks +
            if (units == 0) GameConfig.PRESSURE_PER_EMPTY_POUR else 0
        val nextCombo = if (badTanks == 0 && units > 0) {
            minOf(combo + 1, GameConfig.MAX_COMBO)
        } else {
            1
        }
        return PourResult(
            units = units,
            badTanks = badTanks,
            deliveredTanks = delivered,
            contaminatedCells = flow.contaminated,
            pressureGain = pressureGain,
            combo = nextCombo,
            scoreGain = units * GameConfig.POINTS_PER_UNIT * combo
        )
    }
}
