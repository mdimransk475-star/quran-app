package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.R
import com.example.data.MockNoorData
import com.example.model.AudioQualityOption
import com.example.model.AudioTrack
import com.example.model.DownloadPreviewItem
import com.example.model.DownloadPreviewStatus
import com.example.model.Playlist
import com.example.model.Qari
import com.example.model.RepeatMode
import com.example.model.SleepTimerOption
import com.example.model.Surah
import com.example.ui.theme.NoorThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

data class NoorUiState(
    val themePreference: NoorThemePreference = NoorThemePreference.SYSTEM,
    val qaris: List<Qari> = MockNoorData.qaris,
    val surahs: List<Surah> = MockNoorData.surahs,
    val currentTrack: AudioTrack = MockNoorData.initialRecentTracks.first(),
    val isPreviewActive: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val sleepTimer: SleepTimerOption = SleepTimerOption.OFF,
    val favoriteSurahNumbers: Set<Int> = setOf(1, 18, 55, 67),
    val favoriteQariIds: Set<String> = setOf("alafasy", "muaiqly"),
    val playlists: List<Playlist> = MockNoorData.initialPlaylists,
    val recentlyPlayed: List<AudioTrack> = MockNoorData.initialRecentTracks,
    val downloadItems: List<DownloadPreviewItem> = MockNoorData.initialDownloadPreviewItems,
    val autoPlayNext: Boolean = true,
    val gaplessPlayback: Boolean = true,
    val wifiOnlyDownloads: Boolean = true,
    val audioQuality: AudioQualityOption = AudioQualityOption.HIGH,
    val selectedQariFilterId: String? = null,
    val statusBannerMessage: String? = null
)

class NoorViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(NoorUiState())
    val uiState: StateFlow<NoorUiState> = _uiState.asStateFlow()

    fun setThemePreference(preference: NoorThemePreference) {
        _uiState.update { it.copy(themePreference = preference) }
    }

    fun selectTrack(surah: Surah, qari: Qari = _uiState.value.currentTrack.qari, startActive: Boolean = true) {
        _uiState.update { state ->
            val newTrack = AudioTrack(surah = surah, qari = qari, progressSeconds = 0)
            val updatedRecent = (listOf(newTrack) + state.recentlyPlayed.filterNot {
                it.surah.number == surah.number && it.qari.id == qari.id
            }).take(10)

            state.copy(
                currentTrack = newTrack,
                isPreviewActive = startActive,
                recentlyPlayed = updatedRecent,
                statusBannerMessage = if (startActive) {
                    "UI Preview: Streaming engine will be connected in the next phase."
                } else {
                    null
                }
            )
        }
    }

    fun resumeContinueListening() {
        _uiState.update { state ->
            state.copy(
                isPreviewActive = true,
                statusBannerMessage = "UI Preview: Resumed ${state.currentTrack.surah.name} view (audio streaming pending)."
            )
        }
    }

    fun togglePlayPause() {
        _uiState.update { state ->
            val nextState = !state.isPreviewActive
            state.copy(
                isPreviewActive = nextState,
                statusBannerMessage = if (nextState) {
                    "UI Preview Mode: Audio engine is not connected yet."
                } else {
                    null
                }
            )
        }
    }

    fun seekTo(seconds: Int) {
        _uiState.update { state ->
            val clamped = seconds.coerceIn(0, state.currentTrack.surah.durationSeconds)
            state.copy(currentTrack = state.currentTrack.copy(progressSeconds = clamped))
        }
    }

    fun skipNext() {
        val state = _uiState.value
        val index = state.surahs.indexOfFirst { it.number == state.currentTrack.surah.number }
        val nextIndex = if (index >= 0 && index + 1 < state.surahs.size) index + 1 else 0
        selectTrack(state.surahs[nextIndex], state.currentTrack.qari, startActive = state.isPreviewActive)
    }

    fun skipPrevious() {
        val state = _uiState.value
        val index = state.surahs.indexOfFirst { it.number == state.currentTrack.surah.number }
        val prevIndex = if (index > 0) index - 1 else state.surahs.lastIndex
        selectTrack(state.surahs[prevIndex], state.currentTrack.qari, startActive = state.isPreviewActive)
    }

    fun setPlaybackSpeed(speed: Float) {
        _uiState.update { it.copy(playbackSpeed = speed) }
    }

    fun cycleRepeatMode() {
        _uiState.update { state ->
            val next = when (state.repeatMode) {
                RepeatMode.OFF -> RepeatMode.ALL
                RepeatMode.ALL -> RepeatMode.ONE
                RepeatMode.ONE -> RepeatMode.OFF
            }
            state.copy(repeatMode = next)
        }
    }

    fun setSleepTimer(option: SleepTimerOption) {
        _uiState.update {
            it.copy(
                sleepTimer = option,
                statusBannerMessage = if (option == SleepTimerOption.OFF) {
                    "Sleep timer turned off"
                } else {
                    "Sleep timer set to ${option.label}"
                }
            )
        }
    }

    fun toggleFavoriteSurah(surahNumber: Int) {
        _uiState.update { state ->
            val updated = state.favoriteSurahNumbers.toMutableSet()
            if (!updated.add(surahNumber)) {
                updated.remove(surahNumber)
            }
            state.copy(favoriteSurahNumbers = updated)
        }
    }

    fun toggleFavoriteQari(qariId: String) {
        _uiState.update { state ->
            val updated = state.favoriteQariIds.toMutableSet()
            if (!updated.add(qariId)) {
                updated.remove(qariId)
            }
            state.copy(favoriteQariIds = updated)
        }
    }

    fun toggleDownloadPreview(surah: Surah, qari: Qari = _uiState.value.currentTrack.qari) {
        _uiState.update { state ->
            val existing = state.downloadItems.find {
                it.surah.number == surah.number && it.qari.id == qari.id
            }
            val updatedList = if (existing != null) {
                state.downloadItems.filterNot { it.id == existing.id }
            } else {
                val estimatedMb = ((surah.durationSeconds / 60.0) * 0.9).coerceAtLeast(1.4)
                val newItem = DownloadPreviewItem(
                    id = "dl_${surah.number}_${qari.id}",
                    surah = surah,
                    qari = qari,
                    estimatedSizeMb = (estimatedMb * 10).toInt() / 10.0,
                    status = DownloadPreviewStatus.PREVIEW_QUEUED
                )
                listOf(newItem) + state.downloadItems
            }
            state.copy(
                downloadItems = updatedList,
                statusBannerMessage = if (existing != null) {
                    "Removed ${surah.name} from download preview queue."
                } else {
                    "Added ${surah.name} to download preview queue (offline download engine not active yet)."
                }
            )
        }
    }

    fun toggleDownloadItemStatus(itemId: String) {
        _uiState.update { state ->
            val updated = state.downloadItems.map { item ->
                if (item.id == itemId) {
                    val nextStatus = when (item.status) {
                        DownloadPreviewStatus.PREVIEW_QUEUED -> DownloadPreviewStatus.PREVIEW_PAUSED
                        DownloadPreviewStatus.PREVIEW_PAUSED, DownloadPreviewStatus.NOT_DOWNLOADED -> DownloadPreviewStatus.PREVIEW_QUEUED
                    }
                    item.copy(status = nextStatus)
                } else {
                    item
                }
            }
            state.copy(downloadItems = updated)
        }
    }

    fun removeDownloadItem(itemId: String) {
        _uiState.update { state ->
            state.copy(downloadItems = state.downloadItems.filterNot { it.id == itemId })
        }
    }

    fun clearDownloadQueue() {
        _uiState.update { it.copy(downloadItems = emptyList()) }
    }

    fun createPlaylist(title: String, description: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val cleanDesc = description.trim().ifEmpty { "Personal curated Quran listening collection." }
        _uiState.update { state ->
            val artworks = listOf(
                R.drawable.img_player_art_emerald,
                R.drawable.img_art_dawn,
                R.drawable.img_art_night
            )
            val newPlaylist = Playlist(
                id = "pl_${UUID.randomUUID().toString().take(8)}",
                title = cleanTitle,
                description = cleanDesc,
                surahNumbers = listOf(state.currentTrack.surah.number),
                qariId = state.currentTrack.qari.id,
                artworkRes = artworks[state.playlists.size % artworks.size]
            )
            state.copy(
                playlists = listOf(newPlaylist) + state.playlists,
                statusBannerMessage = "Created playlist \"$cleanTitle\""
            )
        }
    }

    fun addSurahToPlaylist(playlistId: String, surahNumber: Int) {
        _uiState.update { state ->
            val updated = state.playlists.map { playlist ->
                if (playlist.id == playlistId && !playlist.surahNumbers.contains(surahNumber)) {
                    playlist.copy(surahNumbers = playlist.surahNumbers + surahNumber)
                } else {
                    playlist
                }
            }
            val targetName = updated.find { it.id == playlistId }?.title ?: "Playlist"
            state.copy(
                playlists = updated,
                statusBannerMessage = "Added Surah to \"$targetName\""
            )
        }
    }

    fun removeSurahFromPlaylist(playlistId: String, surahNumber: Int) {
        _uiState.update { state ->
            val updated = state.playlists.map { playlist ->
                if (playlist.id == playlistId) {
                    playlist.copy(surahNumbers = playlist.surahNumbers.filterNot { it == surahNumber })
                } else {
                    playlist
                }
            }
            state.copy(playlists = updated)
        }
    }

    fun deletePlaylist(playlistId: String) {
        _uiState.update { state ->
            state.copy(playlists = state.playlists.filterNot { it.id == playlistId })
        }
    }

    fun selectQariForListening(qari: Qari) {
        _uiState.update { state ->
            state.copy(
                currentTrack = state.currentTrack.copy(qari = qari),
                selectedQariFilterId = qari.id,
                statusBannerMessage = "Selected Qari: ${qari.name}"
            )
        }
    }

    fun setAutoPlayNext(enabled: Boolean) {
        _uiState.update { it.copy(autoPlayNext = enabled) }
    }

    fun setGaplessPlayback(enabled: Boolean) {
        _uiState.update { it.copy(gaplessPlayback = enabled) }
    }

    fun setWifiOnlyDownloads(enabled: Boolean) {
        _uiState.update { it.copy(wifiOnlyDownloads = enabled) }
    }

    fun setAudioQuality(option: AudioQualityOption) {
        _uiState.update { it.copy(audioQuality = option) }
    }

    fun clearRecentHistory() {
        _uiState.update {
            it.copy(
                recentlyPlayed = emptyList(),
                statusBannerMessage = "Recently played history cleared"
            )
        }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }
}
