package com.yatrasetu.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.yatrasetu.app.domain.model.AppLanguage
import com.yatrasetu.app.ui.i18n.LocalAppLanguage
import com.yatrasetu.app.ui.i18n.LocalAppStrings
import com.yatrasetu.app.ui.i18n.stringsFor

val LocalIsDarkTheme = compositionLocalOf { false }
val LocalIsLargeText = compositionLocalOf { false }

private val SacredLightScheme = lightColorScheme(
    primary = SacredSaffron,
    onPrimary = PureWhite,
    primaryContainer = ApricotCircleTint,
    onPrimaryContainer = SacredSaffronDeep,

    secondary = DeepTempleTerracotta,
    onSecondary = PureWhite,
    secondaryContainer = TerracottaTint,
    onSecondaryContainer = DeepTerracottaDark,

    tertiary = SacredForestJade,
    onTertiary = PureWhite,
    tertiaryContainer = JadeTint,
    onTertiaryContainer = SacredForestJade,

    background = WarmSandstoneIvory,
    onBackground = CharcoalInk,

    surface = PureAlabaster,
    onSurface = CharcoalInk,
    surfaceVariant = WarmLimestone,
    onSurfaceVariant = WarmSlate,

    outline = HairlineWarmStone,
    outlineVariant = HairlineWarmStone,

    error = VermilionCrimson,
    onError = PureWhite,
    errorContainer = CrimsonTint,
    onErrorContainer = VermilionCrimson
)

private val SacredDarkScheme = darkColorScheme(
    primary = Color(0xFFFB923C),
    onPrimary = Color(0xFF1F1308),
    primaryContainer = Color(0xFF3A2411),
    onPrimaryContainer = Color(0xFFFED7AA),

    secondary = Color(0xFFA78BFA),
    onSecondary = Color(0xFF1C1033),
    secondaryContainer = Color(0xFF2D214D),
    onSecondaryContainer = Color(0xFFEDE9FE),

    tertiary = Color(0xFF34D399),
    onTertiary = Color(0xFF06291C),
    tertiaryContainer = Color(0xFF113828),
    onTertiaryContainer = Color(0xFFA7F3D0),

    background = DarkCanvasBg,
    onBackground = DarkInkPrimary,

    surface = DarkCardSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkElevatedTrack,
    onSurfaceVariant = DarkInkSecondary,

    outline = DarkHairline,
    outlineVariant = DarkHairline,

    error = Color(0xFFF87171),
    onError = Color(0xFF2B0B0B),
    errorContainer = Color(0xFF451919),
    onErrorContainer = Color(0xFFFECACA)
)

@Composable
fun YatraSetuTheme(
    darkTheme: Boolean = false,
    largeText: Boolean = false,
    language: AppLanguage = AppLanguage.ENGLISH,
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) SacredDarkScheme else SacredLightScheme
    val typography = buildYatraTypography(if (largeText) 1.20f else 1f)
    val appStrings = stringsFor(language)
    CompositionLocalProvider(
        LocalIsDarkTheme provides darkTheme,
        LocalIsLargeText provides largeText,
        LocalAppLanguage provides language,
        LocalAppStrings provides appStrings
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = typography,
            shapes = YatraShapes,
            content = content
        )
    }
}
