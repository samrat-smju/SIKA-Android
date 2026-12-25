package com.samrat.sika.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Violet = Color(0xFF7668F2)
private val Blue = Color(0xFF3679E8)
private val Mint = Color(0xFF119B83)

@Composable
fun SikaTheme(
    themeMode: String,
    accent: String,
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val primary = when (accent) {
        "blue" -> Blue
        "mint" -> Mint
        else -> Violet
    }
    val colors = if (dark) {
        darkColorScheme(
            primary = primary,
            secondary = Color(0xFFB7AEFF),
            background = Color(0xFF10111B),
            surface = Color(0xFF191B29),
        )
    } else {
        lightColorScheme(
            primary = primary,
            secondary = Color(0xFF5145B9),
            background = Color(0xFFF6F5FC),
            surface = Color.White,
        )
    }
    MaterialTheme(colorScheme = colors, content = content)
}
