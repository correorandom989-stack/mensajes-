package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class ExtendedColors(
    val chatBubble: Color,
    val chatBubbleBorder: Color,
    val whatsAppAccent: Color,
    val favoriteStar: Color
)

val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        chatBubble = ChatBubbleLight,
        chatBubbleBorder = ChatBubbleBorderLight,
        whatsAppAccent = WhatsAppBrandGreen,
        favoriteStar = FavoriteGold
    )
}

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = TealSecondary,
    onSecondary = TealOnSecondary,
    secondaryContainer = TealSecondaryContainer,
    onSecondaryContainer = TealOnSecondaryContainer,
    tertiary = CoralTertiary,
    onTertiary = CoralOnTertiary,
    tertiaryContainer = CoralTertiaryContainer,
    onTertiaryContainer = CoralOnTertiaryContainer,
    background = AlabasterBackground,
    onBackground = InkOnBackground,
    surface = AlabasterSurface,
    onSurface = InkOnSurface,
    surfaceVariant = SoftSageSurfaceVariant,
    onSurfaceVariant = SageMutedOnSurfaceVariant,
    outline = SageOutline,
    outlineVariant = SageOutlineVariant,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight
)

private val DarkColorScheme = darkColorScheme(
    primary = MintDarkPrimary,
    onPrimary = ForestDarkOnPrimary,
    primaryContainer = ForestDarkPrimaryContainer,
    onPrimaryContainer = MintDarkOnPrimaryContainer,
    secondary = AquaDarkSecondary,
    onSecondary = DeepTealOnSecondary,
    secondaryContainer = DeepTealSecondaryContainer,
    onSecondaryContainer = AquaOnSecondaryContainer,
    tertiary = PeachDarkTertiary,
    onTertiary = DeepCoralOnTertiary,
    tertiaryContainer = DeepCoralTertiaryContainer,
    onTertiaryContainer = PeachOnTertiaryContainer,
    background = ObsidianBackground,
    onBackground = MistOnBackground,
    surface = ObsidianSurface,
    onSurface = MistOnSurface,
    surfaceVariant = DarkSageSurfaceVariant,
    onSurfaceVariant = DarkSageOnSurfaceVariant,
    outline = DarkSageOutline,
    outlineVariant = DarkSageOutlineVariant,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MensajeYaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        ExtendedColors(
            chatBubble = ChatBubbleDark,
            chatBubbleBorder = ChatBubbleBorderDark,
            whatsAppAccent = MintDarkPrimary,
            favoriteStar = FavoriteGold
        )
    } else {
        ExtendedColors(
            chatBubble = ChatBubbleLight,
            chatBubbleBorder = ChatBubbleBorderLight,
            whatsAppAccent = WhatsAppBrandGreen,
            favoriteStar = FavoriteGold
        )
    }

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
