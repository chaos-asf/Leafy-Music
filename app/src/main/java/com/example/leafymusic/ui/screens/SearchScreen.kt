package com.example.leafymusic.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.leafymusic.ui.components.EmptyState
import com.example.leafymusic.ui.components.SongItem
import com.example.leafymusic.ui.theme.Spacing
import com.example.leafymusic.ui.viewmodel.PlaybackViewModel
import com.example.leafymusic.ui.viewmodel.SearchViewModel

/**
 * Search screen — search songs by title or artist.
 */
@Composable
fun SearchScreen(
    playbackViewModel: PlaybackViewModel,
    onBack: () -> Unit,
    searchViewModel: SearchViewModel = viewModel(),
) {
    val query by searchViewModel.query.collectAsState()
    val results by searchViewModel.results.collectAsState()
    val currentSong by playbackViewModel.currentSong.collectAsState()
    val isPlaying by playbackViewModel.isPlaying.collectAsState()

    LaunchedEffect(Unit) { searchViewModel.loadSongs() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = Spacing.xxl),
    ) {
        // Search field
        OutlinedTextField(
            value = query,
            onValueChange = { searchViewModel.setQuery(it) },
            placeholder = {
                Text(
                    "Search songs or artists...",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(Spacing.cardRadius),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screenHorizontal),
        )

        if (query.isNotEmpty() && results.isEmpty()) {
            EmptyState(
                icon = Icons.Rounded.Search,
                title = "No results",
                subtitle = "Try a different search term",
            )
        } else if (results.isNotEmpty()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = Spacing.screenHorizontal,
                    end = Spacing.screenHorizontal,
                    top = Spacing.md,
                    bottom = Spacing.xxxl,
                ),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                itemsIndexed(
                    items = results,
                    key = { _, song -> song.id },
                ) { index, song ->
                    SongItem(
                        song = song,
                        isCurrentlyPlaying = song.id == currentSong?.id,
                        isPlaying = isPlaying,
                        onClick = {
                            playbackViewModel.playSongFromList(results, index)
                        },
                    )
                }
            }
        }
    }
}
