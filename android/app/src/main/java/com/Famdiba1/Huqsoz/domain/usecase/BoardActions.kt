package com.Famdiba1.Huqsoz.domain.usecase

import com.Famdiba1.Huqsoz.core.config.GameConfig
import com.Famdiba1.Huqsoz.domain.model.Board
import com.Famdiba1.Huqsoz.domain.model.TileType

class RotateTileUseCase {
    operator fun invoke(board: Board, cell: Int): Board? {
        val tile = board.tiles.getOrNull(cell) ?: return null
        if (tile.type != TileType.PIPE) return null
        val rotated = tile.copy(rotation = tile.rotation + 1)
        val tiles = board.tiles.toMutableList()
        tiles[cell] = rotated
        return board.copy(tiles = tiles)
    }
}

class ToggleConveyorUseCase {
    operator fun invoke(board: Board, cell: Int): Board? {
        val tile = board.tiles.getOrNull(cell) ?: return null
        if (tile.type != TileType.CONVEYOR) return null
        val tiles = board.tiles.toMutableList()
        tiles[cell] = tile.copy(liveA = !tile.liveA)
        return board.copy(tiles = tiles)
    }
}

data class PurgeOutcome(
    val pressure: Int,
    val movesLeft: Int,
    val combo: Int
)

class PurgeUseCase {
    fun available(contaminated: Boolean, movesLeft: Int): Boolean =
        contaminated && movesLeft >= GameConfig.PURGE_MOVE_COST

    operator fun invoke(pressure: Int, movesLeft: Int): PurgeOutcome = PurgeOutcome(
        pressure = (pressure - GameConfig.PURGE_PRESSURE_RELIEF).coerceAtLeast(0),
        movesLeft = (movesLeft - GameConfig.PURGE_MOVE_COST).coerceAtLeast(0),
        combo = 1
    )
}
