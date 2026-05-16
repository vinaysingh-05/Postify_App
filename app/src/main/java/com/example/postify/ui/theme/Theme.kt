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

// Premium Palette
val PostifyBlue = Color(0xFF3FACEB) // Ocean blue neon
val CyanGlow = Color(0xFF00FFFF)
val SoftBlue = Color(0xFF60A5FA)
val DeepBlack = Color(0xFF000000)

// Legacy compatibility
val Indigo500 = Color(0xFF6366F1)

private val LightColorScheme = lightColorScheme(
    primary = PostifyBlue,
    onPrimary = White,
    background = White,
    surface = White,
    onBackground = Color(0xFF0F172A), 
    onSurface = Color(0xFF0F172A),
    secondary = SoftBlue,
    outline = Gray200
)

private val DarkColorScheme = darkColorScheme(
    primary = PostifyBlue,
    onPrimary = White,
    background = DeepBlack,
    surface = Color(0xFF000000), 
    onBackground = White,
    onSurface = White,
    secondary = CyanGlow,
    outline = Gray700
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

    // Using target scheme directly to avoid any potential animation issues during startup
    MaterialTheme(
        colorScheme = targetColorScheme,
        typography = PostifyTypography,
        content = content,
    )
}
