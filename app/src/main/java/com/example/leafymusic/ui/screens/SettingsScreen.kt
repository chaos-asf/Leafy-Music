package com.example.leafymusic.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.media.audiofx.AudioEffect
import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Nightlight
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.leafymusic.LeafyApplication
import com.example.leafymusic.ui.theme.AccentColor
import com.example.leafymusic.ui.theme.Spacing
import com.example.leafymusic.ui.theme.ThemeMode
import com.example.leafymusic.ui.viewmodel.SettingsViewModel

/**
 * Settings screen with:
 * - DataStore-backed persistence for all toggles
 * - Equalizer launch (system audio effect panel)
 * - Appearance: theme mode + accent color
 * - Playback: gapless, pause on unplug, skip silence
 * - Min duration filter slider (like Gramophone's mediastore_filter)
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    currentThemeMode: ThemeMode,
    currentAccentColor: AccentColor,
    onThemeModeChanged: (ThemeMode) -> Unit,
    onAccentColorChanged: (AccentColor) -> Unit,
    onBack: () -> Unit,
    settingsViewModel: SettingsViewModel = viewModel(),
) {
    val context = LocalContext.current

    // DataStore-backed states
    val gapless by settingsViewModel.gapless.collectAsState()
    val pauseOnUnplug by settingsViewModel.pauseOnUnplug.collectAsState()
    val resumeOnBt by settingsViewModel.resumeOnBt.collectAsState()
    val skipSilence by settingsViewModel.skipSilence.collectAsState()
    val showAlbumArt by settingsViewModel.showAlbumArt.collectAsState()
    val minDurationSec by settingsViewModel.minDurationSec.collectAsState()

    var appearanceExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                        ),
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screenHorizontal),
        ) {
            Spacer(Modifier.height(Spacing.md))

            // ── Appearance ─────────────────────────────────────
            SettingsRowItem(
                icon = Icons.Rounded.Palette,
                title = "Appearance",
                subtitle = "Theme, Colors, Accents",
                onClick = { appearanceExpanded = !appearanceExpanded },
            )

            if (appearanceExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 38.dp, top = Spacing.sm, bottom = Spacing.md),
                ) {
                    Text("Theme", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = Spacing.sm))
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        ThemeMode.entries.forEach { mode ->
                            ThemeModeCard(mode, currentThemeMode == mode,
                                when (mode) {
                                    ThemeMode.System -> Icons.Rounded.SettingsSuggest
                                    ThemeMode.Light -> Icons.Rounded.LightMode
                                    ThemeMode.Dark -> Icons.Rounded.DarkMode
                                    ThemeMode.Amoled -> Icons.Rounded.Nightlight
                                },
                                onClick = { onThemeModeChanged(mode) },
                            )
                        }
                    }
                    Spacer(Modifier.height(Spacing.lg))
                    Text("Accent Color", style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = Spacing.sm))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md),
                    ) {
                        AccentColor.entries.forEach { accent ->
                            AccentCircle(accent, currentAccentColor == accent,
                                onClick = { onAccentColorChanged(accent) })
                        }
                    }
                }
            }

            SettingsDivider()

            // ── Equalizer (system audio effect panel) ──────────
            SettingsRowItem(
                icon = Icons.Rounded.Equalizer,
                title = "Equalizer",
                subtitle = "System audio equalizer",
                onClick = {
                    val app = context.applicationContext as? LeafyApplication
                    val sessionId = app?.playerManager?.exoPlayer?.audioSessionId ?: 0
                    val intent = Intent(AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL).apply {
                        putExtra(AudioEffect.EXTRA_AUDIO_SESSION, sessionId)
                        putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC)
                    }
                    try {
                        context.startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, "No equalizer app found", Toast.LENGTH_SHORT).show()
                    }
                },
            )

            SettingsDivider()

            // ── Playback ───────────────────────────────────────
            SettingsRowItem(
                icon = Icons.Rounded.Headphones,
                title = "Playback",
                subtitle = "Controls & Behavior",
            )
            SettingsToggle("Gapless Playback", "Seamless transition between tracks",
                gapless, { settingsViewModel.setGapless(it) })
            SettingsToggle("Pause on Unplug", "Pause when headphones disconnect",
                pauseOnUnplug, { settingsViewModel.setPauseOnUnplug(it) })
            SettingsToggle("Resume on Bluetooth", "Auto-resume when Bluetooth connects",
                resumeOnBt, { settingsViewModel.setResumeOnBt(it) })
            SettingsToggle("Skip Silence", "Automatically skip silent sections",
                skipSilence, { settingsViewModel.setSkipSilence(it) })

            SettingsDivider()

            // ── Filter ─────────────────────────────────────────
            SettingsRowItem(
                icon = Icons.Rounded.PhoneAndroid,
                title = "Interface",
                subtitle = "Display & Filtering",
            )
            SettingsToggle("Show Album Art", "Display artwork in song list",
                showAlbumArt, { settingsViewModel.setShowAlbumArt(it) })

            // Min duration filter slider (like Gramophone's mediastore_filter SeekBar)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 38.dp, top = Spacing.sm),
            ) {
                Text("Min Song Duration: ${minDurationSec}s",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface)
                Text("Filter out short audio clips",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
                Slider(
                    value = minDurationSec.toFloat(),
                    onValueChange = { settingsViewModel.setMinDurationSec(it.toInt()) },
                    valueRange = 0f..120f,
                    steps = 11,
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                    ),
                )
            }

            Spacer(Modifier.height(Spacing.xxxl))
        }
    }
}

// ── Sub-components ──────────────────────────────────────────────────

@Composable
private fun SettingsRowItem(
    icon: ImageVector, title: String, subtitle: String,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = Spacing.default),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(22.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        Spacer(Modifier.width(Spacing.default))
        Column {
            Text(title, style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.SemiBold, fontSize = 16.sp),
                color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
        }
    }
}

@Composable
private fun SettingsToggle(
    title: String, subtitle: String,
    checked: Boolean, onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(start = 38.dp, top = Spacing.sm, bottom = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f).padding(end = Spacing.md)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f))
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ))
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(modifier = Modifier.padding(vertical = Spacing.sm),
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.04f))
}

@Composable
private fun ThemeModeCard(
    mode: ThemeMode, isSelected: Boolean, icon: ImageVector, onClick: () -> Unit,
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.5f),
        animationSpec = spring(stiffness = Spring.StiffnessMedium), label = "themeBg")

    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(Spacing.cardRadiusSm))
            .background(bgColor).border(
                if (isSelected) 1.dp else 0.5.dp,
                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.06f),
                RoundedCornerShape(Spacing.cardRadiusSm))
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.default, vertical = Spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(20.dp),
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(Spacing.md))
        Text(mode.displayName, style = MaterialTheme.typography.bodyLarge.copy(
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal),
            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
            else MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
        if (isSelected) Icon(Icons.Rounded.Check, "Selected", Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun AccentCircle(accent: AccentColor, isSelected: Boolean, onClick: () -> Unit) {
    val scale by animateFloatAsState(
        if (isSelected) 1.15f else 1f,
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "accentScale")
    Box(
        modifier = Modifier.size(42.dp).scale(scale)
            .then(if (isSelected) Modifier.shadow(4.dp, CircleShape) else Modifier)
            .clip(CircleShape).background(accent.previewColor).border(
                if (isSelected) 2.5.dp else 0.5.dp,
                if (isSelected) MaterialTheme.colorScheme.onSurface
                else accent.previewColor.copy(alpha = 0.2f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (isSelected) Icon(Icons.Rounded.Check, "Selected", Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.surface)
    }
}
