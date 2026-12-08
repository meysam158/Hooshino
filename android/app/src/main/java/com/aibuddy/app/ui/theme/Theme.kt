package com.aibuddy.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val AiBuddyLightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = PureWhite,
    primaryContainer = LightGreen,
    onPrimaryContainer = DeepForestGreen,
    secondary = BuddyPurple,
    onSecondary = PureWhite,
    secondaryContainer = BuddyPurpleSoft,
    onSecondaryContainer = BuddyPurpleDark,
    tertiary = RewardGold,
    onTertiary = DeepForestGreen,
    tertiaryContainer = RewardGoldSoft,
    onTertiaryContainer = DeepForestGreen,
    background = WarmCream,
    onBackground = TextPrimary,
    surface = WarmCreamSurface,
    onSurface = TextPrimary,
    surfaceVariant = PureWhite,
    onSurfaceVariant = TextSecondary,
    outline = CardBorder,
    error = HeartRed,
    onError = PureWhite
)

val AiBuddyShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun AiBuddyTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = AiBuddyLightColorScheme,
            typography = AiBuddyTypography,
            shapes = AiBuddyShapes,
            content = content
        )
    }
}
