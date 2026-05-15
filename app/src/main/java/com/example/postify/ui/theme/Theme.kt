package com.example.postify.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.postify.viewmodel.AppTheme

// Generic Colors
val White = Color(0xFFFFFFFF)
val Black = Color(0xFF000000)
val Red500 = Color(0xFFEF4444)
val Gray50 = Color(0xFFF9FAFB)
val Gray100 = Color(0xFFF3F4F6)
val Gray200 = Color(0xFFE5E7EB)
val Gray400 = Color(0xFF9CA3AF)
val Gray500 = Color(0xFF6B7280)
val Gray700 = Color(0xFF374151)

// Existing Blue Theme Color (Keeping exact current blue)
val PostifyBlue = Color(0xFF3FACEB)

// Legacy compatibility
val Indigo500 = Color(0xFF6366F1)

private val LightColorScheme = lightColorScheme(
    primary = PostifyBlue,
    onPrimary = White,
    background = White,
    surface = White,
    onBackground = Black,
    onSurface = Black
)

private val DarkColorScheme = darkColorScheme(
    primary = PostifyBlue,
    onPrimary = White,
    background = Black,
    surface = Black,
    onBackground = White,
    onSurface = White
)

@Composable
fun PostifyTheme(
    appTheme: AppTheme = AppTheme.LIGHT,
    content: @Composable () -> Unit
) {
    val targetColorScheme = when (appTheme) {
        AppTheme.LIGHT -> LightColorScheme
        AppTheme.DARK  -> DarkColorScheme
    }

    val animatedColorScheme = targetColorScheme.copy(
        primary = animateColorAsState(targetColorScheme.primary, tween(500)).value,
        onPrimary = animateColorAsState(targetColorScheme.onPrimary, tween(500)).value,
        background = animateColorAsState(targetColorScheme.background, tween(500)).value,
        onBackground = animateColorAsState(targetColorScheme.onBackground, tween(500)).value,
        surface = animateColorAsState(targetColorScheme.surface, tween(500)).value,
        onSurface = animateColorAsState(targetColorScheme.onSurface, tween(500)).value,
        surfaceVariant = animateColorAsState(targetColorScheme.surfaceVariant, tween(500)).value,
        onSurfaceVariant = animateColorAsState(targetColorScheme.onSurfaceVariant, tween(500)).value,
    )

    MaterialTheme(
        colorScheme = animatedColorScheme,
        typography = PostifyTypography,
        content = content,
    )
}
