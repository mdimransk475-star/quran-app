package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forest
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AudioTrack
import com.example.model.PlaybackStatus
import com.example.model.Qari
import com.example.model.RevelationType
import com.example.model.Surah
import com.example.model.formatDuration
import com.example.ui.components.NoorLogoMark
import com.example.ui.components.QariCard
import com.example.ui.components.QariPortraitImage
import com.example.ui.components.SectionHeader
import com.example.ui.components.SurahListCard
import com.example.ui.theme.LocalNoorAccents
import com.example.ui.theme.LocalNoorStrings
import com.example.viewmodel.NoorUiState
import java.util.Calendar

@Composable
fun HomeScreen(
    uiState: NoorUiState,
    onResumeContinueListening: () -> Unit,
    onOpenPlayer: () -> Unit,
    onNavigateToQaris: () -> Unit,
    onNavigateToSurahs: () -> Unit,
    onNavigateToDownloads: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToPlaylists: () -> Unit,
    onNavigateToSoundscape: () -> Unit,
    onOpenQariProfile: (Qari) -> Unit,
    onToggleFavoriteQari: (String) -> Unit,
    onPlaySurah: (Surah) -> Unit,
    onToggleFavoriteSurah: (Int) -> Unit,
    onOpenPlaylistSheet: (Surah) -> Unit,
    onToggleDownloadPreview: (Surah) -> Unit,
    onCycleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accents = LocalNoorAccents.current
    val strings = LocalNoorStrings.current
    val featuredQaris = remember(uiState.qaris) { uiState.qaris.filter { it.isFeatured } }
    val popularSurahs = remember(uiState.surahs) { uiState.surahs.filter { it.isPopular }.take(5) }
    val greeting = remember(strings) {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 4..11 -> strings.greetingMorning
            in 12..16 -> strings.greetingAfternoon
            in 17..20 -> strings.greetingEvening
            else -> strings.greetingNight
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // 1. NOOR Branding Header & Quick Theme Switch
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NoorLogoMark(size = 42.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = strings.brandTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.brandSubtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = accents.gold
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    IconButton(
                        onClick = onCycleTheme,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_theme_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Brightness4,
                            contentDescription = strings.themeModeLabel,
                            tint = accents.gold
                        )
                    }
                }
            }
        }

        // 2. Greeting Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(172.dp)
                    .clip(RoundedCornerShape(26.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_home_hero),
                    contentDescription = strings.brandTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    accents.deepEmeraldCardEnd.copy(alpha = 0.92f),
                                    accents.deepEmeraldCardStart.copy(alpha = 0.65f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = accents.gold.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, accents.gold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = strings.heroBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = accents.gold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            text = greeting,
                            style = MaterialTheme.typography.displaySmall,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.heroSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 3. Continue Listening Card
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(
                    title = strings.continueListening,
                    subtitle = strings.continueSubtitle
                )
                Spacer(modifier = Modifier.height(12.dp))
                ContinueListeningCard(
                    track = uiState.currentTrack,
                    playbackStatus = uiState.playbackStatus,
                    onResumeClick = {
                        onResumeContinueListening()
                        onOpenPlayer()
                    },
                    onOpenPlayerClick = onOpenPlayer
                )
            }
        }

        // 4. Quick Access Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                SectionHeader(
                    title = strings.quickAccess,
                    subtitle = strings.quickAccessSubtitle
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessTile(
                        title = strings.soundscapeTitle,
                        subtitle = strings.soundscapeShortSub,
                        icon = Icons.Rounded.Forest,
                        onClick = onNavigateToSoundscape,
                        tag = "quick_access_soundscape",
                        modifier = Modifier.weight(1f)
                    )
                    QuickAccessTile(
                        title = strings.favoritesTitle,
                        subtitle = "${uiState.favoriteSurahNumbers.size + uiState.favoriteQariIds.size} ${strings.savedWord}",
                        icon = Icons.Rounded.Favorite,
                        onClick = onNavigateToFavorites,
                        tag = "quick_access_favorites",
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    QuickAccessTile(
                        title = strings.playlistsTitle,
                        subtitle = "${uiState.playlists.size} ${strings.collectionsWord}",
                        icon = Icons.AutoMirrored.Rounded.QueueMusic,
                        onClick = onNavigateToPlaylists,
                        tag = "quick_access_playlists",
                        modifier = Modifier.weight(1f)
                    )
                    QuickAccessTile(
                        title = strings.downloadsTitle,
                        subtitle = "${uiState.downloadItems.size} ${strings.itemsWord}",
                        icon = Icons.Rounded.DownloadForOffline,
                        onClick = onNavigateToDownloads,
                        tag = "quick_access_downloads",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Featured Qaris Carousel
        item {
            Column {
                SectionHeader(
                    title = strings.featuredQaris,
                    subtitle = strings.featuredQarisSubtitle,
                    actionLabel = strings.allQaris,
                    actionTag = "home_all_qaris_btn",
                    onActionClick = onNavigateToQaris,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(featuredQaris, key = { it.id }) { qari ->
                        QariCard(
                            qari = qari,
                            isFavorite = uiState.favoriteQariIds.contains(qari.id),
                            isSelected = uiState.currentTrack.qari.id == qari.id,
                            onClick = { onOpenQariProfile(qari) },
                            onFavoriteClick = { onToggleFavoriteQari(qari.id) },
                            modifier = Modifier.width(184.dp)
                        )
                    }
                }
            }
        }

        // 6. Recently Played Strip
        if (uiState.recentlyPlayed.isNotEmpty()) {
            item {
                Column {
                    SectionHeader(
                        title = strings.recentlyPlayed,
                        subtitle = strings.recentlyPlayedSubtitle,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.recentlyPlayed, key = { "${it.surah.number}_${it.qari.id}" }) { track ->
                            RecentlyPlayedCard(
                                track = track,
                                onClick = { onPlaySurah(track.surah) }
                            )
                        }
                    }
                }
            }
        }

        // 7. Popular Surahs List
        item {
            SectionHeader(
                title = strings.popularSurahs,
                subtitle = strings.popularSurahsSubtitle,
                actionLabel = strings.seeAll,
                actionTag = "home_all_surahs_btn",
                onActionClick = onNavigateToSurahs,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        items(popularSurahs, key = { it.number }) { surah ->
            val isCurrent = uiState.currentTrack.surah.number == surah.number
            val isQueued = uiState.downloadItems.any { it.surah.number == surah.number }
            SurahListCard(
                surah = surah,
                qariName = uiState.currentTrack.qari.name,
                isActive = isCurrent,
                isPlaying = isCurrent && uiState.playbackStatus == PlaybackStatus.PLAYING,
                isBuffering = isCurrent && uiState.playbackStatus == PlaybackStatus.LOADING,
                isFavorite = uiState.favoriteSurahNumbers.contains(surah.number),
                isQueuedForDownload = isQueued,
                onPlayClick = { onPlaySurah(surah) },
                onFavoriteClick = { onToggleFavoriteSurah(surah.number) },
                onAddToPlaylistClick = { onOpenPlaylistSheet(surah) },
                onDownloadClick = { onToggleDownloadPreview(surah) },
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        // 8. Explore Qari Library CTA Card
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .clickable(onClick = onNavigateToQaris)
                    .testTag("home_explore_qari_cta"),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, accents.subtleGoldBorder)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonSearch,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.browseFullQariTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = strings.browseFullQariSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ContinueListeningCard(
    track: AudioTrack,
    playbackStatus: PlaybackStatus,
    onResumeClick: () -> Unit,
    onOpenPlayerClick: () -> Unit
) {
    val accents = LocalNoorAccents.current
    val strings = LocalNoorStrings.current
    val progress = if (track.surah.durationSeconds > 0) {
        (track.progressSeconds.toFloat() / track.surah.durationSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val revLabel = if (track.surah.revelationType == RevelationType.MAKKI) strings.makki else strings.madani

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("continue_listening_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(1.dp, accents.subtleGoldBorder)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            accents.deepEmeraldCardStart,
                            accents.deepEmeraldCardEnd
                        )
                    )
                )
                .clickable(onClick = onOpenPlayerClick)
                .padding(18.dp)
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    QariPortraitImage(
                        qari = track.qari,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${track.surah.number.toString().padStart(3, '0')} • $revLabel",
                            style = MaterialTheme.typography.labelSmall,
                            color = accents.gold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = track.surah.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = accents.onEmeraldCard,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = track.qari.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = accents.onEmeraldCard.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Button(
                        onClick = onResumeClick,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accents.gold,
                            contentColor = accents.onGoldContainer
                        ),
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("continue_listening_play_btn")
                    ) {
                        when (playbackStatus) {
                            PlaybackStatus.LOADING -> CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = accents.onGoldContainer
                            )
                            PlaybackStatus.PLAYING -> Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = strings.statePaused
                            )
                            else -> Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = strings.statePlaying
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(CircleShape),
                    color = accents.gold,
                    trackColor = accents.onEmeraldCard.copy(alpha = 0.18f),
                    strokeCap = StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${formatDuration(track.progressSeconds)} ${strings.elapsedWord}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accents.onEmeraldCard.copy(alpha = 0.78f)
                    )
                    Text(
                        text = "${formatDuration(track.surah.durationSeconds)} ${strings.totalWord}",
                        style = MaterialTheme.typography.labelSmall,
                        color = accents.onEmeraldCard.copy(alpha = 0.78f)
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickAccessTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val accents = LocalNoorAccents.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accents.gold,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RecentlyPlayedCard(
    track: AudioTrack,
    onClick: () -> Unit
) {
    val accents = LocalNoorAccents.current
    Surface(
        modifier = Modifier
            .width(210.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("recent_track_${track.surah.number}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                QariPortraitImage(
                    qari = track.qari,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Headphones,
                        contentDescription = null,
                        tint = accents.gold,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.surah.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.qari.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatDuration(track.surah.durationSeconds),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
