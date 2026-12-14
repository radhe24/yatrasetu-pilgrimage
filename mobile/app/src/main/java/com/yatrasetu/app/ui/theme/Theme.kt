package com.yatrasetu.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val SacredEditorialLightScheme = lightColorScheme(
    primary = DeepTempleTerracotta,
    onPrimary = PureAlabaster,
    primaryContainer = TerracottaTint,
    onPrimaryContainer = DeepTerracottaDark,

    secondary = SacredForestJade,
    onSecondary = PureAlabaster,
    secondaryContainer = JadeTint,
    onSecondaryContainer = SacredForestJade,

    tertiary = BurnishedBrassGold,
    onTertiary = CharcoalInk,
    tertiaryContainer = BrassTint,
    onTertiaryContainer = CharcoalInk,

    background = WarmSandstoneIvory,
    onBackground = CharcoalInk,

    surface = PureAlabaster,
    onSurface = CharcoalInk,
    surfaceVariant = WarmLimestone,
    onSurfaceVariant = WarmSlate,

    outline = HairlineWarmStone,
    outlineVariant = HairlineWarmStone,

    error = VermilionCrimson,
    onError = PureAlabaster,
    errorContainer = CrimsonTint,
    onErrorContainer = VermilionCrimson
)

@Composable
fun YatraSetuTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SacredEditorialLightScheme,
        typography = YatraTypography,
        shapes = YatraShapes,
        content = content
    )
}
