package com.Famdiba1.Huqsoz.domain.model

data class Tank(
    val cell: Int,
    val flavour: Flavour,
    val quota: Int
)

data class Board(
    val cols: Int,
    val rows: Int,
    val tiles: List<Tile>,
    val tanks: List<Tank>,
    val boardIndex: Int,
    val chapterIndex: Int,
    val boardInChapter: Int,
    val expert: Boolean,
    val moveBudget: Int,
    val pressureMax: Int,
    val recipe: BonusRecipe,
    val seed: Long
) {
    fun cellAt(x: Int, y: Int): Int = y * cols + x

    fun columnOf(cell: Int): Int = cell % cols

    fun rowOf(cell: Int): Int = cell / cols

    fun neighbour(cell: Int, direction: Direction): Int {
        val x = columnOf(cell) + direction.dx
        val y = rowOf(cell) + direction.dy
        if (x < 0 || y < 0 || x >= cols || y >= rows) return -1
        return cellAt(x, y)
    }

    val totalUnits: Int
        get() = tanks.sumOf { it.quota }
}

data class PlanEntry(
    val tank: Tank,
    val filled: Int
) {
    val complete: Boolean
        get() = filled >= tank.quota
}
