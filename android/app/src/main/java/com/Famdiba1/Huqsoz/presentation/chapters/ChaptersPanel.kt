package com.Famdiba1.Huqsoz.presentation.chapters

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.Famdiba1.Huqsoz.R
import com.Famdiba1.Huqsoz.core.di.AppViewModelFactory
import com.Famdiba1.Huqsoz.core.theme.Copper
import com.Famdiba1.Huqsoz.core.theme.CopperDark
import com.Famdiba1.Huqsoz.core.theme.Pistachio
import com.Famdiba1.Huqsoz.core.theme.Raspberry
import com.Famdiba1.Huqsoz.core.theme.SurfaceChip
import com.Famdiba1.Huqsoz.core.theme.TextMuted
import com.Famdiba1.Huqsoz.core.theme.TextSecondary
import com.Famdiba1.Huqsoz.core.ui.GlassPanel
import com.Famdiba1.Huqsoz.core.ui.LightBackdrop
import com.Famdiba1.Huqsoz.core.ui.ScreenHeader

@Composable
fun ChaptersPanel(
    onMenu: () -> Unit,
    onBoard: (Int) -> Unit,
    modifier: Modifier = Modifier,
    chaptersViewModel: ChaptersViewModel = viewModel(factory = AppViewModelFactory.factory)
) {
    val state by chaptersViewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        chaptersViewModel.refresh()
    }
    LightBackdrop(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.chapters_title),
                onMenu = onMenu
            )
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
            ) {
                items(state.rows) { row ->
                    ChapterCard(row = row, onBoard = onBoard)
                }
            }
        }
    }
}

@Composable
private fun ChapterCard(row: ChapterRow, onBoard: (Int) -> Unit) {
    GlassPanel(modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.chapter_line_fmt, row.line),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Text(
                    text = stringResource(row.nameRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (row.unlocked) CopperDark else TextMuted
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = stringResource(row.subtitleRes),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Row(
                modifier = Modifier
                    .background(SurfaceChip, RoundedCornerShape(14.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_star),
                    contentDescription = null,
                    tint = Raspberry,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.ratio_fmt, row.stars, row.maxStars),
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp),
                    color = Raspberry
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (!row.unlocked) {
            Text(
                text = stringResource(R.string.chapter_locked_fmt, row.starsToUnlock),
                style = MaterialTheme.typography.labelSmall,
                color = Copper
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (pill in row.pills) {
                    BoardPillView(
                        pill = pill,
                        onBoard = onBoard,
                        modifier = Modifier.weight(if (pill.expert) 1.4f else 1f)
                    )
                }
            }
            if (row.pills.lastOrNull()?.unlocked == false) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.chapter_expert_locked),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun BoardPillView(
    pill: BoardPill,
    onBoard: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val lockedLabel = stringResource(R.string.state_locked)
    val clearedLabel = stringResource(R.string.state_cleared)
    val shape = RoundedCornerShape(12.dp)
    val tint = when {
        !pill.unlocked -> TextMuted.copy(alpha = 0.25f)
        pill.stars > 0 -> Pistachio.copy(alpha = 0.26f)
        else -> SurfaceChip
    }
    Box(
        modifier = modifier
            .height(48.dp)
            .background(tint, shape)
            .border(1.dp, Copper.copy(alpha = if (pill.unlocked) 0.6f else 0.2f), shape)
            .clickable(enabled = pill.unlocked) { onBoard(pill.boardIndex) }
            .semantics {
                stateDescription = if (!pill.unlocked) lockedLabel else clearedLabel
            },
        contentAlignment = Alignment.Center
    ) {
        if (!pill.unlocked) {
            Icon(
                painter = painterResource(R.drawable.ic_lock),
                contentDescription = stringResource(R.string.cd_locked),
                tint = TextMuted,
                modifier = Modifier.size(16.dp)
            )
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (pill.expert) {
                        stringResource(R.string.expert)
                    } else {
                        (pill.slot + 1).toString()
                    },
                    style = MaterialTheme.typography.titleSmall.copy(fontSize = 12.sp),
                    color = CopperDark
                )
                if (pill.stars > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(R.drawable.ic_star),
                            contentDescription = null,
                            tint = Raspberry,
                            modifier = Modifier.size(10.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = pill.stars.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 0.sp
                            ),
                            color = Raspberry
                        )
                    }
                }
            }
        }
    }
}
