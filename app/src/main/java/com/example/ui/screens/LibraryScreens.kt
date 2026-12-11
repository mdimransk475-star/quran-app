package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.Playlist
import com.example.model.Qari
import com.example.model.RecitationStyle
import com.example.model.RevelationType
import com.example.model.Surah
import com.example.model.formatDuration
import com.example.ui.components.NoorEmptyState
import com.example.ui.components.QariCard
import com.example.ui.components.SurahListCard
import com.example.ui.theme.LocalNoorAccents
import com.example.viewmodel.NoorUiState

enum class LibraryTab(val title: String) {
    SURAHS("Surahs"),
    QARIS("Qaris"),
    PLAYLISTS("Playlists")
}

@Composable
fun LibraryHubScreen(
    uiState: NoorUiState,
    initialTab: LibraryTab = LibraryTab.SURAHS,
    onPlaySurah: (Surah) -> Unit,
    onToggleFavoriteSurah: (Int) -> Unit,
    onOpenPlaylistSheet: (Surah) -> Unit,
    onToggleDownloadPreview: (Surah) -> Unit,
    onSelectQari: (Qari) -> Unit,
    onToggleFavoriteQari: (String) -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRemoveSurahFromPlaylist: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember(initialTab) { mutableIntStateOf(initialTab.ordinal) }
    val accents = LocalNoorAccents.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("library_hub_screen")
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)) {
            Text(
                text = "Library",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Explore Surahs, distinguished Qaris, and personal playlists",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            indicator = { tabPositions ->
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                    color = accents.gold
                )
            }
        ) {
            LibraryTab.entries.forEachIndexed { index, tab ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelLarge
                        )
                    },
                    modifier = Modifier.testTag("library_tab_${tab.name.lowercase()}")
                )
            }
        }

        when (LibraryTab.entries[selectedTabIndex]) {
            LibraryTab.SURAHS -> SurahLibraryContent(
                uiState = uiState,
                onPlaySurah = onPlaySurah,
                onToggleFavoriteSurah = onToggleFavoriteSurah,
                onOpenPlaylistSheet = onOpenPlaylistSheet,
                onToggleDownloadPreview = onToggleDownloadPreview,
                onSwitchToQaris = { selectedTabIndex = LibraryTab.QARIS.ordinal }
            )

            LibraryTab.QARIS -> QariLibraryContent(
                uiState = uiState,
                onSelectQari = { qari ->
                    onSelectQari(qari)
                    selectedTabIndex = LibraryTab.SURAHS.ordinal
                },
                onToggleFavoriteQari = onToggleFavoriteQari
            )

            LibraryTab.PLAYLISTS -> PlaylistsContent(
                uiState = uiState,
                onPlaySurah = onPlaySurah,
                onCreatePlaylist = onCreatePlaylist,
                onDeletePlaylist = onDeletePlaylist,
                onRemoveSurahFromPlaylist = onRemoveSurahFromPlaylist
            )
        }
    }
}

@Composable
fun StandaloneHeaderScreen(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailingAction: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("standalone_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back"
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            trailingAction?.invoke()
        }
        content()
    }
}

@Composable
fun SurahLibraryContent(
    uiState: NoorUiState,
    onPlaySurah: (Surah) -> Unit,
    onToggleFavoriteSurah: (Int) -> Unit,
    onOpenPlaylistSheet: (Surah) -> Unit,
    onToggleDownloadPreview: (Surah) -> Unit,
    onSwitchToQaris: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Makki", "Madani", "Short Surahs", "Juz 30")

    val filteredSurahs = remember(uiState.surahs, searchQuery, selectedFilter) {
        uiState.surahs.filter { surah ->
            val matchesQuery = searchQuery.isBlank() ||
                surah.name.contains(searchQuery, ignoreCase = true) ||
                surah.englishMeaning.contains(searchQuery, ignoreCase = true) ||
                surah.number.toString().contains(searchQuery.trim())
            val matchesFilter = when (selectedFilter) {
                "Makki" -> surah.revelationType == RevelationType.MAKKI
                "Madani" -> surah.revelationType == RevelationType.MADANI
                "Short Surahs" -> surah.versesCount <= 40
                "Juz 30" -> surah.juzLabel == "Juz 30"
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("surah_library_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Active Qari selector pill
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, LocalNoorAccents.current.subtleGoldBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onSwitchToQaris)
                    .testTag("surah_active_qari_banner")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = LocalNoorAccents.current.gold
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Reciter: ${uiState.currentTrack.qari.name}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${uiState.currentTrack.qari.style.label} • Tap to change Qari",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Search Bar
        item {
            NoorSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search Surah name, meaning, or number...",
                tag = "surah_search_input"
            )
        }

        // Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { filter ->
                    val selected = filter == selectedFilter
                    FilterChip(
                        selected = selected,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("surah_filter_${filter.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }

        if (filteredSurahs.isEmpty()) {
            item {
                NoorEmptyState(
                    icon = Icons.Rounded.LibraryMusic,
                    title = "No matching Surahs",
                    description = "Try clearing your search or choosing another revelation filter.",
                    actionLabel = "Reset Filters",
                    onActionClick = {
                        searchQuery = ""
                        selectedFilter = "All"
                    }
                )
            }
        } else {
            items(filteredSurahs, key = { it.number }) { surah ->
                val isCurrent = uiState.currentTrack.surah.number == surah.number
                val isQueued = uiState.downloadItems.any { it.surah.number == surah.number }
                SurahListCard(
                    surah = surah,
                    qariName = uiState.currentTrack.qari.name,
                    isActive = isCurrent,
                    isPlaying = isCurrent && uiState.isPreviewActive,
                    isFavorite = uiState.favoriteSurahNumbers.contains(surah.number),
                    isQueuedForDownload = isQueued,
                    onPlayClick = { onPlaySurah(surah) },
                    onFavoriteClick = { onToggleFavoriteSurah(surah.number) },
                    onAddToPlaylistClick = { onOpenPlaylistSheet(surah) },
                    onDownloadClick = { onToggleDownloadPreview(surah) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(92.dp)) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QariLibraryContent(
    uiState: NoorUiState,
    onSelectQari: (Qari) -> Unit,
    onToggleFavoriteQari: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedStyle by remember { mutableStateOf<RecitationStyle?>(null) }
    var inspectedQari by remember { mutableStateOf<Qari?>(null) }

    val filteredQaris = remember(uiState.qaris, searchQuery, selectedStyle) {
        uiState.qaris.filter { qari ->
            val matchesQuery = searchQuery.isBlank() ||
                qari.name.contains(searchQuery, ignoreCase = true) ||
                qari.country.contains(searchQuery, ignoreCase = true)
            val matchesStyle = selectedStyle == null || qari.style == selectedStyle
            matchesQuery && matchesStyle
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("qari_library_screen")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NoorSearchField(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search Qari by name or country...",
                tag = "qari_search_input"
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedStyle == null,
                        onClick = { selectedStyle = null },
                        label = { Text("All Styles") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("qari_filter_all")
                    )
                }
                items(RecitationStyle.entries) { style ->
                    FilterChip(
                        selected = selectedStyle == style,
                        onClick = { selectedStyle = style },
                        label = { Text(style.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("qari_filter_${style.name.lowercase()}")
                    )
                }
            }
        }

        if (filteredQaris.isEmpty()) {
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                NoorEmptyState(
                    icon = Icons.Rounded.Person,
                    title = "No Qaris Found",
                    description = "Try searching another reciter name or style.",
                    actionLabel = "Show All Qaris",
                    onActionClick = {
                        searchQuery = ""
                        selectedStyle = null
                    }
                )
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = when {
                    maxWidth >= 840.dp -> 4
                    maxWidth >= 580.dp -> 3
                    else -> 2
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 110.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredQaris, key = { it.id }) { qari ->
                        QariCard(
                            qari = qari,
                            isFavorite = uiState.favoriteQariIds.contains(qari.id),
                            isSelected = uiState.currentTrack.qari.id == qari.id,
                            onClick = { inspectedQari = qari },
                            onFavoriteClick = { onToggleFavoriteQari(qari.id) }
                        )
                    }
                }
            }
        }
    }

    inspectedQari?.let { qari ->
        ModalBottomSheet(
            onDismissRequest = { inspectedQari = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp)
                    .padding(bottom = 28.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = qari.artworkRes),
                        contentDescription = qari.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(18.dp))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = qari.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${qari.country} • ${qari.style.label}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalNoorAccents.current.gold
                        )
                        Text(
                            text = "${qari.surahCount} Surahs available in catalog",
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
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = {
                        onSelectQari(qari)
                        inspectedQari = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("qari_sheet_listen_btn"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select Qari & Browse Surahs")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistsContent(
    uiState: NoorUiState,
    onPlaySurah: (Surah) -> Unit,
    onCreatePlaylist: (String, String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onRemoveSurahFromPlaylist: (String, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var activePlaylistId by remember { mutableStateOf<String?>(null) }
    val accents = LocalNoorAccents.current

    val activePlaylist = uiState.playlists.find { it.id == activePlaylistId }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("playlists_screen"),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = { showCreateDialog = true },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("create_playlist_btn")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create New Playlist")
            }
        }

        if (uiState.playlists.isEmpty()) {
            item {
                NoorEmptyState(
                    icon = Icons.AutoMirrored.Rounded.QueueMusic,
                    title = "No Playlists Yet",
                    description = "Group your favorite Surahs for morning, evening, or Friday listening.",
                    actionLabel = "Create Playlist",
                    onActionClick = { showCreateDialog = true }
                )
            }
        } else {
            items(uiState.playlists, key = { it.id }) { playlist ->
                PlaylistCard(
                    playlist = playlist,
                    qariName = uiState.qaris.find { it.id == playlist.qariId }?.name ?: "Various Qaris",
                    onClick = { activePlaylistId = playlist.id },
                    onDeleteClick = { onDeletePlaylist(playlist.id) }
                )
            }
        }
    }

    if (showCreateDialog) {
        CreatePlaylistDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { title, desc ->
                onCreatePlaylist(title, desc)
                showCreateDialog = false
            }
        )
    }

    if (activePlaylist != null) {
        val playlistSurahs = activePlaylist.surahNumbers.mapNotNull { num ->
            uiState.surahs.find { it.number == num }
        }
        ModalBottomSheet(
            onDismissRequest = { activePlaylistId = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = activePlaylist.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = activePlaylist.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))
                if (playlistSurahs.isEmpty()) {
                    NoorEmptyState(
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        title = "Playlist is Empty",
                        description = "Tap the Add to Playlist icon on any Surah in the library to add chapters here."
                    )
                } else {
                    playlistSurahs.forEach { surah ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    onPlaySurah(surah)
                                    activePlaylistId = null
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = surah.number.toString().padStart(3, '0'),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accents.gold
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = surah.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${surah.englishMeaning} • ${formatDuration(surah.durationSeconds)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { onRemoveSurahFromPlaylist(activePlaylist.id, surah.number) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove ${surah.name}",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaylistCard(
    playlist: Playlist,
    qariName: String,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val accents = LocalNoorAccents.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("playlist_card_${playlist.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = playlist.artworkRes),
                contentDescription = playlist.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = playlist.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = playlist.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${playlist.surahNumbers.size} Surahs • $qariName",
                    style = MaterialTheme.typography.labelMedium,
                    color = accents.gold
                )
            }
            IconButton(
                onClick = onDeleteClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("playlist_delete_${playlist.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete ${playlist.title}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun CreatePlaylistDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "New Playlist",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Playlist Name") },
                    placeholder = { Text("e.g., Fajr Reflections") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_playlist_title_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (Optional)") },
                    placeholder = { Text("Calm chapters for dawn") },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_playlist_desc_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, description) },
                enabled = title.trim().isNotEmpty(),
                modifier = Modifier.testTag("dialog_playlist_confirm_btn")
            ) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun NoorSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    tag: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = {
            Icon(Icons.Rounded.Search, contentDescription = null)
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag(tag)
    )
}
