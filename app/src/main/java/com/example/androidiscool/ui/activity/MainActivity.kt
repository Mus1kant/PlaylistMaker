package com.example.androidiscool.ui.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.androidiscool.ui.theme.AndroidIsCoolTheme
import androidx.navigation.compose.rememberNavController
import com.example.androidiscool.ui.navigation.PlaylistHost
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat
import com.example.androidiscool.ui.view_model.SettingsViewModel
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val settingsViewModel: SettingsViewModel by viewModel()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val savedTheme by settingsViewModel.isDarkTheme.collectAsState()
            val darkTheme = savedTheme ?: return@setContent
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
            AndroidIsCoolTheme(darkTheme = darkTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PlaylistHost(navController = rememberNavController(), darkTheme = darkTheme,
                        onThemeChange = settingsViewModel::setDarkTheme)
                }
            }
        }
    }
}
