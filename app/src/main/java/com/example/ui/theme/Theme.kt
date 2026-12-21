package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RevelacionColorScheme = darkColorScheme(
    primary = RevelationGold,
    onPrimary = ObsidianNight,
    primaryContainer = DeepBurnishedGold,
    onPrimaryContainer = RadiantCreamGold,
    secondary = CelestialMist,
    onSecondary = ObsidianNight,
    secondaryContainer = CelestialMistDark,
    onSecondaryContainer = ParchmentIvory,
    tertiary = AmberEmber,
    onTertiary = ObsidianNight,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = RadiantCreamGold,
    background = ObsidianNight,
    onBackground = ParchmentIvory,
    surface = SlateSanctuary,
    onSurface = ParchmentIvory,
    surfaceVariant = StoneAltar,
    onSurfaceVariant = WarmStoneText,
    surfaceContainerLowest = ObsidianNight,
    surfaceContainerLow = SlateSanctuary,
    surfaceContainer = StoneAltar,
    surfaceContainerHigh = StoneElevated,
    outline = StoneOutline,
    outlineVariant = StoneOutlineSubtle,
    error = CrimsonSoft,
    onError = ObsidianNight,
    errorContainer = CrimsonContainer,
    onErrorContainer = ParchmentIvory
)

val RevelacionShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RevelacionTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RevelacionColorScheme,
        typography = Typography,
        shapes = RevelacionShapes,
        content = content
    )
}
