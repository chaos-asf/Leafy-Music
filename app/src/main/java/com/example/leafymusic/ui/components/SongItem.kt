package com.example.leafymusic.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.leafymusic.domain.model.Song
import com.example.leafymusic.ui.theme.Spacing

/**
 * Premium song list item with album artwork, playing indicator, and GlassCard container.
 *
 * @param song Song domain model
 * @param isCurrentlyPlaying Whether this song is the active track
 * @param isPlaying Whether playback is active (for animated bars)
 * @param onClick Tap callback
 * @param modifier External modifier
 */
@Composable
fun SongItem(
    song: Song,
    isCurrentlyPlaying: Boolean = false,
    isPlaying: Boolean = false,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val containerAlpha by animateFloatAsState(
        targetValue = if (isCurrentlyPlaying) 0.92f else 0.75f,
        label = "containerAlpha",
    )

    GlassCard(
        modifier = modifier,
        cornerRadius = Spacing.cardRadius,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isCurrentlyPlaying) {
                        Modifier.background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.06f)
                        )
                    } else {
                        Modifier
                    }
                )
                .padding(Spacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // ── Album artwork ──────────────────────────────────────
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .shadow(
                        elevation = 3.dp,
                        shape = RoundedCornerShape(Spacing.cardRadiusSm),
                        clip = false,
                    )
                    .clip(RoundedCornerShape(Spacing.cardRadiusSm))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                // Real album art via Coil
                AsyncImage(
                    model = song.albumArtUri,
                    contentDescription = "${song.title} album art",
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(Spacing.cardRadiusSm)),
                    contentScale = ContentScale.Crop,
                )
                // Fallback icon (shows when artwork fails to load — AsyncImage
                // shows nothing on error by default, so we layer the icon behind)
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                )
            }

            Spacer(modifier = Modifier.width(Spacing.default))

            // ── Title + Artist ─────────────────────────────────────
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = if (isCurrentlyPlaying) FontWeight.Bold else FontWeight.SemiBold,
                        fontSize = 15.sp,
                    ),
                    color = if (isCurrentlyPlaying)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = song.displayArtist,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = if (isCurrentlyPlaying)
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(Spacing.sm))

            // ── Playing indicator OR Duration ──────────────────────
            AnimatedVisibility(
                visible = isCurrentlyPlaying && isPlaying,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                MiniEqualizer(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = Spacing.xs),
                )
            }

            if (!isCurrentlyPlaying || !isPlaying) {
                Text(
                    text = song.formattedDuration,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                )
            }
        }
    }
}

/**
 * Animated mini equalizer bars — indicates active playback.
 *
 * Three bars animate independently with different speeds/phases.
 */
@Composable
private fun MiniEqualizer(
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "equalizer")

    val bar1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bar1",
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bar2",
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bar3",
    )

    Row(
        modifier = modifier.height(18.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(18.dp * fraction)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(color),
            )
        }
    }
}
