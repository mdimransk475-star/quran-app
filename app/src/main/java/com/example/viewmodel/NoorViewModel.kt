package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.audio.NatureSoundEngine
import com.example.audio.QuranAudioEngine
import com.example.data.MockNoorData
import com.example.data.NoorPreferences
import com.example.i18n.AppLanguage
import com.example.i18n.stringsFor
import com.example.model.AudioQualityOption
import com.example.model.AudioTrack
import com.example.model.DownloadPreviewItem
import com.example.model.DownloadPreviewStatus
import com.example.model.NatureSoundId
import com.example.model.NatureSoundState
import com.example.model.PlaybackStatus
import com.example.model.Playlist
import com.example.model.Qari
import com.example.model.RepeatMode
import com.example.model.SleepTimerOption
import com.example.model.Surah
import com.example.ui.theme.NoorThemePreference
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class NoorUiState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themePreference: NoorThemePreference = NoorThemePreference.SYSTEM,
    val qaris: List<Qari> = MockNoorData.qaris,
    val surahs: List<Surah> = MockNoorData.surahs,
    val currentTrack: AudioTrack = MockNoorData.initialRecentTracks.first(),
    val playbackStatus: PlaybackStatus = PlaybackStatus.IDLE,
    val audioErrorMessage: String? = null,
    val volume: Float = 0.85f,
    val playbackSpeed: Float = 1.0f,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val sleepTimer: SleepTimerOption = SleepTimerOption.OFF,
    val favoriteSurahNumbers: Set<Int> = setOf(1, 18, 55, 67),
    val favoriteQariIds: Set<String> = setOf("alafasy", "muaiqly"),
    val playlists: List<Playlist> = MockNoorData.initialPlaylists,
    val recentlyPlayed: List<AudioTrack> = MockNoorData.initialRecentTracks,
    val downloadItems: List<DownloadPreviewItem> = MockNoorData.initialDownloadPreviewItems,
    val natureSounds: List<NatureSoundState> = MockNoorData.initialNatureSounds,
    val autoPlayNext: Boolean = true,
    val gaplessPlayback: Boolean = true,
    val wifiOnlyDownloads: Boolean = true,
    val audioQuality: AudioQualityOption = AudioQualityOption.HIGH,
    val statusBannerMessage: String? = null
) {
    val isPlaying: Boolean get() = playbackStatus == PlaybackStatus.PLAYING
    val isBuffering: Boolean get() = playbackStatus == PlaybackStatus.LOADING
}

class NoorViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = NoorPreferences(application)
    private val natureSoundEngine = NatureSoundEngine()
    private val quranAudioEngine = QuranAudioEngine(
        context = application,
        onTrackCompleted = { handleTrackCompleted() }
    )

    private var sleepTimerJob: Job? = null

    private val initialLanguage = prefs.loadLanguage()
    private val initialQari = MockNoorData.qaris.find { it.id == prefs.loadLastQariId() } ?: MockNoorData.qaris.first()
    private val initialSurah = MockNoorData.surahs.find { it.number == prefs.loadLastSurahNumber() } ?: MockNoorData.surahs.first()

    private val _uiState = MutableStateFlow(
        NoorUiState(
            language = initialLanguage,
            themePreference = prefs.loadTheme(),
            currentTrack = AudioTrack(surah = initialSurah, qari = initialQari, progressSeconds = 0),
            volume = prefs.loadVolume(),
            playbackSpeed = prefs.loadPlaybackSpeed(),
            audioQuality = prefs.loadAudioQuality(),
            autoPlayNext = prefs.loadAutoPlayNext(),
            gaplessPlayback = prefs.loadGapless(),
            wifiOnlyDownloads = prefs.loadWifiOnly(),
            favoriteSurahNumbers = prefs.loadFavoriteSurahs(),
            favoriteQariIds = prefs.loadFavoriteQaris()
        )
    )
    val uiState: StateFlow<NoorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            quranAudioEngine.state.collect { engine ->
                _uiState.update { state ->
                    val updatedSurah = if (engine.durationSeconds > 0 &&
                        state.currentTrack.surah.durationSeconds != engine.durationSeconds
                    ) {
                        state.currentTrack.surah.copy(durationSeconds = engine.durationSeconds)
                    } else {
                        state.currentTrack.surah
                    }
                    state.copy(
                        playbackStatus = engine.status,
                        audioErrorMessage = engine.errorMessage,
                        currentTrack = state.currentTrack.copy(
                            surah = updatedSurah,
                            progressSeconds = engine.positionSeconds
                        )
                    )
                }
            }
        }
    }

    private val currentStrings get() = stringsFor(_uiState.value.language)

    fun setLanguage(language: AppLanguage) {
        prefs.saveLanguage(language)
        val strings = stringsFor(language)
        _uiState.update {
            it.copy(
                language = language,
                statusBannerMessage = strings.msgLanguageChanged
            )
        }
    }

    fun setThemePreference(preference: NoorThemePreference) {
        prefs.saveTheme(preference)
        _uiState.update { it.copy(themePreference = preference) }
    }

    fun playSurah(surah: Surah, qari: Qari = _uiState.value.currentTrack.qari) {
        prefs.saveLastSurahNumber(surah.number)
        prefs.saveLastQariId(qari.id)

        val newTrack = AudioTrack(surah = surah, qari = qari, progressSeconds = 0)
        _uiState.update { state ->
            val updatedRecent = (listOf(newTrack) + state.recentlyPlayed.filterNot {
                it.surah.number == surah.number && it.qari.id == qari.id
            }).take(10)

            state.copy(
                currentTrack = newTrack,
                recentlyPlayed = updatedRecent,
                audioErrorMessage = null
            )
        }

        // Start genuine Quran audio streaming; never triggers nature sounds automatically
        quranAudioEngine.playStream(
            url = qari.streamUrlFor(surah.number),
            startAtSeconds = 0,
            speed = _uiState.value.playbackSpeed,
            volume = _uiState.value.volume
        )
    }

    fun resumeContinueListening() {
        val state = _uiState.value
        when (state.playbackStatus) {
            PlaybackStatus.PAUSED -> quranAudioEngine.resume(
                state.currentTrack.qari.streamUrlFor(state.currentTrack.surah.number)
            )
            PlaybackStatus.IDLE, PlaybackStatus.ERROR -> {
                quranAudioEngine.playStream(
                    url = state.currentTrack.qari.streamUrlFor(state.currentTrack.surah.number),
                    startAtSeconds = state.currentTrack.progressSeconds,
                    speed = state.playbackSpeed,
                    volume = state.volume
                )
            }
            PlaybackStatus.PLAYING, PlaybackStatus.LOADING -> Unit
        }
    }

    fun togglePlayPause() {
        val state = _uiState.value
        when (state.playbackStatus) {
            PlaybackStatus.PLAYING -> quranAudioEngine.pause()
            PlaybackStatus.PAUSED -> quranAudioEngine.resume(
                state.currentTrack.qari.streamUrlFor(state.currentTrack.surah.number)
            )
            PlaybackStatus.IDLE, PlaybackStatus.ERROR -> {
                quranAudioEngine.playStream(
                    url = state.currentTrack.qari.streamUrlFor(state.currentTrack.surah.number),
                    startAtSeconds = state.currentTrack.progressSeconds,
                    speed = state.playbackSpeed,
                    volume = state.volume
                )
            }
            PlaybackStatus.LOADING -> quranAudioEngine.pause()
        }
    }

    fun retryCurrentAudio() {
        val state = _uiState.value
        quranAudioEngine.playStream(
            url = state.currentTrack.qari.streamUrlFor(state.currentTrack.surah.number),
            startAtSeconds = state.currentTrack.progressSeconds,
            speed = state.playbackSpeed,
            volume = state.volume
        )
    }

    fun seekTo(seconds: Int) {
        quranAudioEngine.seekTo(seconds)
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        prefs.saveVolume(clamped)
        quranAudioEngine.setVolume(clamped)
        _uiState.update { it.copy(volume = clamped) }
    }

    fun skipNext() {
        val state = _uiState.value
        val index = state.surahs.indexOfFirst { it.number == state.currentTrack.surah.number }
        val nextIndex = if (index >= 0 && index + 1 < state.surahs.size) index + 1 else 0
        playSurah(state.surahs[nextIndex], state.currentTrack.qari)
    }

    fun skipPrevious() {
        val state = _uiState.value
        val index = state.surahs.indexOfFirst { it.number == state.currentTrack.surah.number }
        val prevIndex = if (index > 0) index - 1 else state.surahs.lastIndex
        playSurah(state.surahs[prevIndex], state.currentTrack.qari)
    }

    fun setPlaybackSpeed(speed: Float) {
        prefs.savePlaybackSpeed(speed)
        quranAudioEngine.setSpeed(speed)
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
        sleepTimerJob?.cancel()
        val strings = currentStrings
        val label = when (option) {
            SleepTimerOption.OFF -> strings.sleepOff
            SleepTimerOption.MIN_15 -> strings.sleep15Min
            SleepTimerOption.MIN_30 -> strings.sleep30Min
            SleepTimerOption.MIN_45 -> strings.sleep45Min
            SleepTimerOption.MIN_60 -> strings.sleep60Min
            SleepTimerOption.END_OF_SURAH -> strings.sleepEndOfSurah
        }
        if (option.minutes != null && option.minutes > 0) {
            sleepTimerJob = viewModelScope.launch {
                delay(option.minutes * 60_000L)
                quranAudioEngine.pause()
                _uiState.update { it.copy(sleepTimer = SleepTimerOption.OFF) }
            }
        }
        _uiState.update {
            it.copy(
                sleepTimer = option,
                statusBannerMessage = if (option == SleepTimerOption.OFF) {
                    strings.msgSleepTimerOff
                } else {
                    "${strings.msgSleepTimerSetPrefix} $label"
                }
            )
        }
    }

    private fun handleTrackCompleted() {
        val state = _uiState.value
        if (state.sleepTimer == SleepTimerOption.END_OF_SURAH) {
            _uiState.update { it.copy(sleepTimer = SleepTimerOption.OFF) }
            return
        }
        when (state.repeatMode) {
            RepeatMode.ONE -> playSurah(state.currentTrack.surah, state.currentTrack.qari)
            RepeatMode.ALL -> skipNext()
            RepeatMode.OFF -> if (state.autoPlayNext) {
                val index = state.surahs.indexOfFirst { it.number == state.currentTrack.surah.number }
                if (index in 0 until state.surahs.lastIndex) {
                    playSurah(state.surahs[index + 1], state.currentTrack.qari)
                }
            }
        }
    }

    // Independent Nature Sounds Controls
    fun toggleNatureSound(id: NatureSoundId) {
        val current = _uiState.value.natureSounds.firstOrNull { it.id == id } ?: return
        val nextPlaying = !current.isPlaying
        if (nextPlaying) {
            natureSoundEngine.startSound(id, current.volume)
        } else {
            natureSoundEngine.stopSound(id)
        }
        _uiState.update { state ->
            state.copy(
                natureSounds = state.natureSounds.map {
                    if (it.id == id) it.copy(isPlaying = nextPlaying) else it
                }
            )
        }
    }

    fun setNatureSoundVolume(id: NatureSoundId, volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        natureSoundEngine.setVolume(id, clamped)
        _uiState.update { state ->
            state.copy(
                natureSounds = state.natureSounds.map {
                    if (it.id == id) it.copy(volume = clamped) else it
                }
            )
        }
    }

    fun stopAllNatureSounds() {
        natureSoundEngine.stopAll()
        _uiState.update { state ->
            state.copy(
                natureSounds = state.natureSounds.map { it.copy(isPlaying = false) }
            )
        }
    }

    fun toggleFavoriteSurah(surahNumber: Int) {
        _uiState.update { state ->
            val updated = state.favoriteSurahNumbers.toMutableSet()
            if (!updated.add(surahNumber)) {
                updated.remove(surahNumber)
            }
            prefs.saveFavoriteSurahs(updated)
            state.copy(favoriteSurahNumbers = updated)
        }
    }

    fun toggleFavoriteQari(qariId: String) {
        _uiState.update { state ->
            val updated = state.favoriteQariIds.toMutableSet()
            if (!updated.add(qariId)) {
                updated.remove(qariId)
            }
            prefs.saveFavoriteQaris(updated)
            state.copy(favoriteQariIds = updated)
        }
    }

    fun toggleDownloadPreview(surah: Surah, qari: Qari = _uiState.value.currentTrack.qari) {
        val strings = currentStrings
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
                    "${surah.name}: ${strings.msgRemovedDownload}"
                } else {
                    "${surah.name}: ${strings.msgAddedDownload}"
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
        val cleanDesc = description.trim().ifEmpty { currentStrings.playlistsSubtitle }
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
                statusBannerMessage = "${currentStrings.msgCreatedPlaylistPrefix} $cleanTitle"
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
            val targetName = updated.find { it.id == playlistId }?.title ?: ""
            state.copy(
                playlists = updated,
                statusBannerMessage = "${currentStrings.msgAddedToPlaylistPrefix} $targetName"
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

    fun selectQari(qari: Qari) {
        prefs.saveLastQariId(qari.id)
        _uiState.update { state ->
            state.copy(
                currentTrack = state.currentTrack.copy(qari = qari, progressSeconds = 0),
                statusBannerMessage = "${currentStrings.msgSelectedQariPrefix} ${qari.name}"
            )
        }
    }

    fun setAutoPlayNext(enabled: Boolean) {
        prefs.saveAutoPlayNext(enabled)
        _uiState.update { it.copy(autoPlayNext = enabled) }
    }

    fun setGaplessPlayback(enabled: Boolean) {
        prefs.saveGapless(enabled)
        _uiState.update { it.copy(gaplessPlayback = enabled) }
    }

    fun setWifiOnlyDownloads(enabled: Boolean) {
        prefs.saveWifiOnly(enabled)
        _uiState.update { it.copy(wifiOnlyDownloads = enabled) }
    }

    fun setAudioQuality(option: AudioQualityOption) {
        prefs.saveAudioQuality(option)
        _uiState.update { it.copy(audioQuality = option) }
    }

    fun clearRecentHistory() {
        _uiState.update {
            it.copy(
                recentlyPlayed = emptyList(),
                statusBannerMessage = currentStrings.msgHistoryCleared
            )
        }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        sleepTimerJob?.cancel()
        quranAudioEngine.release()
        natureSoundEngine.stopAll()
    }
}
