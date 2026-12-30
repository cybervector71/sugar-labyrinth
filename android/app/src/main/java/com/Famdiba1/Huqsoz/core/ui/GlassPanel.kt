package com.Famdiba1.Huqsoz.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.Famdiba1.Huqsoz.core.theme.Copper
import com.Famdiba1.Huqsoz.core.theme.GlassOnLight
import com.Famdiba1.Huqsoz.core.theme.HairlineLight
import com.Famdiba1.Huqsoz.core.theme.Raspberry

@Composable
fun GlassPanel(
    modifier: Modifier = Modifier,
    fill: Color = GlassOnLight,
    outline: Color = HairlineLight,
    radius: Dp = 24.dp,
    elevation: Dp = 6.dp,
    inner: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    Column(
        modifier = modifier
            .shadow(elevation, shape, ambientColor = Copper, spotColor = Raspberry)
            .background(fill, shape)
            .border(1.5.dp, outline, shape)
            .padding(inner),
        content = content
    )
}
