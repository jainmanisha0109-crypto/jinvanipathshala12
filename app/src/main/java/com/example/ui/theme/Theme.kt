package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val JinVaniLightColorScheme = lightColorScheme(
    primary = SaffronPrimary,
    onPrimary = PureWhite,
    primaryContainer = SaffronSoftTile,
    onPrimaryContainer = SaffronDeep,
    secondary = GoldAccent,
    onSecondary = PureWhite,
    secondaryContainer = GoldPillBg,
    onSecondaryContainer = GoldAccent,
    tertiary = AuspiciousGreen,
    onTertiary = PureWhite,
    tertiaryContainer = AuspiciousGreenBg,
    onTertiaryContainer = AuspiciousGreen,
    background = CreamBackground,
    onBackground = DeepInk,
    surface = PureWhite,
    onSurface = DeepInk,
    surfaceVariant = NeutralTileBg,
    onSurfaceVariant = MutedStone,
    outline = CardBorderWarm,
    outlineVariant = GoldBorder,
    error = ErrorCrimson,
    onError = PureWhite,
    errorContainer = ErrorCrimsonBg,
    onErrorContainer = ErrorCrimson
)

val JinVaniShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun JinVaniPathshalaTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JinVaniLightColorScheme,
        typography = JinVaniTypography,
        shapes = JinVaniShapes,
        content = content
    )
}
