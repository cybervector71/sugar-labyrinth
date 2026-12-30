package com.Famdiba1.Huqsoz.data.sample

import com.Famdiba1.Huqsoz.domain.model.Board
import com.Famdiba1.Huqsoz.domain.model.BoardSpec
import com.Famdiba1.Huqsoz.domain.model.BonusRecipe
import com.Famdiba1.Huqsoz.domain.model.Direction
import com.Famdiba1.Huqsoz.domain.model.PipeShape
import com.Famdiba1.Huqsoz.domain.model.Tank
import com.Famdiba1.Huqsoz.domain.model.Tile
import com.Famdiba1.Huqsoz.domain.model.TileType

object FallbackBoards {

    fun board(spec: BoardSpec, slack: Int): Board {
        val chapter = spec.chapter
        val cols = chapter.cols
        val rows = chapter.rows
        val lanes = chapter.minTanks.coerceAtMost(rows - 2)
        val tiles = MutableList(cols * rows) { Tile(type = TileType.BLOCK) }
        val tanks = mutableListOf<Tank>()
        val step = (rows - 2) / lanes
        var cost = 0
        for (lane in 0 until lanes) {
            val row = 1 + lane * step
            val flavour = chapter.flavours[lane % chapter.flavours.size]
            val quota = if (spec.expert) 2 else 1
            val sourceCell = row * cols
            val tankCell = row * cols + cols - 1
            tiles[sourceCell] = Tile(
                type = TileType.SOURCE,
                flavour = flavour,
                port = Direction.RIGHT
            )
            tiles[tankCell] = Tile(
                type = TileType.TANK,
                flavour = flavour,
                port = Direction.LEFT
            )
            tanks.add(Tank(tankCell, flavour, quota))
            for (column in 1..cols - 2) {
                tiles[row * cols + column] = Tile(
                    type = TileType.PIPE,
                    shape = PipeShape.STRAIGHT,
                    rotation = 0,
                    solvedRotation = 1,
                    onSolution = true
                )
                cost++
            }
        }
        val maxQuota = tanks.maxOf { it.quota }
        return Board(
            cols = cols,
            rows = rows,
            tiles = tiles,
            tanks = tanks,
            boardIndex = spec.boardIndex,
            chapterIndex = chapter.index,
            boardInChapter = spec.boardInChapter,
            expert = spec.expert,
            moveBudget = cost + maxQuota + slack,
            pressureMax = if (spec.expert) chapter.pressureMax - 1 else chapter.pressureMax,
            recipe = BonusRecipe.COPPER_SAVER,
            seed = spec.boardIndex.toLong()
        )
    }
}
