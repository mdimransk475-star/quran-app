package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.PlaybackStatus
import com.example.model.Qari
import com.example.model.Surah
import com.example.ui.components.NoorEmptyState
import com.example.ui.components.QariCard
import com.example.ui.components.SurahListCard
import com.example.ui.theme.LocalNoorAccents
import com.example.ui.theme.LocalNoorStrings
import com.example.viewmodel.NoorUiState

@Composable
fun FavoritesScreen(
    uiState: NoorUiState,
    onPlaySurah: (Surah) -> Unit,
    onToggleFavoriteSurah: (Int) -> Unit,
    onOpenPlaylistSheet: (Surah) -> Unit,
    onToggleDownloadPreview: (Surah) -> Unit,
    onOpenQariProfile: (Qari) -> Unit,
    onToggleFavoriteQari: (String) -> Unit,
    onBrowseLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val accents = LocalNoorAccents.current
    val strings = LocalNoorStrings.current
    val favSurahs = remember(uiState.surahs, uiState.favoriteSurahNumbers) {
        uiState.surahs.filter { uiState.favoriteSurahNumbers.contains(it.number) }
    }
    val favQaris = remember(uiState.qaris, uiState.favoriteQariIds) {
        uiState.qaris.filter { uiState.favoriteQariIds.contains(it.id) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("favorites_screen")
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text(
                text = strings.favoritesTitle,
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = strings.favoritesSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = accents.gold
                )
            }
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("${strings.tabSurahs} (${favSurahs.size})") },
                modifier = Modifier.testTag("favorites_tab_surahs")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("${strings.tabQaris} (${favQaris.size})") },
                modifier = Modifier.testTag("favorites_tab_qaris")
            )
        }

        if (selectedTab == 0) {
            if (favSurahs.isEmpty()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    NoorEmptyState(
                        icon = Icons.Rounded.FavoriteBorder,
                        title = strings.noFavSurahs,
                        description = strings.noFavSurahsDesc,
                        actionLabel = strings.exploreSurahs,
                        onActionClick = onBrowseLibrary
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 110.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favSurahs, key = { it.number }) { surah ->
                        val isCurrent = uiState.currentTrack.surah.number == surah.number
                        val isQueued = uiState.downloadItems.any { it.surah.number == surah.number }
                        SurahListCard(
                            surah = surah,
                            qariName = uiState.currentTrack.qari.name,
                            isActive = isCurrent,
                            isPlaying = isCurrent && uiState.playbackStatus == PlaybackStatus.PLAYING,
                            isBuffering = isCurrent && uiState.playbackStatus == PlaybackStatus.LOADING,
                            isFavorite = true,
                            isQueuedForDownload = isQueued,
                            onPlayClick = { onPlaySurah(surah) },
                            onFavoriteClick = { onToggleFavoriteSurah(surah.number) },
                            onAddToPlaylistClick = { onOpenPlaylistSheet(surah) },
                            onDownloadClick = { onToggleDownloadPreview(surah) }
                        )
                    }
                }
            }
        } else {
            if (favQaris.isEmpty()) {
                Column(modifier = Modifier.padding(20.dp)) {
                    NoorEmptyState(
                        icon = Icons.Rounded.PersonOutline,
                        title = strings.noFavQaris,
                        description = strings.noFavQarisDesc,
                        actionLabel = strings.browseQaris,
                        onActionClick = onBrowseLibrary
                    )
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val columns = if (maxWidth >= 600.dp) 3 else 2
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(columns),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 110.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(favQaris, key = { it.id }) { qari ->
                            QariCard(
                                qari = qari,
                                isFavorite = true,
                                isSelected = uiState.currentTrack.qari.id == qari.id,
                                onClick = { onOpenQariProfile(qari) },
                                onFavoriteClick = { onToggleFavoriteQari(qari.id) }
                            )
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}
