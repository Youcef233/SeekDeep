package com.seekdeep.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object SeekDeepColors {
    val Background = Color(0xFF0B1020)
    val Surface = Color(0xFF131B2E)
    val SurfaceVariant = Color(0xFF1B2540)
    val Border = Color(0xFF283558)
    val Primary = Color(0xFF4D6BFE)
    val PrimarySoft = Color(0xFF1E2D5E)
    val TextPrimary = Color(0xFFF1F5FF)
    val TextSecondary = Color(0xFF9AA8C7)
    val ErrorBg = Color(0xFF3A1D24)
    val ErrorBorder = Color(0xFF8E3B4B)
    val ErrorText = Color(0xFFFFB4BF)
    val UserBubble = Color(0xFF4D6BFE)
    val Success = Color(0xFF35C28D)
}

private val DarkColorScheme = darkColorScheme(
    primary = SeekDeepColors.Primary,
    onPrimary = Color.White,
    primaryContainer = SeekDeepColors.PrimarySoft,
    onPrimaryContainer = SeekDeepColors.TextPrimary,
    secondary = Color(0xFF7C9BFF),
    onSecondary = Color(0xFF0B1020),
    background = SeekDeepColors.Background,
    onBackground = SeekDeepColors.TextPrimary,
    surface = SeekDeepColors.Surface,
    onSurface = SeekDeepColors.TextPrimary,
    surfaceVariant = SeekDeepColors.SurfaceVariant,
    onSurfaceVariant = SeekDeepColors.TextSecondary,
    outline = SeekDeepColors.Border,
    error = Color(0xFFFF6B81),
    onError = Color.White
)

private val SeekDeepTypography = Typography(
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        color = SeekDeepColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        color = SeekDeepColors.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 24.sp,
        color = SeekDeepColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        color = SeekDeepColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = SeekDeepColors.TextSecondary
    )
)

@Composable
fun SeekDeepTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = SeekDeepTypography,
        content = content
    )
}
