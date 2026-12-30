package com.Famdiba1.Huqsoz.domain.model

enum class Flavour { RASPBERRY, PISTACHIO, VANILLA }

enum class TileType { PIPE, SOURCE, TANK, CONVEYOR, BLOCK }

enum class PipeShape { STRAIGHT, ELBOW, TEE }

data class Tile(
    val type: TileType,
    val shape: PipeShape = PipeShape.STRAIGHT,
    val rotation: Int = 0,
    val flavour: Flavour? = null,
    val port: Direction = Direction.UP,
    val inlet: Direction = Direction.LEFT,
    val armA: Direction = Direction.RIGHT,
    val armB: Direction = Direction.DOWN,
    val liveA: Boolean = true,
    val solvedRotation: Int = 0,
    val solvedLiveA: Boolean = true,
    val onSolution: Boolean = false
) {
    val openSides: Set<Direction>
        get() = when (type) {
            TileType.PIPE -> when (shape) {
                PipeShape.STRAIGHT -> setOf(
                    Direction.UP.rotated(rotation),
                    Direction.DOWN.rotated(rotation)
                )
                PipeShape.ELBOW -> setOf(
                    Direction.UP.rotated(rotation),
                    Direction.RIGHT.rotated(rotation)
                )
                PipeShape.TEE -> setOf(
                    Direction.UP.rotated(rotation),
                    Direction.RIGHT.rotated(rotation),
                    Direction.DOWN.rotated(rotation)
                )
            }
            TileType.SOURCE -> setOf(port)
            TileType.TANK -> setOf(port)
            TileType.CONVEYOR -> setOf(inlet, if (liveA) armA else armB)
            TileType.BLOCK -> emptySet()
        }

    val rotationSteps: Int
        get() = if (type == TileType.PIPE && shape == PipeShape.STRAIGHT) 2 else 4

    val interactive: Boolean
        get() = type == TileType.PIPE || type == TileType.CONVEYOR

    val stepsToSolved: Int
        get() = when (type) {
            TileType.PIPE -> ((solvedRotation - rotation) % rotationSteps + rotationSteps) % rotationSteps
            TileType.CONVEYOR -> if (liveA == solvedLiveA) 0 else 1
            else -> 0
        }
}
