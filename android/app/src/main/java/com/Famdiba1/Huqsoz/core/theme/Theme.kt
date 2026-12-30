package com.Famdiba1.Huqsoz.core.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FactoryScheme = lightColorScheme(
    primary = Raspberry,
    onPrimary = Vanilla,
    primaryContainer = SurfaceChip,
    onPrimaryContainer = RaspberryDeep,
    secondary = Pistachio,
    onSecondary = BackgroundDeep,
    secondaryContainer = MintWash,
    onSecondaryContainer = CopperDark,
    tertiary = Copper,
    onTertiary = Vanilla,
    tertiaryContainer = CopperLight,
    onTertiaryContainer = BackgroundDeep,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceTint,
    onSurfaceVariant = TextSecondary,
    outline = Copper,
    outlineVariant = HairlineLight,
    error = Warning,
    onError = BackgroundDeep,
    scrim = BackgroundDeep
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FactoryScheme,
        typography = AppTypography,
        content = content
    )
}
