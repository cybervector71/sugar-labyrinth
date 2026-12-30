package com.Famdiba1.Huqsoz.presentation.stats

import androidx.compose.foundation.Image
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Famdiba1.Huqsoz.R
import com.Famdiba1.Huqsoz.core.di.AppViewModelFactory
import com.Famdiba1.Huqsoz.core.theme.Copper
import com.Famdiba1.Huqsoz.core.theme.CopperDark
import com.Famdiba1.Huqsoz.core.theme.Pistachio
import com.Famdiba1.Huqsoz.core.theme.Raspberry
import com.Famdiba1.Huqsoz.core.theme.TextSecondary
import com.Famdiba1.Huqsoz.core.ui.GlassPanel
import com.Famdiba1.Huqsoz.core.ui.LightBackdrop
import com.Famdiba1.Huqsoz.core.ui.ScreenHeader
import com.Famdiba1.Huqsoz.core.ui.StatCard

@Composable
fun StatsPanel(
    onMenu: () -> Unit,
    modifier: Modifier = Modifier,
    statsViewModel: StatsViewModel = viewModel(factory = AppViewModelFactory.factory)
) {
    val state by statsViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        statsViewModel.refresh()
    }
    val snapshot = state.snapshot
    val entries = listOf(
        Triple(R.string.stats_best_score, snapshot.bestScore, Raspberry),
        Triple(R.string.stats_boards, snapshot.boardsCleared, Pistachio),
        Triple(R.string.stats_stars, snapshot.totalStars, Copper),
        Triple(R.string.stats_clean, snapshot.cleanPours, Pistachio),
        Triple(R.string.stats_contaminations, snapshot.contaminations, Raspberry),
        Triple(R.string.stats_purges, snapshot.purgesUsed, CopperDark),
        Triple(R.string.stats_expert, snapshot.expertCleared, Copper),
        Triple(R.string.stats_combo, snapshot.bestCombo, Raspberry),
        Triple(R.string.stats_blind, snapshot.blindShifts, CopperDark)
    ).filter { it.second > 0 }

    LightBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.stats_title),
                onMenu = onMenu
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_5),
                    contentDescription = stringResource(R.string.cd_gauge),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(52.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.menu_tagline),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (entries.size < 2) {
                GlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.stats_empty),
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (pair in entries.chunked(2)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            for (entry in pair) {
                                StatCard(
                                    label = stringResource(entry.first),
                                    value = entry.second,
                                    accent = entry.third,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
