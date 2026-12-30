package com.Famdiba1.Huqsoz.presentation.menu

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Famdiba1.Huqsoz.R
import com.Famdiba1.Huqsoz.core.di.AppViewModelFactory
import com.Famdiba1.Huqsoz.core.theme.BackgroundCream
import com.Famdiba1.Huqsoz.core.theme.BackgroundLight
import com.Famdiba1.Huqsoz.core.theme.Copper
import com.Famdiba1.Huqsoz.core.theme.CopperDark
import com.Famdiba1.Huqsoz.core.theme.HairlineLight
import com.Famdiba1.Huqsoz.core.theme.Pistachio
import com.Famdiba1.Huqsoz.core.theme.Raspberry
import com.Famdiba1.Huqsoz.core.theme.SurfaceChip
import com.Famdiba1.Huqsoz.core.theme.TextMuted
import com.Famdiba1.Huqsoz.core.theme.TextSecondary
import com.Famdiba1.Huqsoz.core.ui.GlassPanel
import com.Famdiba1.Huqsoz.core.ui.PrimaryButton
import com.Famdiba1.Huqsoz.core.ui.SecondaryButton
import com.Famdiba1.Huqsoz.core.ui.formatNumber

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onChapters: () -> Unit,
    onRules: () -> Unit,
    onStats: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier,
    menuViewModel: MenuViewModel = viewModel(factory = AppViewModelFactory.factory)
) {
    val state by menuViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }
    MenuContent(
        state = state,
        onPlay = { onPlay(state.boardIndex) },
        onChapters = onChapters,
        onRules = onRules,
        onStats = onStats,
        onSettings = onSettings,
        modifier = modifier
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onChapters: () -> Unit,
    onRules: () -> Unit,
    onStats: () -> Unit,
    onSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        entered = true
    }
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
                            BackgroundLight.copy(alpha = 0.95f),
                            BackgroundCream.copy(alpha = 0.90f),
                            BackgroundLight.copy(alpha = 0.97f)
                        )
                    )
                )
        )
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x26D92B4B), Color(0x00D92B4B)),
                    center = Offset(size.width * 0.86f, size.height * 0.12f),
                    radius = size.minDimension * 0.7f
                ),
                radius = size.minDimension * 0.7f,
                center = Offset(size.width * 0.86f, size.height * 0.12f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x1F7FB069), Color(0x007FB069)),
                    center = Offset(size.width * 0.10f, size.height * 0.88f),
                    radius = size.minDimension * 0.6f
                ),
                radius = size.minDimension * 0.6f,
                center = Offset(size.width * 0.10f, size.height * 0.88f)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.splash_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Raspberry,
                    modifier = Modifier.weight(1f)
                )
                if (state.totalStars > 0) {
                    Row(
                        modifier = Modifier
                            .height(34.dp)
                            .background(SurfaceChip, RoundedCornerShape(16.dp))
                            .border(1.dp, Raspberry, RoundedCornerShape(16.dp))
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_star),
                            contentDescription = null,
                            tint = Raspberry,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = formatNumber(state.totalStars),
                            style = MaterialTheme.typography.titleSmall,
                            color = Raspberry
                        )
                    }
                }
            }
            Text(
                text = stringResource(R.string.menu_tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
            Spacer(modifier = Modifier.height(18.dp))

            BentoTile(
                delayMillis = 0,
                entered = entered,
                onClick = onChapters,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                Text(
                    text = stringResource(R.string.menu_current_line),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (state.chapterNameRes != 0) {
                        stringResource(state.chapterNameRes)
                    } else {
                        stringResource(R.string.chapter_1_name)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = CopperDark
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (state.expertBoard) {
                        stringResource(R.string.board_expert)
                    } else {
                        stringResource(
                            R.string.board_of_fmt,
                            state.boardInChapter + 1,
                            state.boardsPerChapter
                        )
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(Color(0xFFF0E0D2), RoundedCornerShape(3.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(state.chapterProgress.coerceIn(0.04f, 1f))
                            .height(6.dp)
                            .background(Pistachio, RoundedCornerShape(3.dp))
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                BentoTile(
                    delayMillis = 60,
                    entered = entered,
                    onClick = onChapters,
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_chapters),
                        contentDescription = null,
                        tint = Copper,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.chapters),
                        style = MaterialTheme.typography.titleMedium,
                        color = CopperDark
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.menu_chapters_caption),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                BentoTile(
                    delayMillis = 110,
                    entered = entered,
                    onClick = onStats,
                    modifier = Modifier
                        .weight(1f)
                        .height(112.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_stats),
                        contentDescription = null,
                        tint = Raspberry,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.stats),
                        style = MaterialTheme.typography.titleMedium,
                        color = Raspberry
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (state.bestScore > 0) {
                            stringResource(R.string.menu_best_fmt, formatNumber(state.bestScore))
                        } else {
                            stringResource(R.string.menu_no_record)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = stringResource(R.string.menu_disclaimer),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                color = TextMuted,
                modifier = Modifier.padding(bottom = 10.dp)
            )
            PrimaryButton(
                text = stringResource(R.string.play),
                onClick = onPlay,
                iconRes = R.drawable.ic_play,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.rules),
                    onClick = onRules,
                    iconRes = R.drawable.ic_rules,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.settings),
                    onClick = onSettings,
                    iconRes = R.drawable.ic_settings,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun BentoTile(
    delayMillis: Int,
    entered: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val alpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(320, delayMillis = delayMillis, easing = FastOutSlowInEasing)
    )
    val shift by animateFloatAsState(
        targetValue = if (entered) 0f else 36f,
        animationSpec = tween(320, delayMillis = delayMillis, easing = FastOutSlowInEasing)
    )
    GlassPanel(
        modifier = modifier
            .graphicsLayer {
                this.alpha = alpha
                translationY = shift
            }
            .clickable { onClick() },
        outline = HairlineLight,
        content = content
    )
}
