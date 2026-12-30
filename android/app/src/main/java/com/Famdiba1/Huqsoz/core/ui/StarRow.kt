package com.Famdiba1.Huqsoz.core.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Famdiba1.Huqsoz.R
import com.Famdiba1.Huqsoz.core.theme.Raspberry
import com.Famdiba1.Huqsoz.core.theme.TextMuted

@Composable
fun StarRow(
    earned: Int,
    modifier: Modifier = Modifier,
    size: Dp = 34.dp,
    total: Int = 3,
    animated: Boolean = false,
    filledTint: Color = Raspberry,
    emptyTint: Color = TextMuted.copy(alpha = 0.45f)
) {
    var revealed by remember { mutableStateOf(!animated) }
    LaunchedEffect(earned, animated) {
        revealed = true
    }
    val earnedLabel = stringResource(R.string.cd_star_earned)
    val emptyLabel = stringResource(R.string.cd_star_empty)
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 0 until total) {
            val filled = index < earned
            val target = if (!filled || revealed) 1f else 0.4f
            val scale by animateFloatAsState(
                targetValue = target,
                animationSpec = spring(dampingRatio = 0.5f, stiffness = 420f)
            )
            Icon(
                painter = painterResource(
                    if (filled) R.drawable.ic_star else R.drawable.ic_star_outline
                ),
                contentDescription = if (filled) earnedLabel else emptyLabel,
                tint = if (filled) filledTint else emptyTint,
                modifier = Modifier
                    .size(size)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
            )
        }
    }
}
