package com.example.jarvis.feature.hud

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object JarvisColors {
    val PureBlack = Color(0xFF000000)
    val PanelDark = Color(0xFF070E14)
    val CardSurface = Color(0xFF0A141D)
    val CyanGlow = Color(0xFF00F0FF)
    val ElectricBlue = Color(0xFF0077FF)
    val MintActive = Color(0xFF00FFAA)
    val BorderDim = Color(0xFF14384A)
    val TextPrimary = Color(0xFFE6FAFF)
    val TextMuted = Color(0xFF7CA3B3)
}

private val JarvisDarkScheme = darkColorScheme(
    primary = JarvisColors.CyanGlow,
    secondary = JarvisColors.ElectricBlue,
    background = JarvisColors.PureBlack,
    surface = JarvisColors.PanelDark,
    onPrimary = JarvisColors.PureBlack,
    onBackground = JarvisColors.TextPrimary,
    onSurface = JarvisColors.TextPrimary
)

@Composable
fun JarvisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = JarvisDarkScheme,
        content = content
    )
}
