package com.Famdiba1.Huqsoz.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Famdiba1.Huqsoz.R
import com.Famdiba1.Huqsoz.core.theme.Pistachio
import com.Famdiba1.Huqsoz.core.theme.Raspberry
import com.Famdiba1.Huqsoz.core.theme.TextOnDarkMuted
import com.Famdiba1.Huqsoz.core.theme.Warning

@Composable
fun PressureGauge(
    value: Int,
    max: Int,
    segments: Int,
    modifier: Modifier = Modifier
) {
    val ratio = if (max <= 0) 0f else value.toFloat() / max.toFloat()
    val lit = (ratio * segments).toInt().coerceIn(0, segments)
    val tint = when {
        ratio > 0.8f -> Raspberry
        ratio >= 0.5f -> Warning
        else -> Pistachio
    }
    val caption = stringResource(R.string.game_pressure_fmt, value, max)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_5),
            contentDescription = stringResource(R.string.cd_gauge),
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(38.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(verticalArrangement = Arrangement.Center) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                for (index in 0 until segments) {
                    Box(
                        modifier = Modifier
                            .width(6.dp)
                            .height(18.dp)
                            .background(
                                color = if (index < lit) tint else TextOnDarkMuted.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(3.dp)
                            )
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextOnDarkMuted,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
    }
}
