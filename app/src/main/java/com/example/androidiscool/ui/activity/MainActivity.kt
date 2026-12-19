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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AndroidIsCoolTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PlaylistHost(navController = rememberNavController())
                }
            }
        }
    }
}
