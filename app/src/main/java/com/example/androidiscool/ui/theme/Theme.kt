package com.example.androidiscool.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PlaylistBlue = Color(0xFF3772E7)
val PlaylistInk = Color(0xFF1A1B22)
val PlaylistGray = Color(0xFFAEAFB4)
val SearchBackground = Color(0xFFE6E8EB)

@Composable
fun AndroidIsCoolTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PlaylistBlue,
            background = Color.White,
            surface = Color.White,
            onSurface = PlaylistInk,
            onBackground = PlaylistInk,
            outline = PlaylistGray
        ),
        typography = Typography,
        content = content
    )
}
