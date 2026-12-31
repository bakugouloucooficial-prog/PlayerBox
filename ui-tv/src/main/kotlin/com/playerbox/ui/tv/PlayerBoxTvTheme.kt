package com.playerbox.ui.tv

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Typography
import androidx.tv.material3.darkColorScheme
import com.playerbox.core.design.PbColors

private val Colors = darkColorScheme(
    primary = PbColors.Purple,
    onPrimary = PbColors.OnDark,
    primaryContainer = PbColors.PurpleDark,
    onPrimaryContainer = PbColors.OnDark,
    secondary = PbColors.PurpleLight,
    onSecondary = PbColors.Background,
    background = PbColors.Background,
    onBackground = PbColors.OnDark,
    surface = PbColors.Surface,
    onSurface = PbColors.OnDark,
    surfaceVariant = PbColors.SurfaceVariant,
    onSurfaceVariant = PbColors.OnDarkMuted,
    border = PbColors.Outline,
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 40.sp, lineHeight = 48.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.Normal),
)

@Composable
fun PlayerBoxTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colors,
        typography = AppTypography,
        content = content,
    )
}
