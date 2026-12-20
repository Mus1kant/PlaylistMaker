package com.example.androidiscool.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val PlaylistBlue = Color(0xFF3772E7)
val PlaylistInk = Color(0xFF1A1B22)
val PlaylistGray = Color(0xFFAEAFB4)
val SearchBackground = Color(0xFFE6E8EB)
val LocalDarkTheme = staticCompositionLocalOf { false }

@Composable
fun AndroidIsCoolTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) darkColorScheme(
                primary = PlaylistBlue,
                primaryContainer = PlaylistInk,
                onPrimary = Color.White,
                background = PlaylistInk,
                surface = PlaylistInk,
                onSurface = Color.White,
                onBackground = Color.White,
                surfaceVariant = SearchBackground,
                onSurfaceVariant = Color.Black,
                secondaryContainer = Color.White.copy(alpha = 0.25f),
                outline = PlaylistGray
            ) else lightColorScheme(
                primary = PlaylistBlue,
                primaryContainer = PlaylistBlue,
                onPrimary = Color.White,
                background = Color.White,
                surface = Color.White,
                onSurface = PlaylistInk,
                onBackground = PlaylistInk,
                surfaceVariant = SearchBackground,
                onSurfaceVariant = Color.Black,
                secondaryContainer = PlaylistInk.copy(alpha = 0.25f),
                outline = PlaylistGray
            ),
            typography = Typography,
            content = content
        )
    }
}
