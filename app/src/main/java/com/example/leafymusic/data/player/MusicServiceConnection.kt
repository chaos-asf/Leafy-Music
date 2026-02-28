package com.example.leafymusic.data.player

import android.content.ComponentName
import android.content.Context
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.leafymusic.service.MusicService
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Manages the connection between the app (Activity/ViewModel) and [MusicService].
 *
 * Uses Media3's [MediaController] to communicate with the service's [MediaSession].
 * This is the recommended approach for cross-process (or same-process) control:
 * - The controller mirrors the session's player state automatically
 * - Standard transport controls (play, pause, next, etc.) work out of the box
 * - No manual binding/unbinding — Media3 handles the connection lifecycle
 *
 * Usage:
 * ```kotlin
 * // In ViewModel or Activity
 * val connection = MusicServiceConnection()
 * connection.connect(context)
 *
 * // Observe the controller
 * connection.mediaController.collect { controller ->
 *     controller?.play()
 * }
 *
 * // Clean up
 * connection.disconnect()
 * ```
 */
class MusicServiceConnection {

    private var controllerFuture: ListenableFuture<MediaController>? = null

    private val _mediaController = MutableStateFlow<MediaController?>(null)

    /** Observable [MediaController] — null until connected. */
    val mediaController: StateFlow<MediaController?> = _mediaController.asStateFlow()

    /** Whether we currently have an active connection. */
    val isConnected: Boolean
        get() = _mediaController.value != null

    /**
     * Connects to [MusicService]'s MediaSession.
     *
     * @param context Application or Activity context
     */
    fun connect(context: Context) {
        if (controllerFuture != null) return // already connecting / connected

        val sessionToken = SessionToken(
            context,
            ComponentName(context, MusicService::class.java),
        )

        val future = MediaController.Builder(context, sessionToken).buildAsync()
        controllerFuture = future

        future.addListener(
            {
                try {
                    _mediaController.value = future.get()
                } catch (e: Exception) {
                    _mediaController.value = null
                }
            },
            MoreExecutors.directExecutor(),
        )
    }

    /**
     * Disconnects from the service and releases the controller.
     * Call in Activity.onDestroy or ViewModel.onCleared.
     */
    fun disconnect() {
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        _mediaController.value = null
    }
}
