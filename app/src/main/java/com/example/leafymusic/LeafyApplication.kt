package com.example.leafymusic

import android.app.Application
import com.example.leafymusic.data.player.PlayerManager

/**
 * Application-level singleton holder for shared services.
 *
 * The [PlayerManager] is created once here so both [MusicService]
 * and ViewModels use the same ExoPlayer instance. This prevents
 * the dual-instance bug where Service and ViewModel had separate players.
 */
class LeafyApplication : Application() {

    /** Single PlayerManager instance shared across the entire app. */
    lateinit var playerManager: PlayerManager
        private set

    override fun onCreate() {
        super.onCreate()
        playerManager = PlayerManager(this)
        playerManager.initialize()
    }
}
