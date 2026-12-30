package com.example.slate.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.example.slate.domain.settings.ThemeMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val SquareShape = CutCornerShape(0.dp)

private val SquareShapes = Shapes(
    extraSmall = SquareShape,
    small = SquareShape,
    medium = SquareShape,
    large = SquareShape,
    extraLarge = SquareShape
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF6750A4),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9DDFF),
    onPrimaryContainer = Color(0xFF24134C),
    background = Color(0xFFFAF9FC),
    onBackground = Color(0xFF24222A),
    surface = Color(0xFFFAF9FC),
    onSurface = Color(0xFF24222A),
    onSurfaceVariant = Color(0xFF625E6B),
    surfaceContainer = Color(0xFFF0EEF5),
    surfaceContainerHigh = Color(0xFFEAE7F0),
    outline = Color(0xFF807B88),
    outlineVariant = Color(0xFFDDD9E4)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFE9DDFF),
    background = Color(0xFF19171E),
    onBackground = Color(0xFFE8E2EC),
    surface = Color(0xFF19171E),
    onSurface = Color(0xFFE8E2EC),
    onSurfaceVariant = Color(0xFFCAC4D0),
    surfaceContainer = Color(0xFF26232D),
    surfaceContainerHigh = Color(0xFF302C37),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F)
)

@Composable
fun SlateTheme(themeMode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        shapes = SquareShapes,
        content = content
    )
}
