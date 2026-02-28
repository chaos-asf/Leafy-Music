package com.example.leafymusic.service

import android.app.PendingIntent
import android.content.Intent
import android.media.audiofx.AudioEffect
import androidx.annotation.OptIn
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.leafymusic.LeafyApplication
import com.example.leafymusic.MainActivity

/**
 * Foreground service for background music playback.
 *
 * Uses the shared [PlayerManager] singleton from [LeafyApplication]
 * so that UI and service operate on the same ExoPlayer instance.
 *
 * Inspired by Gramophone's GramophonePlaybackService:
 * - PendingIntent session activity → tap notification to return to app
 * - Audio session broadcast → opens/closes for system equalizer
 * - MediaMetadata set on each MediaItem in PlaybackViewModel.playSongFromList
 *   → notifications show title, artist, album, artwork automatically
 */
class MusicService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private var lastAudioSessionId = 0

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        val app = application as LeafyApplication
        val player = app.playerManager.exoPlayer ?: return

        // Session activity — tapping notification returns to MainActivity
        val sessionActivity = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivity)
            .setCallback(LeafyMediaSessionCallback())
            .build()

        // Broadcast audio session for system equalizer (like Gramophone)
        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                broadcastAudioSessionClose()
                lastAudioSessionId = audioSessionId
                broadcastAudioSessionOpen()
            }
        })

        // Initial audio session broadcast
        val sessionId = player.audioSessionId
        if (sessionId != 0) {
            lastAudioSessionId = sessionId
            broadcastAudioSessionOpen()
        }
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onDestroy() {
        broadcastAudioSessionClose()
        mediaSession?.run { release() }
        mediaSession = null
        super.onDestroy()
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null || !player.playWhenReady || player.mediaItemCount == 0) {
            stopSelf()
        }
        super.onTaskRemoved(rootIntent)
    }

    /**
     * Broadcasts ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION so system equalizers
     * (Vivo, Samsung, etc.) can attach to our audio session.
     * Copied from Gramophone's broadcastAudioSession() pattern.
     */
    private fun broadcastAudioSessionOpen() {
        if (lastAudioSessionId != 0) {
            sendBroadcast(
                Intent(AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION).apply {
                    putExtra(AudioEffect.EXTRA_PACKAGE_NAME, packageName)
                    putExtra(AudioEffect.EXTRA_AUDIO_SESSION, lastAudioSessionId)
                    putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC)
                }
            )
        }
    }

    private fun broadcastAudioSessionClose() {
        if (lastAudioSessionId != 0) {
            sendBroadcast(
                Intent(AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION).apply {
                    putExtra(AudioEffect.EXTRA_PACKAGE_NAME, packageName)
                    putExtra(AudioEffect.EXTRA_AUDIO_SESSION, lastAudioSessionId)
                }
            )
            lastAudioSessionId = 0
        }
    }

    private inner class LeafyMediaSessionCallback : MediaSession.Callback
}
