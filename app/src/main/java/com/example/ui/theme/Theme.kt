package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = IslamicGold,
    onPrimary = ObsidianBlack,
    primaryContainer = IslamicGreenMedium,
    onPrimaryContainer = TextCream,
    secondary = IslamicGreenLight,
    onSecondary = TextCream,
    tertiary = IslamicGoldLight,
    onTertiary = IslamicGoldDark,
    background = ObsidianBlack,
    surface = DarkCardBg,
    onBackground = TextCream,
    onSurface = TextCream,
    surfaceVariant = DarkCardBgElevated,
    onSurfaceVariant = TextSubDark,
    outline = CharcoalGrey
)

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit,
) {
    // We intentionally force a solid Luxury Dark Islamic Theme (Gold, Deep Green, Obsidian Black)
    // to give it a cinematic, premium editing look (CapCut stylised) and prevent wallpaper color mismatches.
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
