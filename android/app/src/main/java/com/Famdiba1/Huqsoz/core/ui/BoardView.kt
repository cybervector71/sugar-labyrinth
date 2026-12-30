package com.Famdiba1.Huqsoz.core.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Famdiba1.Huqsoz.R
import com.Famdiba1.Huqsoz.core.config.GameConfig
import com.Famdiba1.Huqsoz.core.theme.Copper
import com.Famdiba1.Huqsoz.core.theme.CopperDark
import com.Famdiba1.Huqsoz.core.theme.CopperLight
import com.Famdiba1.Huqsoz.core.theme.PipeDry
import com.Famdiba1.Huqsoz.core.theme.Warning
import com.Famdiba1.Huqsoz.domain.model.Board
import com.Famdiba1.Huqsoz.domain.model.Direction
import com.Famdiba1.Huqsoz.domain.model.Flavour
import com.Famdiba1.Huqsoz.domain.model.FlowResult
import com.Famdiba1.Huqsoz.domain.model.PipeShape
import com.Famdiba1.Huqsoz.domain.model.Tile
import com.Famdiba1.Huqsoz.domain.model.TileType

private val PlateDark = Color(0x33140B0F)
private val PlateBlock = Color(0xFF3A2A24)
private val Gloss = Color(0x26FFFFFF)
private val BoardInk = Color(0xF22A161C)

@Composable
fun BoardView(
    board: Board,
    flow: FlowResult,
    filled: Map<Int, Int>,
    tileSize: Dp,
    frame: Dp,
    showPreview: Boolean,
    patterns: Boolean,
    pourFraction: Float,
    onTileTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .size(
                width = tileSize * board.cols + frame * 2,
                height = tileSize * board.rows + frame * 2
            )
            .clip(shape)
            .border(2.dp, Copper, shape)
            .padding(frame)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = BoardInk)
        }
        Column {
            for (row in 0 until board.rows) {
                Row {
                    for (column in 0 until board.cols) {
                        val cell = board.cellAt(column, row)
                        TileCell(
                            tile = board.tiles[cell],
                            cell = cell,
                            flavours = flow.flavoursAt(cell),
                            filled = filled,
                            quota = board.tanks.firstOrNull { it.cell == cell }?.quota ?: 0,
                            tileSize = tileSize,
                            showPreview = showPreview,
                            patterns = patterns,
                            pourFraction = pourFraction,
                            onTileTap = onTileTap
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TileCell(
    tile: Tile,
    cell: Int,
    flavours: Set<Flavour>,
    filled: Map<Int, Int>,
    quota: Int,
    tileSize: Dp,
    showPreview: Boolean,
    patterns: Boolean,
    pourFraction: Float,
    onTileTap: (Int) -> Unit
) {
    val angle by animateFloatAsState(
        targetValue = tile.rotation * 90f,
        animationSpec = tween(GameConfig.ROTATE_MS, easing = FastOutSlowInEasing)
    )
    val armBlend by animateFloatAsState(
        targetValue = if (tile.liveA) 0f else 1f,
        animationSpec = tween(GameConfig.CONVEYOR_MS, easing = LinearEasing)
    )
    val contaminated = flavours.size > 1
    val wetness = when {
        pourFraction > 0f -> pourFraction
        showPreview -> 0.45f
        else -> 0f
    }
    val tint = when {
        contaminated -> CopperDark
        flavours.size == 1 -> flavourColour(flavours.first())
        else -> PipeDry
    }
    Box(
        modifier = Modifier
            .size(tileSize)
            .clickable(enabled = tile.interactive) { onTileTap(cell) },
        contentAlignment = Alignment.Center
    ) {
        when (tile.type) {
            TileType.PIPE -> Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp)
                    .graphicsLayer { rotationZ = angle }
            ) {
                drawPlate(PlateDark)
                val stroke = size.minDimension * 0.30f
                val base = baseSides(tile.shape)
                for (direction in base) {
                    drawChannel(direction, PipeDry, stroke)
                }
                if (wetness > 0f && flavours.isNotEmpty()) {
                    for (direction in base) {
                        drawChannel(direction, tint.copy(alpha = wetness), stroke * 0.78f)
                    }
                    if (patterns && !contaminated) {
                        drawPattern(flavours.first(), base, stroke)
                    }
                }
                drawGloss()
                if (contaminated && wetness > 0f) drawWarningRing()
            }

            TileType.CONVEYOR -> Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp)
            ) {
                drawPlate(PlateDark)
                val stroke = size.minDimension * 0.30f
                drawChannel(tile.inlet, PipeDry, stroke)
                drawChannel(tile.armA, CopperLight.copy(alpha = 1f - armBlend * 0.65f), stroke)
                drawChannel(tile.armB, CopperLight.copy(alpha = 0.35f + armBlend * 0.65f), stroke)
                if (wetness > 0f && flavours.isNotEmpty()) {
                    drawChannel(tile.inlet, tint.copy(alpha = wetness), stroke * 0.78f)
                    val live = if (tile.liveA) tile.armA else tile.armB
                    drawChannel(live, tint.copy(alpha = wetness), stroke * 0.78f)
                }
                drawCircle(
                    color = CopperLight,
                    radius = size.minDimension * 0.13f,
                    center = Offset(size.width / 2f, size.height / 2f)
                )
                drawGloss()
                if (contaminated && wetness > 0f) drawWarningRing()
            }

            TileType.BLOCK -> Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(1.dp)
            ) {
                drawPlate(PlateBlock)
                val dot = size.minDimension * 0.05f
                drawCircle(
                    color = Color(0x4D000000),
                    radius = dot,
                    center = Offset(size.width * 0.26f, size.height * 0.26f)
                )
                drawCircle(
                    color = Color(0x4D000000),
                    radius = dot,
                    center = Offset(size.width * 0.74f, size.height * 0.74f)
                )
                drawGloss()
            }

            TileType.SOURCE -> {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(1.dp)
                ) {
                    drawPlate(PlateDark)
                    val stroke = size.minDimension * 0.30f
                    val colour = tile.flavour?.let { flavourColour(it) } ?: PipeDry
                    drawChannel(tile.port, colour, stroke)
                    drawGloss()
                }
                val flavour = tile.flavour
                if (flavour != null) {
                    Image(
                        painter = painterResource(flavourSprite(flavour)),
                        contentDescription = stringResource(R.string.cd_source),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(6.dp)
                    )
                }
            }

            TileType.TANK -> {
                val level = filled[cell] ?: 0
                val share = if (quota <= 0) 0f else (level.toFloat() / quota.toFloat()).coerceIn(0f, 1f)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(1.dp)
                ) {
                    drawPlate(PlateDark)
                    val stroke = size.minDimension * 0.30f
                    val colour = tile.flavour?.let { flavourColour(it) } ?: PipeDry
                    drawChannel(tile.port, colour, stroke)
                    if (share > 0f) {
                        val height = size.height * 0.62f * share
                        drawRect(
                            color = colour.copy(alpha = 0.38f),
                            topLeft = Offset(size.width * 0.22f, size.height * 0.80f - height),
                            size = Size(size.width * 0.56f, height)
                        )
                    }
                    drawGloss()
                }
                Image(
                    painter = painterResource(R.drawable.sprite_4),
                    contentDescription = stringResource(R.string.cd_tank),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
                if (quota > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(2.dp),
                        contentAlignment = Alignment.BottomEnd
                    ) {
                        Text(
                            text = stringResource(R.string.quota_fmt, level, quota),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 0.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}

private fun baseSides(shape: PipeShape): List<Direction> = when (shape) {
    PipeShape.STRAIGHT -> listOf(Direction.UP, Direction.DOWN)
    PipeShape.ELBOW -> listOf(Direction.UP, Direction.RIGHT)
    PipeShape.TEE -> listOf(Direction.UP, Direction.RIGHT, Direction.DOWN)
}

private fun DrawScope.drawPlate(colour: Color) {
    drawRoundRect(
        color = colour,
        cornerRadius = CornerRadius(size.minDimension * 0.18f)
    )
}

private fun DrawScope.drawChannel(direction: Direction, colour: Color, width: Float) {
    val centre = Offset(size.width / 2f, size.height / 2f)
    val edge = when (direction) {
        Direction.UP -> Offset(size.width / 2f, 0f)
        Direction.RIGHT -> Offset(size.width, size.height / 2f)
        Direction.DOWN -> Offset(size.width / 2f, size.height)
        Direction.LEFT -> Offset(0f, size.height / 2f)
    }
    drawLine(
        color = colour,
        start = centre,
        end = edge,
        strokeWidth = width,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawPattern(flavour: Flavour, sides: List<Direction>, stroke: Float) {
    val centre = Offset(size.width / 2f, size.height / 2f)
    when (flavour) {
        Flavour.RASPBERRY -> {
            for (direction in sides) {
                val point = Offset(
                    centre.x + direction.dx * size.width * 0.3f,
                    centre.y + direction.dy * size.height * 0.3f
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.6f),
                    radius = stroke * 0.16f,
                    center = point
                )
            }
        }
        Flavour.PISTACHIO -> {
            for (direction in sides) {
                val point = Offset(
                    centre.x + direction.dx * size.width * 0.3f,
                    centre.y + direction.dy * size.height * 0.3f
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.55f),
                    start = Offset(point.x - stroke * 0.25f, point.y + stroke * 0.25f),
                    end = Offset(point.x + stroke * 0.25f, point.y - stroke * 0.25f),
                    strokeWidth = stroke * 0.14f
                )
            }
        }
        Flavour.VANILLA -> Unit
    }
}

private fun DrawScope.drawGloss() {
    drawLine(
        color = Gloss,
        start = Offset(size.width * 0.18f, size.height * 0.14f),
        end = Offset(size.width * 0.82f, size.height * 0.14f),
        strokeWidth = size.minDimension * 0.05f,
        cap = StrokeCap.Round
    )
}

private fun DrawScope.drawWarningRing() {
    drawRoundRect(
        color = Warning,
        cornerRadius = CornerRadius(size.minDimension * 0.18f),
        style = Stroke(width = size.minDimension * 0.07f)
    )
}
