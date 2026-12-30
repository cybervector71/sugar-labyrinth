package com.Famdiba1.Huqsoz.domain.usecase

import com.Famdiba1.Huqsoz.domain.model.Board
import com.Famdiba1.Huqsoz.domain.model.Direction
import com.Famdiba1.Huqsoz.domain.model.Flavour
import com.Famdiba1.Huqsoz.domain.model.FlowResult
import com.Famdiba1.Huqsoz.domain.model.TileType

class ResolveFlowUseCase {

    operator fun invoke(board: Board): FlowResult {
        val reached = MutableList(board.tiles.size) { mutableSetOf<Flavour>() }
        board.tiles.forEachIndexed { cell, tile ->
            val flavour = tile.flavour
            if (tile.type == TileType.SOURCE && flavour != null) {
                spread(board, cell, flavour, reached)
            }
        }
        val cellFlavours = reached.map { it.toSet() }
        val contaminated = cellFlavours.indices
            .filter { cellFlavours[it].size > 1 }
            .toSet()
        val tankFlavours = board.tanks.associate { it.cell to cellFlavours[it.cell] }
        return FlowResult(cellFlavours, contaminated, tankFlavours)
    }

    private fun spread(
        board: Board,
        origin: Int,
        flavour: Flavour,
        reached: MutableList<MutableSet<Flavour>>
    ) {
        val visited = mutableSetOf(origin)
        val queue = ArrayDeque<Int>()
        queue.add(origin)
        reached[origin].add(flavour)
        while (queue.isNotEmpty()) {
            val cell = queue.removeFirst()
            val tile = board.tiles[cell]
            if (cell != origin && (tile.type == TileType.TANK || tile.type == TileType.SOURCE)) continue
            for (direction in tile.openSides) {
                val next = board.neighbour(cell, direction)
                if (next < 0 || next in visited) continue
                val other = board.tiles[next]
                if (direction.opposite() !in other.openSides) continue
                visited.add(next)
                reached[next].add(flavour)
                queue.add(next)
            }
        }
    }

    fun liveCells(board: Board, flow: FlowResult): Set<Int> =
        flow.cellFlavours.indices.filter { flow.cellFlavours[it].isNotEmpty() }.toSet()

    fun connects(board: Board, cell: Int, direction: Direction): Boolean {
        val next = board.neighbour(cell, direction)
        if (next < 0) return false
        return direction in board.tiles[cell].openSides &&
            direction.opposite() in board.tiles[next].openSides
    }
}
