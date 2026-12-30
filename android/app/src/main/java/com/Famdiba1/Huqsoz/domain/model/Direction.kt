package com.Famdiba1.Huqsoz.domain.model

enum class Direction(val dx: Int, val dy: Int) {
    UP(0, -1),
    RIGHT(1, 0),
    DOWN(0, 1),
    LEFT(-1, 0);

    fun rotated(steps: Int): Direction = entries[((ordinal + steps) % 4 + 4) % 4]

    fun opposite(): Direction = rotated(2)
}
