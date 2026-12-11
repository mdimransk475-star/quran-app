package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Park
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.NatureSoundId
import com.example.model.NatureSoundState
import com.example.ui.theme.LocalNoorAccents
import com.example.ui.theme.LocalNoorStrings
import com.example.viewmodel.NoorUiState
import kotlin.math.roundToInt

@Composable
fun SoundscapeScreen(
    uiState: NoorUiState,
    onToggleSound: (NatureSoundId) -> Unit,
    onVolumeChange: (NatureSoundId, Float) -> Unit,
    onStopAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalNoorAccents.current
    val strings = LocalNoorStrings.current
    val activeCount = uiState.natureSounds.count { it.isPlaying }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("soundscape_screen")
    ) {
        val columns = when {
            maxWidth >= 840.dp -> 3
            maxWidth >= 580.dp -> 2
            else -> 1
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 110.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(columns) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.soundscapeHeader,
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = strings.soundscapeSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (activeCount > 0) {
                        TextButton(
                            onClick = onStopAll,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("soundscape_stop_all_btn")
                        ) {
                            Text(
                                text = "${strings.stopAllSounds} ($activeCount)",
                                color = accents.gold
                            )
                        }
                    }
                }
            }

            item(span = { GridItemSpan(columns) }) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, accents.subtleGoldBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = accents.gold
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = strings.soundscapeNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            items(uiState.natureSounds, key = { it.id.name }) { sound ->
                NatureSoundCard(
                    sound = sound,
                    onTogglePlay = { onToggleSound(sound.id) },
                    onVolumeChange = { onVolumeChange(sound.id, it) }
                )
            }
        }
    }
}

@Composable
private fun NatureSoundCard(
    sound: NatureSoundState,
    onTogglePlay: () -> Unit,
    onVolumeChange: (Float) -> Unit
) {
    val accents = LocalNoorAccents.current
    val strings = LocalNoorStrings.current

    val (title, description, icon) = when (sound.id) {
        NatureSoundId.BIRDS -> Triple(strings.birdsTitle, strings.birdsDesc, Icons.Rounded.Spa)
        NatureSoundId.WATER -> Triple(strings.waterTitle, strings.waterDesc, Icons.Rounded.Waves)
        NatureSoundId.RAIN -> Triple(strings.rainTitle, strings.rainDesc, Icons.Rounded.WaterDrop)
        NatureSoundId.WIND -> Triple(strings.windTitle, strings.windDesc, Icons.Rounded.Air)
        NatureSoundId.DUCKS -> Triple(strings.ducksTitle, strings.ducksDesc, Icons.Rounded.Water)
        NatureSoundId.FOREST -> Triple(strings.forestTitle, strings.forestDesc, Icons.Rounded.Forest)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("nature_card_${sound.id.name.lowercase()}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (sound.isPlaying) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = BorderStroke(
            width = if (sound.isPlaying) 1.4.dp else 1.dp,
            color = if (sound.isPlaying) accents.gold else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (sound.isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (sound.isPlaying) accents.gold else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (sound.isPlaying) accents.goldContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = if (sound.isPlaying) strings.playingBadge else strings.pausedBadge,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (sound.isPlaying) accents.onGoldContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onTogglePlay,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (sound.isPlaying) accents.gold else MaterialTheme.colorScheme.primary,
                        contentColor = if (sound.isPlaying) accents.onGoldContainer else MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("nature_play_${sound.id.name.lowercase()}")
                ) {
                    Icon(
                        imageVector = if (sound.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = title
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = strings.volumeLabel,
                    tint = accents.gold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = sound.volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = accents.gold,
                        activeTrackColor = accents.gold,
                        inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("nature_volume_${sound.id.name.lowercase()}")
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${(sound.volume * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
