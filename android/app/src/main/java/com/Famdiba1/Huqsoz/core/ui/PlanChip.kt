package com.Famdiba1.Huqsoz.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.Famdiba1.Huqsoz.R
import com.Famdiba1.Huqsoz.core.theme.Pistachio
import com.Famdiba1.Huqsoz.core.theme.TextOnDark
import com.Famdiba1.Huqsoz.domain.model.Flavour

@Composable
fun PlanChip(
    flavour: Flavour,
    filled: Int,
    quota: Int,
    patterns: Boolean,
    modifier: Modifier = Modifier
) {
    val tint = flavourColour(flavour)
    val complete = filled >= quota
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .height(32.dp)
            .background(tint.copy(alpha = if (complete) 0.34f else 0.16f), shape)
            .border(1.dp, tint.copy(alpha = 0.7f), shape)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(12.dp)) {
            val radius = size.minDimension / 2f
            drawCircle(color = tint, radius = radius)
            if (patterns) {
                when (flavour) {
                    Flavour.RASPBERRY -> {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = radius * 0.34f,
                            center = Offset(size.width * 0.5f, size.height * 0.5f)
                        )
                    }
                    Flavour.PISTACHIO -> {
                        drawLine(
                            color = Color.White.copy(alpha = 0.85f),
                            start = Offset(0f, size.height),
                            end = Offset(size.width, 0f),
                            strokeWidth = radius * 0.45f
                        )
                    }
                    Flavour.VANILLA -> Unit
                }
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(R.string.quota_fmt, filled, quota),
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp),
            color = if (complete) Pistachio else TextOnDark,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        )
    }
}
