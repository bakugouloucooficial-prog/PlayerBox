package com.playerbox.ui.mobile

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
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
    outline = PbColors.Outline,
)

private val AppTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
)

@Composable
fun PlayerBoxMobileTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colors,
        typography = AppTypography,
        content = content,
    )
}
