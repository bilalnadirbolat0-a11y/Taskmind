package com.taskmind.app.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Bg = Color(0xFF0B0712)
val Card = Color(0xFF181025)
val Purple = Color(0xFF9B5CFF)
val PurpleSoft = Color(0xFFC9A8FF)

private val scheme = darkColorScheme(
    primary = Purple, onPrimary = Color.White,
    background = Bg, onBackground = Color(0xFFEDE6F7),
    surface = Card, onSurface = Color(0xFFEDE6F7),
    surfaceVariant = Color(0xFF241838), onSurfaceVariant = Color(0xFFB9AACF),
    secondary = PurpleSoft
)

@Composable
fun TaskmindTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = scheme, content = content)
