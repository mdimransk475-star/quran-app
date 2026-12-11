package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.automirrored.rounded.VolumeMute
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.PlaybackStatus
import com.example.model.Qari
import com.example.model.RepeatMode
import com.example.model.RevelationType
import com.example.model.SleepTimerOption
import com.example.model.formatDuration
import com.example.ui.components.QariPortraitImage
import com.example.ui.theme.LocalNoorAccents
import com.example.ui.theme.LocalNoorStrings
import com.example.viewmodel.NoorUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPlayerScreen(
    uiState: NoorUiState,
    onCollapse: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onRetryAudio: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onCycleRepeat: () -> Unit,
    onSelectSleepTimer: (SleepTimerOption) -> Unit,
    onToggleDownload: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenPlaylistSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalNoorAccents.current
    val strings = LocalNoorStrings.current
    val track = uiState.currentTrack
    val isFavorite = uiState.favoriteSurahNumbers.contains(track.surah.number)
    val isQueuedDownload = uiState.downloadItems.any {
        it.surah.number == track.surah.number && it.qari.id == track.qari.id
    }

    var showSpeedSheet by remember { mutableStateOf(false) }
    var showTimerSheet by remember { mutableStateOf(false) }

    val statusBadgeText = when (uiState.playbackStatus) {
        PlaybackStatus.LOADING -> strings.stateBuffering
        PlaybackStatus.PLAYING -> strings.statePlaying
        PlaybackStatus.PAUSED -> strings.statePaused
        PlaybackStatus.ERROR -> strings.stateError
        PlaybackStatus.IDLE -> strings.stateReady
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        accents.deepEmeraldCardStart,
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("audio_player_screen")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onCollapse,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("player_collapse_btn")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Minimize",
                        tint = accents.onEmeraldCard,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = strings.nowPlaying,
                        style = MaterialTheme.typography.labelMedium,
                        color = accents.gold
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (uiState.playbackStatus == PlaybackStatus.ERROR) {
                            MaterialTheme.colorScheme.error.copy(alpha = 0.25f)
                        } else {
                            accents.gold.copy(alpha = 0.16f)
                        },
                        modifier = Modifier.padding(top = 3.dp)
                    ) {
                        Text(
                            text = statusBadgeText,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (uiState.playbackStatus == PlaybackStatus.ERROR) {
                                MaterialTheme.colorScheme.error
                            } else {
                                accents.gold
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }

                Row {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("player_favorite_btn")
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = strings.favoritesTitle,
                            tint = if (isFavorite) accents.gold else accents.onEmeraldCard
                        )
                    }
                    IconButton(
                        onClick = onOpenPlaylistSheet,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("player_add_playlist_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.PlaylistAdd,
                            contentDescription = strings.addToPlaylist,
                            tint = accents.onEmeraldCard
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val isWide = maxWidth >= 700.dp

                if (isWide) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 960.dp)
                            .align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(32.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PlayerArtworkBox(
                            qari = track.qari,
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = 320.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1.2f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            PlayerControlsSection(
                                uiState = uiState,
                                isQueuedDownload = isQueuedDownload,
                                onTogglePlayPause = onTogglePlayPause,
                                onRetryAudio = onRetryAudio,
                                onPrevious = onPrevious,
                                onNext = onNext,
                                onSeek = onSeek,
                                onVolumeChange = onVolumeChange,
                                onCycleRepeat = onCycleRepeat,
                                onToggleDownload = onToggleDownload,
                                onOpenSpeedSheet = { showSpeedSheet = true },
                                onOpenTimerSheet = { showTimerSheet = true }
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 480.dp)
                            .align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PlayerArtworkBox(
                            qari = track.qari,
                            modifier = Modifier
                                .fillMaxWidth(0.74f)
                                .widthIn(max = 280.dp)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        PlayerControlsSection(
                            uiState = uiState,
                            isQueuedDownload = isQueuedDownload,
                            onTogglePlayPause = onTogglePlayPause,
                            onRetryAudio = onRetryAudio,
                            onPrevious = onPrevious,
                            onNext = onNext,
                            onSeek = onSeek,
                            onVolumeChange = onVolumeChange,
                            onCycleRepeat = onCycleRepeat,
                            onToggleDownload = onToggleDownload,
                            onOpenSpeedSheet = { showSpeedSheet = true },
                            onOpenTimerSheet = { showTimerSheet = true }
                        )
                    }
                }
            }
        }
    }

    if (showSpeedSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSpeedSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = strings.playbackSpeed,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                    val selected = uiState.playbackSpeed == speed
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                onSpeedChange(speed)
                                showSpeedSheet = false
                            }
                            .testTag("speed_option_${speed}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${speed}x" + if (speed == 1.0f) " ${strings.normalSpeedSuffix}" else "",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = accents.gold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTimerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTimerSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = strings.sleepTimer,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = strings.sleepTimerDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                SleepTimerOption.entries.forEach { option ->
                    val selected = uiState.sleepTimer == option
                    val optionLabel = when (option) {
                        SleepTimerOption.OFF -> strings.sleepOff
                        SleepTimerOption.MIN_15 -> strings.sleep15Min
                        SleepTimerOption.MIN_30 -> strings.sleep30Min
                        SleepTimerOption.MIN_45 -> strings.sleep45Min
                        SleepTimerOption.MIN_60 -> strings.sleep60Min
                        SleepTimerOption.END_OF_SURAH -> strings.sleepEndOfSurah
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                onSelectSleepTimer(option)
                                showTimerSheet = false
                            }
                            .testTag("sleep_timer_${option.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = optionLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = accents.gold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerArtworkBox(
    qari: Qari,
    modifier: Modifier = Modifier
) {
    val accents = LocalNoorAccents.current
    Surface(
        modifier = modifier.aspectRatio(1f),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.5.dp, accents.gold.copy(alpha = 0.55f)),
        shadowElevation = 10.dp
    ) {
        QariPortraitImage(
            qari = qari,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun PlayerControlsSection(
    uiState: NoorUiState,
    isQueuedDownload: Boolean,
    onTogglePlayPause: () -> Unit,
    onRetryAudio: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Int) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleDownload: () -> Unit,
    onOpenSpeedSheet: () -> Unit,
    onOpenTimerSheet: () -> Unit
) {
    val accents = LocalNoorAccents.current
    val strings = LocalNoorStrings.current
    val track = uiState.currentTrack
    val revLabel = if (track.surah.revelationType == RevelationType.MAKKI) strings.makki else strings.madani

    var isSeeking by remember { mutableStateOf(false) }
    var sliderDragSeconds by remember { mutableFloatStateOf(0f) }

    val displayedProgress = if (isSeeking) sliderDragSeconds else track.progressSeconds.toFloat()

    // Error Banner if audio stream fails
    if (uiState.playbackStatus == PlaybackStatus.ERROR) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .testTag("player_error_banner")
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = strings.audioErrorHint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onRetryAudio,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("player_retry_btn")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.retryPlayback)
                }
            }
        }
    }

    // Surah & Qari Details
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
    ) {
        Text(
            text = "${track.surah.number.toString().padStart(3, '0')} • $revLabel • ${track.surah.versesCount} ${strings.versesWord}",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = track.surah.name,
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
    Text(
        text = track.surah.englishMeaning,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "${track.qari.name} • ${track.qari.style.label}",
        style = MaterialTheme.typography.titleMedium,
        color = accents.gold,
        textAlign = TextAlign.Center,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )

    Spacer(modifier = Modifier.height(14.dp))

    // Seek Bar
    Slider(
        value = displayedProgress.coerceIn(0f, track.surah.durationSeconds.coerceAtLeast(1).toFloat()),
        onValueChange = {
            isSeeking = true
            sliderDragSeconds = it
        },
        onValueChangeFinished = {
            isSeeking = false
            onSeek(sliderDragSeconds.toInt())
        },
        valueRange = 0f..track.surah.durationSeconds.coerceAtLeast(1).toFloat(),
        colors = SliderDefaults.colors(
            thumbColor = accents.gold,
            activeTrackColor = accents.gold,
            inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("player_seek_bar")
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = formatDuration(displayedProgress.toInt()),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = formatDuration(track.surah.durationSeconds),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Primary Transport Controls
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onCycleRepeat,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("player_repeat_btn")
        ) {
            val repeatLabel = when (uiState.repeatMode) {
                RepeatMode.OFF -> strings.repeatOff
                RepeatMode.ALL -> strings.repeatAll
                RepeatMode.ONE -> strings.repeatOne
            }
            Icon(
                imageVector = if (uiState.repeatMode == RepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                contentDescription = repeatLabel,
                tint = if (uiState.repeatMode == RepeatMode.OFF) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    accents.gold
                }
            )
        }

        IconButton(
            onClick = onPrevious,
            modifier = Modifier
                .size(56.dp)
                .testTag("player_prev_btn")
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipPrevious,
                contentDescription = "Previous",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(34.dp)
            )
        }

        Button(
            onClick = onTogglePlayPause,
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            contentPadding = PaddingValues(0.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .size(72.dp)
                .testTag("player_play_pause_btn")
        ) {
            if (uiState.playbackStatus == PlaybackStatus.LOADING) {
                CircularProgressIndicator(
                    modifier = Modifier.size(30.dp),
                    strokeWidth = 3.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Icon(
                    imageVector = if (uiState.playbackStatus == PlaybackStatus.PLAYING) {
                        Icons.Rounded.Pause
                    } else {
                        Icons.Rounded.PlayArrow
                    },
                    contentDescription = if (uiState.playbackStatus == PlaybackStatus.PLAYING) {
                        strings.statePaused
                    } else {
                        strings.statePlaying
                    },
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        IconButton(
            onClick = onNext,
            modifier = Modifier
                .size(56.dp)
                .testTag("player_next_btn")
        ) {
            Icon(
                imageVector = Icons.Rounded.SkipNext,
                contentDescription = "Next",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(34.dp)
            )
        }

        IconButton(
            onClick = onToggleDownload,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("player_download_btn")
        ) {
            Icon(
                imageVector = if (isQueuedDownload) Icons.Rounded.DownloadDone else Icons.Rounded.DownloadForOffline,
                contentDescription = strings.downloadsTitle,
                tint = if (isQueuedDownload) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Dedicated Volume Control Row
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { onVolumeChange(if (uiState.volume > 0.01f) 0f else 0.85f) },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Icon(
                    imageVector = if (uiState.volume <= 0.01f) {
                        Icons.AutoMirrored.Rounded.VolumeMute
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    },
                    contentDescription = strings.volumeLabel,
                    tint = accents.gold
                )
            }
            Slider(
                value = uiState.volume,
                onValueChange = onVolumeChange,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = accents.gold,
                    activeTrackColor = accents.gold,
                    inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("player_volume_slider")
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${(uiState.volume * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Utility Action Pills (Speed, Sleep Timer)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PlayerUtilityPill(
            icon = Icons.Rounded.Speed,
            label = "${uiState.playbackSpeed}x",
            isActive = uiState.playbackSpeed != 1.0f,
            onClick = onOpenSpeedSheet,
            tag = "player_speed_btn",
            modifier = Modifier.weight(1f)
        )
        val timerLabel = when (uiState.sleepTimer) {
            SleepTimerOption.OFF -> strings.sleepTimer
            SleepTimerOption.MIN_15 -> strings.sleep15Min
            SleepTimerOption.MIN_30 -> strings.sleep30Min
            SleepTimerOption.MIN_45 -> strings.sleep45Min
            SleepTimerOption.MIN_60 -> strings.sleep60Min
            SleepTimerOption.END_OF_SURAH -> strings.sleepEndOfSurah
        }
        PlayerUtilityPill(
            icon = Icons.Rounded.Bedtime,
            label = timerLabel,
            isActive = uiState.sleepTimer != SleepTimerOption.OFF,
            onClick = onOpenTimerSheet,
            tag = "player_sleep_timer_btn",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PlayerUtilityPill(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val accents = LocalNoorAccents.current
    Surface(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        border = BorderStroke(
            1.dp,
            if (isActive) accents.gold else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isActive) accents.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
