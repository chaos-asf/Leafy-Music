package com.example.leafymusic.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.leafymusic.domain.model.Song
import com.example.leafymusic.ui.components.MiniPlayer
import com.example.leafymusic.ui.screens.AboutDialog
import com.example.leafymusic.ui.screens.AlbumsScreen
import com.example.leafymusic.ui.screens.ArtistsScreen
import com.example.leafymusic.ui.screens.FullScreenPlayer
import com.example.leafymusic.ui.screens.PlaylistsScreen
import com.example.leafymusic.ui.screens.SearchScreen
import com.example.leafymusic.ui.screens.SettingsScreen
import com.example.leafymusic.ui.screens.SongListDetailScreen
import com.example.leafymusic.ui.screens.SongsScreen
import com.example.leafymusic.ui.theme.AccentColor
import com.example.leafymusic.ui.theme.Spacing
import com.example.leafymusic.ui.theme.ThemeMode
import com.example.leafymusic.ui.viewmodel.AlbumGroup
import com.example.leafymusic.ui.viewmodel.ArtistGroup
import com.example.leafymusic.ui.viewmodel.PlaybackViewModel
import kotlinx.coroutines.launch

private val TABS = listOf("Songs", "Playlists", "Albums", "Artists")

@Composable
fun LeafyApp(
    playbackViewModel: PlaybackViewModel,
    currentThemeMode: ThemeMode,
    currentAccentColor: AccentColor,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onAccentColorChanged: (AccentColor) -> Unit,
) {
    val navController = rememberNavController()

    val isFullPlayerVisible by playbackViewModel.isFullPlayerVisible.collectAsState()
    var showAboutDialog by remember { mutableStateOf(false) }

    var detailSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
    var detailTitle by remember { mutableStateOf("") }
    var detailSubtitle by remember { mutableStateOf("") }

    val currentSong by playbackViewModel.currentSong.collectAsState()
    val isPlaying by playbackViewModel.isPlaying.collectAsState()
    val currentPosition by playbackViewModel.currentPosition.collectAsState()
    val duration by playbackViewModel.duration.collectAsState()
    val progress by remember {
        derivedStateOf { if (duration > 0L) currentPosition.toFloat() / duration.toFloat() else 0f }
    }

    // ── Expand / collapse animation progress (0f = collapsed, 1f = expanded) ──
    val expandProgress by animateFloatAsState(
        targetValue = if (isFullPlayerVisible) 1f else 0f,
        animationSpec = tween(
            durationMillis = 300,
            easing = FastOutSlowInEasing,
        ),
        label = "expandProgress",
    )

    val density = LocalDensity.current
    val screenHeightPx = with(density) {
        LocalConfiguration.current.screenHeightDp.dp.toPx()
    }

    BackHandler(enabled = isFullPlayerVisible) { playbackViewModel.hideFullPlayer() }

    if (showAboutDialog) {
        AboutDialog(onDismiss = { showAboutDialog = false })
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // ── Main content (Scaffold with tabs + NavHost) ────────────
        // Slight scale-down during expand for visual polish
        val contentScale = 1f - (expandProgress * 0.04f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .scale(contentScale),
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
            ) { padding ->
                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier.padding(padding),
                ) {
                    composable("home") {
                        HomeContent(
                            playbackViewModel = playbackViewModel,
                            showFullPlayer = isFullPlayerVisible,
                            onSearchClick = {
                                navController.navigate("search") { launchSingleTop = true }
                            },
                            onSettingsClick = {
                                navController.navigate("settings") { launchSingleTop = true }
                            },
                            onAboutClick = { showAboutDialog = true },
                            onAlbumClick = { album ->
                                detailSongs = album.songs
                                detailTitle = album.albumName
                                detailSubtitle = "${album.artist} · ${album.songs.size} songs"
                                navController.navigate("detail") { launchSingleTop = true }
                            },
                            onArtistClick = { artist ->
                                detailSongs = artist.songs
                                detailTitle = artist.artistName
                                detailSubtitle = "${artist.songs.size} songs · ${artist.albumCount} albums"
                                navController.navigate("detail") { launchSingleTop = true }
                            },
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            currentThemeMode = currentThemeMode,
                            currentAccentColor = currentAccentColor,
                            onThemeModeChanged = onThemeModeChanged,
                            onAccentColorChanged = onAccentColorChanged,
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable("search") {
                        SearchScreen(
                            playbackViewModel = playbackViewModel,
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable("detail") {
                        SongListDetailScreen(
                            title = detailTitle,
                            subtitle = detailSubtitle,
                            songs = detailSongs,
                            playbackViewModel = playbackViewModel,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }

        // ── MiniPlayer — always mounted, fades out when expanded ──────
        // Positioned at the bottom, above dim overlay area
        if (currentSong != null) {
            MiniPlayer(
                song = currentSong,
                isPlaying = isPlaying,
                progress = progress,
                onPlayPauseClick = { playbackViewModel.togglePlayPause() },
                onMiniPlayerClick = { playbackViewModel.showFullPlayer() },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .alpha(1f - expandProgress),
            )
        }

        // ── Dim overlay ───────────────────────────────────────────────
        if (expandProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = expandProgress * 0.4f)),
            )
        }

        // ── Full screen player — slides up from bottom ────────────────
        if (expandProgress > 0f) {
            val fullPlayerCornerRadius = ((1f - expandProgress) * 24f).dp
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset {
                        IntOffset(
                            x = 0,
                            y = ((1f - expandProgress) * screenHeightPx).toInt(),
                        )
                    }
                    .clip(RoundedCornerShape(topStart = fullPlayerCornerRadius, topEnd = fullPlayerCornerRadius))
                    .alpha(expandProgress),
            ) {
                FullScreenPlayer(
                    playbackViewModel = playbackViewModel,
                    onDismiss = { playbackViewModel.hideFullPlayer() },
                )
            }
        }
    }
}

// ── Home Content ────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeContent(
    playbackViewModel: PlaybackViewModel,
    showFullPlayer: Boolean,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAboutClick: () -> Unit,
    onAlbumClick: (AlbumGroup) -> Unit,
    onArtistClick: (ArtistGroup) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = { TABS.size })
    val scope = rememberCoroutineScope()
    var showMenu by remember { mutableStateOf(false) }

    val settledPage by remember { derivedStateOf { pagerState.currentPage } }

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Clean TopAppBar — "Leafy 🍃" title, no logo, no gradient ──
        TopAppBar(
            title = {
                Text(
                    text = "Leafy \uD83C\uDF43",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 26.sp,
                        letterSpacing = 0.5.sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            },
            actions = {
                // Search icon in glass circle
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.4f),
                    modifier = Modifier.size(40.dp),
                ) {
                    IconButton(onClick = onSearchClick) {
                        Icon(Icons.Outlined.Search, "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp))
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))

                // Overflow menu in glass circle
                Box {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.4f),
                        modifier = Modifier.size(40.dp),
                    ) {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Outlined.MoreVert, "More",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp))
                        }
                    }
                    MaterialTheme(
                        shapes = MaterialTheme.shapes.copy(
                            extraSmall = RoundedCornerShape(16.dp)),
                    ) {
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            offset = DpOffset(0.dp, 4.dp),
                            modifier = Modifier.background(
                                MaterialTheme.colorScheme.surfaceContainerLow),
                        ) {
                            DropdownMenuItem(
                                text = { Text("Settings",
                                    style = MaterialTheme.typography.bodyLarge
                                        .copy(fontWeight = FontWeight.Medium)) },
                                onClick = { showMenu = false; onSettingsClick() },
                                leadingIcon = { Icon(Icons.Rounded.Settings, null,
                                    Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                            )
                            DropdownMenuItem(
                                text = { Text("About",
                                    style = MaterialTheme.typography.bodyLarge
                                        .copy(fontWeight = FontWeight.Medium)) },
                                onClick = { showMenu = false; onAboutClick() },
                                leadingIcon = { Icon(Icons.Rounded.Info, null,
                                    Modifier.size(20.dp),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background,
            ),
        )

        // ── Tab Row — using standard tabIndicatorOffset (reliable) ──
        TabRow(
            selectedTabIndex = settledPage,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                if (settledPage < tabPositions.size) {
                    Box(
                        modifier = Modifier
                            .tabIndicatorOffset(tabPositions[settledPage])
                            .height(3.dp)
                            .padding(horizontal = 18.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            },
            divider = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.5.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)),
                )
            },
        ) {
            TABS.forEachIndexed { index, title ->
                val isSelected = settledPage == index
                val tabScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.04f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessHigh,
                    ),
                    label = "tabScale",
                )
                Tab(
                    selected = isSelected,
                    onClick = {
                        scope.launch { pagerState.animateScrollToPage(index) }
                    },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                letterSpacing = 0.3.sp,
                                fontSize = 14.sp,
                            ),
                            color = if (isSelected)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.scale(tabScale),
                        )
                    },
                )
            }
        }

        // ── HorizontalPager — smooth swipe between tabs ─────────
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = !showFullPlayer,
            beyondViewportPageCount = 1,
            key = { it },
        ) { page ->
            when (page) {
                0 -> SongsScreen(playbackViewModel = playbackViewModel)
                1 -> PlaylistsScreen()
                2 -> AlbumsScreen(onAlbumClick = onAlbumClick)
                3 -> ArtistsScreen(onArtistClick = onArtistClick)
            }
        }
    }
}
