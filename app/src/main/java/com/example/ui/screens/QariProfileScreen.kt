package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.PlaybackStatus
import com.example.model.Qari
import com.example.model.Surah
import com.example.ui.components.QariPortraitImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.SurahListCard
import com.example.ui.theme.LocalNoorAccents
import com.example.ui.theme.LocalNoorStrings
import com.example.viewmodel.NoorUiState

@Composable
fun QariProfileScreen(
    qari: Qari,
    uiState: NoorUiState,
    onBack: () -> Unit,
    onSelectAsCurrentQari: () -> Unit,
    onToggleFavoriteQari: () -> Unit,
    onPlaySurahWithQari: (Surah) -> Unit,
    onToggleFavoriteSurah: (Int) -> Unit,
    onOpenPlaylistSheet: (Surah) -> Unit,
    onToggleDownloadPreview: (Surah) -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalNoorAccents.current
    val strings = LocalNoorStrings.current
    val isFavQari = uiState.favoriteQariIds.contains(qari.id)
    val isCurrentQari = uiState.currentTrack.qari.id == qari.id
    var searchQuery by remember { mutableStateOf("") }

    val availableSurahs = remember(uiState.surahs, searchQuery) {
        if (searchQuery.isBlank()) uiState.surahs
        else uiState.surahs.filter {
            it.name.contains(searchQuery, ignoreCase = true) ||
                it.englishMeaning.contains(searchQuery, ignoreCase = true) ||
                it.number.toString().contains(searchQuery.trim())
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("qari_profile_screen"),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("qari_profile_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = strings.qariProfileTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                IconButton(
                    onClick = onToggleFavoriteQari,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("qari_profile_fav_btn")
                ) {
                    Icon(
                        imageVector = if (isFavQari) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = qari.name,
                        tint = if (isFavQari) accents.gold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Qari Header Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, accents.subtleGoldBorder)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        QariPortraitImage(
                            qari = qari,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(20.dp))
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = accents.goldContainer
                            ) {
                                Text(
                                    text = "${strings.recitationStyleLabel}: ${qari.style.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accents.onGoldContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = qari.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${qari.country} • ${qari.surahCount} ${strings.surahsWord}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = qari.bio,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onSelectAsCurrentQari,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("qari_profile_select_btn")
                    ) {
                        if (isCurrentQari) {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Text(strings.listenWithQari)
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = strings.availableSurahs,
                    subtitle = "${qari.name} • ${availableSurahs.size} ${strings.chaptersWord}"
                )
                NoorSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    placeholder = strings.searchSurahPlaceholder,
                    tag = "qari_profile_surah_search"
                )
            }
        }

        items(availableSurahs, key = { it.number }) { surah ->
            val isCurrent = uiState.currentTrack.surah.number == surah.number &&
                uiState.currentTrack.qari.id == qari.id
            val isQueued = uiState.downloadItems.any {
                it.surah.number == surah.number && it.qari.id == qari.id
            }
            SurahListCard(
                surah = surah,
                qariName = qari.name,
                isActive = isCurrent,
                isPlaying = isCurrent && uiState.playbackStatus == PlaybackStatus.PLAYING,
                isBuffering = isCurrent && uiState.playbackStatus == PlaybackStatus.LOADING,
                isFavorite = uiState.favoriteSurahNumbers.contains(surah.number),
                isQueuedForDownload = isQueued,
                onPlayClick = { onPlaySurahWithQari(surah) },
                onFavoriteClick = { onToggleFavoriteSurah(surah.number) },
                onAddToPlaylistClick = { onOpenPlaylistSheet(surah) },
                onDownloadClick = { onToggleDownloadPreview(surah) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }
    }
}
