package com.Famdiba1.Huqsoz.domain.usecase

import com.Famdiba1.Huqsoz.domain.model.Board
import com.Famdiba1.Huqsoz.domain.model.BoardSpec
import com.Famdiba1.Huqsoz.domain.model.BonusRecipe
import com.Famdiba1.Huqsoz.domain.model.ChapterSpec
import com.Famdiba1.Huqsoz.domain.model.Direction
import com.Famdiba1.Huqsoz.domain.model.Flavour
import com.Famdiba1.Huqsoz.domain.model.PipeShape
import com.Famdiba1.Huqsoz.domain.model.Tank
import com.Famdiba1.Huqsoz.domain.model.Tile
import com.Famdiba1.Huqsoz.domain.model.TileType
import kotlin.random.Random

class GenerateBoardUseCase(
    private val chapters: List<ChapterSpec>,
    private val resolveFlow: ResolveFlowUseCase,
    private val fallback: (BoardSpec, Int) -> Board,
    private val slotsPerChapter: Int,
    private val boardsPerChapter: Int,
    private val expertSlack: Int,
    private val maxAttempts: Int
) {

    fun specFor(boardIndex: Int): BoardSpec {
        val safeIndex = boardIndex.coerceIn(0, chapters.size * slotsPerChapter - 1)
        val chapterIndex = (safeIndex / slotsPerChapter).coerceIn(0, chapters.lastIndex)
        val inChapter = safeIndex % slotsPerChapter
        return BoardSpec(
            boardIndex = safeIndex,
            chapter = chapters[chapterIndex],
            boardInChapter = inChapter,
            expert = inChapter >= boardsPerChapter
        )
    }

    operator fun invoke(boardIndex: Int, attempt: Int, tightBudget: Boolean): Board {
        val spec = specFor(boardIndex)
        val baseSeed = spec.boardIndex.toLong() * 7919L xor (attempt.toLong() * 104729L)
        val slack = if (spec.expert || tightBudget) expertSlack else spec.chapter.slack
        for (round in 0 until maxAttempts) {
            val board = build(spec, Random(baseSeed + round * 31L), baseSeed, slack)
            if (board != null && verified(board)) return scramble(board, Random(baseSeed + round * 97L), slack)
        }
        return fallback(spec, slack)
    }

    private fun verified(board: Board): Boolean {
        val flow = resolveFlow(board)
        if (flow.anyContamination) return false
        return board.tanks.all { flow.tankFlavours[it.cell] == setOf(it.flavour) }
    }

    private fun build(spec: BoardSpec, rng: Random, seed: Long, slack: Int): Board? {
        val chapter = spec.chapter
        val cols = chapter.cols
        val rows = chapter.rows
        val interior = rows - 2
        val lanes = rng.nextInt(chapter.minTanks, chapter.maxTanks + 1).coerceAtMost(interior)
        if (lanes < 2 || cols < 4) return null

        val bands = splitBands(interior, lanes)
        val palette = chapter.flavours.shuffled(rng)
        val tiles = MutableList(cols * rows) { Tile(type = TileType.BLOCK) }
        val used = mutableSetOf<Int>()
        val reserved = mutableSetOf<Int>()
        val tanks = mutableListOf<Tank>()
        val paths = mutableListOf<List<Int>>()
        val quotaBase = 1 + rng.nextInt(chapter.maxQuota)

        for (lane in 0 until lanes) {
            val band = bands[lane]
            val rowStart = 1 + band.first
            val rowEnd = 1 + band.second
            val rowSource = rng.nextInt(rowStart, rowEnd + 1)
            val rowTank = rng.nextInt(rowStart, rowEnd + 1)
            val path = carve(cols, rowSource, rowTank, rowStart, rowEnd, rng)
            if (path.distinct().size != path.size) return null
            if (path.any { it in used }) return null
            used.addAll(path)
            paths.add(path)

            val sourceCell = rowSource * cols
            val tankCell = rowTank * cols + (cols - 1)
            used.add(sourceCell)
            used.add(tankCell)
            val flavour = palette[lane % palette.size]
            val quota = if (spec.expert) quotaBase + 1 else quotaBase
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
        }

        val links = HashMap<Int, Pair<Direction, Direction>>()
        for (path in paths) {
            for (position in path.indices) {
                val cell = path[position]
                val previous = if (position == 0) Direction.LEFT
                else directionBetween(cols, cell, path[position - 1])
                val next = if (position == path.lastIndex) Direction.RIGHT
                else directionBetween(cols, cell, path[position + 1])
                if (previous == next) return null
                links[cell] = previous to next
                tiles[cell] = pipeFor(previous, next)
            }
        }

        val candidates = links.keys.shuffled(rng)
        var conveyorsLeft = chapter.conveyors
        var teesLeft = chapter.tees
        for (cell in candidates) {
            if (conveyorsLeft <= 0 && teesLeft <= 0) break
            val pair = links[cell] ?: continue
            val spare = Direction.entries.firstOrNull { candidate ->
                candidate != pair.first && candidate != pair.second &&
                    freeNeighbour(cols, rows, cell, candidate, used, reserved)
            } ?: continue
            val stub = neighbourCell(cols, rows, cell, spare)
            if (conveyorsLeft > 0) {
                tiles[cell] = Tile(
                    type = TileType.CONVEYOR,
                    inlet = pair.first,
                    armA = pair.second,
                    armB = spare,
                    liveA = true,
                    solvedLiveA = true,
                    onSolution = true
                )
                conveyorsLeft--
            } else {
                val missing = Direction.entries.first {
                    it != pair.first && it != pair.second && it != spare
                }
                val rotation = (missing.ordinal + 1) % 4
                tiles[cell] = Tile(
                    type = TileType.PIPE,
                    shape = PipeShape.TEE,
                    rotation = rotation,
                    solvedRotation = rotation,
                    onSolution = true
                )
                teesLeft--
            }
            reserved.add(stub)
        }

        for (cell in tiles.indices) {
            if (cell in used || cell in reserved) continue
            if (rng.nextInt(100) < 42) {
                val shape = if (rng.nextBoolean()) PipeShape.STRAIGHT else PipeShape.ELBOW
                tiles[cell] = Tile(
                    type = TileType.PIPE,
                    shape = shape,
                    rotation = rng.nextInt(4)
                )
            }
        }

        val recipe = pickRecipe(rng, tanks)
        val pressureMax = if (spec.expert) chapter.pressureMax - 1 else chapter.pressureMax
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
            moveBudget = maxQuota + slack,
            pressureMax = pressureMax,
            recipe = recipe,
            seed = seed
        )
    }

    private fun scramble(board: Board, rng: Random, slack: Int): Board {
        val lowerBound = board.cols
        val upperBound = board.cols * board.rows / 2
        var best: List<Tile>? = null
        var bestCost = 0
        var bestDistance = Int.MAX_VALUE
        for (round in 0 until 80) {
            val tiles = board.tiles.map { tile ->
                if (!tile.onSolution) tile
                else when (tile.type) {
                    TileType.PIPE -> {
                        val offset = rng.nextInt(tile.rotationSteps)
                        tile.copy(rotation = (tile.solvedRotation + offset) % 4)
                    }
                    TileType.CONVEYOR -> tile.copy(liveA = rng.nextInt(100) >= 55)
                    else -> tile
                }
            }
            val cost = tiles.sumOf { it.stepsToSolved }
            val distance = when {
                cost < lowerBound -> lowerBound - cost
                cost > upperBound -> cost - upperBound
                else -> 0
            }
            if (distance < bestDistance) {
                bestDistance = distance
                best = tiles
                bestCost = cost
            }
            if (distance == 0) break
        }
        val tiles = best ?: board.tiles
        val cost = if (bestCost > 0) bestCost else lowerBound
        val maxQuota = board.tanks.maxOf { it.quota }
        return board.copy(tiles = tiles, moveBudget = cost + maxQuota + slack)
    }

    private fun pickRecipe(rng: Random, tanks: List<Tank>): BonusRecipe {
        val pool = BonusRecipe.entries.filter {
            it != BonusRecipe.PISTACHIO_FIRST || tanks.any { tank -> tank.flavour == Flavour.PISTACHIO }
        }
        return pool[rng.nextInt(pool.size)]
    }

    private fun splitBands(interior: Int, lanes: Int): List<Pair<Int, Int>> {
        val base = interior / lanes
        val extra = interior % lanes
        val bands = mutableListOf<Pair<Int, Int>>()
        var cursor = 0
        for (lane in 0 until lanes) {
            val size = base + if (lane < extra) 1 else 0
            bands.add(cursor to cursor + size - 1)
            cursor += size
        }
        return bands
    }

    private fun carve(
        cols: Int,
        rowSource: Int,
        rowTank: Int,
        rowStart: Int,
        rowEnd: Int,
        rng: Random
    ): List<Int> {
        val path = mutableListOf<Int>()
        var row = rowSource
        val lastColumn = cols - 2
        path.add(row * cols + 1)
        for (column in 1..lastColumn) {
            val target = if (column == lastColumn) rowTank else wander(row, rowStart, rowEnd, rng)
            while (row != target) {
                row += if (target > row) 1 else -1
                path.add(row * cols + column)
            }
            if (column < lastColumn) path.add(row * cols + column + 1)
        }
        return path
    }

    private fun wander(row: Int, rowStart: Int, rowEnd: Int, rng: Random): Int {
        if (rowEnd == rowStart) return row
        if (rng.nextInt(100) >= 45) return row
        val step = if (rng.nextBoolean()) 1 else -1
        val target = row + step
        return if (target in rowStart..rowEnd) target else row - step
    }

    private fun directionBetween(cols: Int, from: Int, to: Int): Direction {
        val dx = to % cols - from % cols
        val dy = to / cols - from / cols
        return Direction.entries.first { it.dx == dx && it.dy == dy }
    }

    private fun pipeFor(first: Direction, second: Direction): Tile {
        val wanted = setOf(first, second)
        val shape = if (first.opposite() == second) PipeShape.STRAIGHT else PipeShape.ELBOW
        for (rotation in 0 until 4) {
            val candidate = Tile(
                type = TileType.PIPE,
                shape = shape,
                rotation = rotation,
                solvedRotation = rotation,
                onSolution = true
            )
            if (candidate.openSides == wanted) return candidate
        }
        return Tile(type = TileType.PIPE, shape = shape, onSolution = true)
    }

    private fun neighbourCell(cols: Int, rows: Int, cell: Int, direction: Direction): Int {
        val x = cell % cols + direction.dx
        val y = cell / cols + direction.dy
        if (x < 0 || y < 0 || x >= cols || y >= rows) return -1
        return y * cols + x
    }

    private fun freeNeighbour(
        cols: Int,
        rows: Int,
        cell: Int,
        direction: Direction,
        used: Set<Int>,
        reserved: Set<Int>
    ): Boolean {
        val target = neighbourCell(cols, rows, cell, direction)
        return target >= 0 && target !in used && target !in reserved
    }
}
