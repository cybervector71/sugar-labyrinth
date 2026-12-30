package com.Famdiba1.Huqsoz.presentation.gameover

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Famdiba1.Huqsoz.R
import com.Famdiba1.Huqsoz.core.di.AppViewModelFactory
import com.Famdiba1.Huqsoz.core.theme.BackgroundLight
import com.Famdiba1.Huqsoz.core.theme.Copper
import com.Famdiba1.Huqsoz.core.theme.CopperDark
import com.Famdiba1.Huqsoz.core.theme.CopperWash
import com.Famdiba1.Huqsoz.core.theme.MintWash
import com.Famdiba1.Huqsoz.core.theme.Pistachio
import com.Famdiba1.Huqsoz.core.theme.Raspberry
import com.Famdiba1.Huqsoz.core.theme.TextMuted
import com.Famdiba1.Huqsoz.core.theme.TextPrimary
import com.Famdiba1.Huqsoz.core.theme.TextSecondary
import com.Famdiba1.Huqsoz.core.ui.GlassPanel
import com.Famdiba1.Huqsoz.core.ui.PrimaryButton
import com.Famdiba1.Huqsoz.core.ui.SecondaryButton
import com.Famdiba1.Huqsoz.core.ui.StarRow
import com.Famdiba1.Huqsoz.core.ui.StatCard
import com.Famdiba1.Huqsoz.core.ui.formatNumber
import com.Famdiba1.Huqsoz.core.ui.recipeLabel
import com.Famdiba1.Huqsoz.domain.model.OutcomeKind

@Composable
fun GameOverScreen(
    outcomeId: Long,
    onPlayAgain: (Int, Int) -> Unit,
    onMenu: () -> Unit,
    onChapters: () -> Unit,
    modifier: Modifier = Modifier,
    gameOverViewModel: GameOverViewModel = viewModel(factory = AppViewModelFactory.factory)
) {
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(outcomeId) {
        gameOverViewModel.load(outcomeId)
    }
    GameOverContent(
        state = state,
        onPlayAgain = onPlayAgain,
        onMenu = onMenu,
        onChapters = onChapters,
        modifier = modifier
    )
}

@Composable
private fun GameOverContent(
    state: GameOverUiState,
    onPlayAgain: (Int, Int) -> Unit,
    onMenu: () -> Unit,
    onChapters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val outcome = state.outcome
    val won = outcome?.kind == OutcomeKind.SHIPPED
    val wash = if (won) MintWash else CopperWash
    val titleRes = when (outcome?.kind) {
        OutcomeKind.SHIPPED -> R.string.result_shipped
        OutcomeKind.BOILER_BLEW -> R.string.result_boiler
        else -> R.string.result_out_of_moves
    }
    val subtitleRes = when (outcome?.kind) {
        OutcomeKind.SHIPPED -> R.string.result_shipped_sub
        OutcomeKind.BOILER_BLEW -> R.string.result_boiler_sub
        else -> R.string.result_out_of_moves_sub
    }
    val titleColour = when (outcome?.kind) {
        OutcomeKind.SHIPPED -> Pistachio
        OutcomeKind.BOILER_BLEW -> Copper
        else -> Raspberry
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
                            wash.copy(alpha = 0.90f),
                            BackgroundLight.copy(alpha = 0.97f)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(36.dp))
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 34.sp),
                color = titleColour,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(subtitleRes),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            StarRow(earned = outcome?.rating?.earned ?: 0, animated = true)
            Spacer(modifier = Modifier.height(18.dp))

            GlassPanel(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.sprite_4),
                        contentDescription = stringResource(R.string.cd_tank),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = formatNumber(outcome?.score ?: 0),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 40.sp,
                                letterSpacing = 0.sp
                            ),
                            color = Raspberry
                        )
                        Text(
                            text = stringResource(R.string.result_points),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                ResultRow(
                    label = stringResource(R.string.result_units),
                    value = stringResource(
                        R.string.ratio_fmt,
                        outcome?.unitsShipped ?: 0,
                        outcome?.unitsRequired ?: 0
                    )
                )
                ResultRow(
                    label = stringResource(R.string.result_clean_pours),
                    value = (outcome?.cleanPours ?: 0).toString()
                )
                ResultRow(
                    label = stringResource(R.string.result_contaminated),
                    value = (outcome?.contaminations ?: 0).toString()
                )
                ResultRow(
                    label = stringResource(R.string.result_pressure_left),
                    value = (outcome?.pressureLeft ?: 0).toString()
                )
                ResultRow(
                    label = stringResource(R.string.result_moves_left),
                    value = (outcome?.movesLeft ?: 0).toString()
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.result_recipe),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (outcome != null) {
                                stringResource(recipeLabel(outcome.recipe))
                            } else {
                                stringResource(R.string.result_recipe_missed)
                            },
                            style = MaterialTheme.typography.titleSmall,
                            color = if (outcome?.recipeDone == true) Pistachio else TextPrimary
                        )
                        if (outcome?.recipeDone == true) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = Pistachio,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            val score = outcome?.score ?: 0
            val stars = outcome?.rating?.earned ?: 0
            val best = state.bestScore
            val visible = listOf(score, stars, best).count { it > 0 }
            if (visible >= 2) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_score),
                        value = score,
                        accent = Raspberry,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.stat_stars),
                        value = stars,
                        accent = Copper,
                        iconRes = R.drawable.ic_star,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.stat_best),
                        value = best,
                        accent = Pistachio,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            PrimaryButton(
                text = stringResource(R.string.play_again),
                onClick = {
                    onPlayAgain(outcome?.boardIndex ?: 0, (outcome?.attempt ?: 0) + 1)
                },
                iconRes = R.drawable.ic_play,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.menu),
                    onClick = onMenu,
                    accent = CopperDark,
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = stringResource(R.string.chapters),
                    onClick = onChapters,
                    iconRes = R.drawable.ic_chapters,
                    accent = CopperDark,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary
        )
    }
}
