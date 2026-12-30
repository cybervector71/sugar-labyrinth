package com.Famdiba1.Huqsoz.presentation.game

import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Famdiba1.Huqsoz.R
import com.Famdiba1.Huqsoz.core.config.GameConfig
import com.Famdiba1.Huqsoz.core.di.AppViewModelFactory
import com.Famdiba1.Huqsoz.core.theme.Copper
import com.Famdiba1.Huqsoz.core.theme.CopperLight
import com.Famdiba1.Huqsoz.core.theme.Raspberry
import com.Famdiba1.Huqsoz.core.theme.TextOnDark
import com.Famdiba1.Huqsoz.core.theme.TextOnDarkMuted
import com.Famdiba1.Huqsoz.core.theme.Vanilla
import com.Famdiba1.Huqsoz.core.ui.BoardView
import com.Famdiba1.Huqsoz.core.ui.PlanChip
import com.Famdiba1.Huqsoz.core.ui.PressureGauge
import com.Famdiba1.Huqsoz.core.ui.PrimaryButton
import com.Famdiba1.Huqsoz.core.ui.SecondaryButton
import com.Famdiba1.Huqsoz.presentation.dialog.PauseDialog
import kotlin.math.floor

private val BoardFrame = 10.dp

@Composable
fun GameScreen(
    boardIndex: Int,
    attempt: Int,
    onFinished: (Long) -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
    gameViewModel: GameViewModel = viewModel(factory = AppViewModelFactory.factory)
) {
    val state by gameViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(boardIndex, attempt) {
        gameViewModel.load(boardIndex, attempt)
    }
    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            when (event) {
                is GameEvent.Finished -> onFinished(event.outcomeId)
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }
    GameContent(
        state = state,
        onTileTap = gameViewModel::onTileTap,
        onDrop = gameViewModel::onDrop,
        onPurge = gameViewModel::onPurge,
        onPause = { gameViewModel.setPaused(true) },
        onResume = { gameViewModel.setPaused(false) },
        onMenu = onMenu,
        modifier = modifier
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onTileTap: (Int) -> Unit,
    onDrop: () -> Unit,
    onPurge: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onMenu: () -> Unit,
    modifier: Modifier = Modifier
) {
    val board = state.board
    Box(modifier = modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.bg_game),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xE65A3326),
                            Color(0xF23A1E28),
                            Color(0xF72B1721)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(
                state = state,
                onPause = onPause
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (board != null) {
                    BoxWithConstraints(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        val widthBudget = min(maxWidth - 32.dp, 380.dp)
                        val byWidth = floorDp((widthBudget - BoardFrame * 2) / board.cols)
                        val byHeight = floorDp((maxHeight - BoardFrame * 2 - 8.dp) / board.rows)
                        val tile = min(byWidth, byHeight)
                        BoardView(
                            board = board,
                            flow = state.flow,
                            filled = state.filled,
                            tileSize = tile,
                            frame = BoardFrame,
                            showPreview = state.settings.dryRunPreview,
                            patterns = state.settings.colourblindPatterns,
                            pourFraction = state.pourFraction,
                            onTileTap = onTileTap
                        )
                    }
                }
            }
            StatStrip(state = state)
            Controls(
                state = state,
                onDrop = onDrop,
                onPurge = onPurge
            )
        }
        if (state.paused) {
            PauseDialog(
                unitsShipped = state.unitsShipped,
                unitsRequired = state.unitsRequired,
                onResume = onResume,
                onMenu = onMenu
            )
        }
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    onPause: () -> Unit
) {
    val moves by animateIntAsState(
        targetValue = state.movesLeft,
        animationSpec = tween(220)
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .background(Color(0x4D000000))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onPause,
            modifier = Modifier
                .size(48.dp)
                .background(Color(0x1AFFFFFF), CircleShape)
        ) {
            Image(
                painter = painterResource(R.drawable.icon_pause),
                contentDescription = stringResource(R.string.cd_pause),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(24.dp)
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (state.chapterNameRes != 0) {
                Text(
                    text = stringResource(state.chapterNameRes),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextOnDarkMuted,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (state.board?.expert == true) {
                    stringResource(R.string.board_expert)
                } else {
                    stringResource(
                        R.string.board_of_fmt,
                        (state.board?.boardInChapter ?: 0) + 1,
                        GameConfig.BOARDS_PER_CHAPTER
                    )
                },
                style = MaterialTheme.typography.titleMedium,
                color = TextOnDark,
                textAlign = TextAlign.Center
            )
        }
        val alert = state.movesLeft <= 3
        Column(
            modifier = Modifier
                .background(
                    if (alert) Color(0x40D92B4B) else Color(0x26D92B4B),
                    RoundedCornerShape(18.dp)
                )
                .border(
                    1.dp,
                    if (alert) Raspberry else Color(0x80D92B4B),
                    RoundedCornerShape(18.dp)
                )
                .padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.ic_moves),
                    contentDescription = null,
                    tint = if (alert) Color(0xFFFFB4A1) else Vanilla,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = moves.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (alert) Color(0xFFFFB4A1) else Color(0xFFFFD7DE),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
            Text(
                text = stringResource(R.string.game_moves),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = TextOnDarkMuted
            )
        }
    }
}

@Composable
private fun StatStrip(state: GameUiState) {
    val board = state.board ?: return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Color(0xD91F1016),
                RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
            )
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PressureGauge(
                value = state.pressure,
                max = board.pressureMax,
                segments = GameConfig.PRESSURE_SEGMENTS
            )
            Spacer(modifier = Modifier.weight(1f))
            if (state.combo >= 2) {
                Text(
                    text = stringResource(R.string.combo_fmt, state.combo),
                    style = MaterialTheme.typography.titleMedium,
                    color = CopperLight,
                    modifier = Modifier
                        .background(Color(0x33D59A5C), RoundedCornerShape(12.dp))
                        .border(1.dp, CopperLight, RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }
        if (board.tanks.size >= 2) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (tank in board.tanks) {
                    PlanChip(
                        flavour = tank.flavour,
                        filled = state.filled[tank.cell] ?: 0,
                        quota = tank.quota,
                        patterns = state.settings.colourblindPatterns
                    )
                }
            }
        }
    }
}

@Composable
private fun Controls(
    state: GameUiState,
    onDrop: () -> Unit,
    onPurge: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xF21F1016))
            .padding(horizontal = 16.dp)
            .padding(bottom = 14.dp)
    ) {
        Text(
            text = stringResource(R.string.game_hint_valve),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 12.sp),
            color = TextOnDarkMuted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = stringResource(R.string.game_hint_conveyor),
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = TextOnDarkMuted.copy(alpha = 0.8f)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SecondaryButton(
                text = stringResource(R.string.purge),
                onClick = onPurge,
                iconRes = R.drawable.ic_purge,
                enabled = state.purgeEnabled,
                accent = CopperLight,
                modifier = Modifier.weight(1f)
            )
            PrimaryButton(
                text = stringResource(R.string.drop),
                onClick = onDrop,
                iconRes = R.drawable.ic_drop,
                enabled = state.phase == GamePhase.IDLE && state.movesLeft > 0,
                height = 60.dp,
                tints = listOf(Raspberry, Copper),
                modifier = Modifier.weight(1.6f)
            )
        }
    }
}

private fun floorDp(value: Dp): Dp = Dp(floor(value.value))
