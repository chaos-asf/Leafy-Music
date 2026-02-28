package com.example.leafymusic.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.leafymusic.ui.components.FastScroller
import com.example.leafymusic.ui.components.EmptyState
import com.example.leafymusic.ui.components.SongItem
import com.example.leafymusic.ui.theme.Spacing
import com.example.leafymusic.ui.viewmodel.PlaybackViewModel
import com.example.leafymusic.ui.viewmodel.SongsViewModel
import kotlinx.coroutines.launch

/**
 * Songs tab — LazyColumn with fast scroller (no letter labels).
 * Delegates playback to [PlaybackViewModel].
 */
@Composable
fun SongsScreen(
    playbackViewModel: PlaybackViewModel,
    modifier: Modifier = Modifier,
    songsViewModel: SongsViewModel = viewModel(),
) {
    val songs by songsViewModel.songs.collectAsState()
    val isLoading by songsViewModel.isLoading.collectAsState()
    val error by songsViewModel.error.collectAsState()
    val currentSong by playbackViewModel.currentSong.collectAsState()
    val isPlaying by playbackViewModel.isPlaying.collectAsState()

    var hasPermission by remember { mutableStateOf(false) }
    var permissionDenied by remember { mutableStateOf(false) }

    val requiredPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        permissionDenied = !granted
        if (granted) songsViewModel.loadSongs()
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(requiredPermission)
    }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    when {
        isLoading -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    modifier = Modifier.size(32.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 2.5.dp,
                )
            }
        }

        permissionDenied && !hasPermission -> {
            EmptyState(
                icon = Icons.Rounded.FolderOpen,
                title = "Permission needed",
                subtitle = "Leafy needs access to your music\nto show your library",
                actionLabel = "Grant Access",
                onAction = { permissionLauncher.launch(requiredPermission) },
                modifier = modifier,
            )
        }

        error != null -> {
            EmptyState(
                icon = Icons.Rounded.MusicNote,
                title = "Something went wrong",
                subtitle = error ?: "Unable to load your songs",
                actionLabel = "Retry",
                onAction = { songsViewModel.loadSongs() },
                modifier = modifier,
            )
        }

        hasPermission && songs.isEmpty() && !isLoading -> {
            EmptyState(
                icon = Icons.Rounded.MusicNote,
                title = "No songs found",
                subtitle = "Your device doesn't seem to have\nany music files yet",
                modifier = modifier,
            )
        }

        songs.isNotEmpty() -> {
            Box(modifier = modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = Spacing.screenHorizontal,
                        end = Spacing.screenHorizontal + 24.dp, // room for scroller
                        top = Spacing.md,
                        bottom = Spacing.xxxl,
                    ),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md),
                ) {
                    itemsIndexed(
                        items = songs,
                        key = { _, song -> song.id },
                    ) { index, song ->
                        SongItem(
                            song = song,
                            isCurrentlyPlaying = song.id == currentSong?.id,
                            isPlaying = isPlaying,
                            onClick = {
                                playbackViewModel.playSongFromList(songs, index)
                            },
                        )
                    }
                }

                // Fast scroller — no letters, fraction-based
                FastScroller(
                    onPositionSelected = { fraction ->
                        val targetIndex = (fraction * songs.size).toInt()
                            .coerceIn(0, (songs.size - 1).coerceAtLeast(0))
                        coroutineScope.launch {
                            listState.scrollToItem(targetIndex)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 4.dp, top = Spacing.md, bottom = Spacing.xxxl),
                )
            }
        }
    }
}
