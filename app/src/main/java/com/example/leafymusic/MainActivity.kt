package com.example.leafymusic

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.leafymusic.service.MusicService
import com.example.leafymusic.ui.LeafyApp
import com.example.leafymusic.ui.theme.LeafyMusicTheme
import com.example.leafymusic.ui.theme.ThemeManager
import com.example.leafymusic.ui.viewmodel.PlaybackViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Start the MusicService so MediaSession is ready
        startService(Intent(this, MusicService::class.java))

        setContent {
            val themeManager: ThemeManager = viewModel()
            val playbackViewModel: PlaybackViewModel = viewModel()
            val themeMode by themeManager.themeMode.collectAsState()
            val accentColor by themeManager.accentColor.collectAsState()

            LeafyMusicTheme(
                themeMode = themeMode,
                accentColor = accentColor,
            ) {
                LeafyApp(
                    playbackViewModel = playbackViewModel,
                    currentThemeMode = themeMode,
                    currentAccentColor = accentColor,
                    onThemeModeChanged = themeManager::setThemeMode,
                    onAccentColorChanged = themeManager::setAccentColor,
                )
            }
        }
    }
}