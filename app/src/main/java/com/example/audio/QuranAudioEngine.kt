package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.PowerManager
import com.example.model.PlaybackStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class QuranEngineState(
    val status: PlaybackStatus = PlaybackStatus.IDLE,
    val positionSeconds: Int = 0,
    val durationSeconds: Int = 0,
    val bufferedPercent: Int = 0,
    val errorMessage: String? = null
)

class QuranAudioEngine(
    context: Context,
    private val onTrackCompleted: () -> Unit
) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null
    private var currentUrl: String? = null
    private var currentVolume: Float = 0.85f
    private var currentSpeed: Float = 1.0f
    private var audioFocusRequest: AudioFocusRequest? = null

    private val _state = MutableStateFlow(QuranEngineState())
    val state: StateFlow<QuranEngineState> = _state.asStateFlow()

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { focusChange ->
        when (focusChange) {
            AudioManager.AUDIOFOCUS_LOSS,
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> pause()
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                runCatching { mediaPlayer?.setVolume(currentVolume * 0.35f, currentVolume * 0.35f) }
            }
            AudioManager.AUDIOFOCUS_GAIN -> {
                runCatching { mediaPlayer?.setVolume(currentVolume, currentVolume) }
            }
        }
    }

    fun playStream(url: String, startAtSeconds: Int = 0, speed: Float = currentSpeed, volume: Float = currentVolume) {
        currentUrl = url
        currentSpeed = speed
        currentVolume = volume.coerceIn(0f, 1f)

        stopProgressPolling()
        releasePlayerOnly()

        _state.update {
            it.copy(
                status = PlaybackStatus.LOADING,
                positionSeconds = startAtSeconds,
                bufferedPercent = 0,
                errorMessage = null
            )
        }

        if (!requestAudioFocus()) {
            _state.update {
                it.copy(
                    status = PlaybackStatus.ERROR,
                    errorMessage = "Audio focus denied by system"
                )
            }
            return
        }

        try {
            val player = MediaPlayer().apply {
                setWakeMode(appContext, PowerManager.PARTIAL_WAKE_LOCK)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(url)
                setOnPreparedListener { mp ->
                    val durSec = (mp.duration / 1000).coerceAtLeast(1)
                    if (startAtSeconds in 1 until durSec) {
                        mp.seekTo(startAtSeconds * 1000)
                    }
                    mp.setVolume(currentVolume, currentVolume)
                    applySpeedSafely(mp, currentSpeed)
                    mp.start()
                    _state.update {
                        it.copy(
                            status = PlaybackStatus.PLAYING,
                            durationSeconds = durSec,
                            positionSeconds = (mp.currentPosition / 1000).coerceAtLeast(0),
                            errorMessage = null
                        )
                    }
                    startProgressPolling()
                }
                setOnBufferingUpdateListener { _, percent ->
                    _state.update { it.copy(bufferedPercent = percent) }
                }
                setOnCompletionListener {
                    stopProgressPolling()
                    _state.update {
                        it.copy(
                            status = PlaybackStatus.PAUSED,
                            positionSeconds = it.durationSeconds
                        )
                    }
                    onTrackCompleted()
                }
                setOnErrorListener { _, what, extra ->
                    stopProgressPolling()
                    _state.update {
                        it.copy(
                            status = PlaybackStatus.ERROR,
                            errorMessage = "Stream error ($what/$extra)"
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (t: Throwable) {
            _state.update {
                it.copy(
                    status = PlaybackStatus.ERROR,
                    errorMessage = t.localizedMessage ?: "Failed to load audio stream"
                )
            }
        }
    }

    fun pause() {
        val player = mediaPlayer ?: return
        runCatching {
            if (player.isPlaying) {
                player.pause()
            }
        }
        stopProgressPolling()
        if (_state.value.status == PlaybackStatus.PLAYING) {
            _state.update { it.copy(status = PlaybackStatus.PAUSED) }
        }
    }

    fun resume(fallbackUrl: String? = currentUrl) {
        val player = mediaPlayer
        if (player != null && _state.value.status == PlaybackStatus.PAUSED) {
            if (requestAudioFocus()) {
                runCatching {
                    player.setVolume(currentVolume, currentVolume)
                    applySpeedSafely(player, currentSpeed)
                    player.start()
                    _state.update { it.copy(status = PlaybackStatus.PLAYING, errorMessage = null) }
                    startProgressPolling()
                }.onFailure {
                    if (fallbackUrl != null) {
                        playStream(fallbackUrl, _state.value.positionSeconds, currentSpeed, currentVolume)
                    }
                }
            }
        } else if (fallbackUrl != null) {
            playStream(fallbackUrl, _state.value.positionSeconds, currentSpeed, currentVolume)
        }
    }

    fun seekTo(seconds: Int) {
        val player = mediaPlayer
        val clamped = seconds.coerceAtLeast(0)
        _state.update { it.copy(positionSeconds = clamped) }
        if (player != null && (_state.value.status == PlaybackStatus.PLAYING || _state.value.status == PlaybackStatus.PAUSED)) {
            runCatching { player.seekTo(clamped * 1000) }
        }
    }

    fun setVolume(volume: Float) {
        currentVolume = volume.coerceIn(0f, 1f)
        runCatching { mediaPlayer?.setVolume(currentVolume, currentVolume) }
    }

    fun setSpeed(speed: Float) {
        currentSpeed = speed
        val player = mediaPlayer ?: return
        if (_state.value.status == PlaybackStatus.PLAYING || _state.value.status == PlaybackStatus.PAUSED) {
            applySpeedSafely(player, speed)
        }
    }

    fun release() {
        stopProgressPolling()
        releasePlayerOnly()
        abandonAudioFocus()
    }

    private fun applySpeedSafely(player: MediaPlayer, speed: Float) {
        runCatching {
            val wasPlaying = player.isPlaying
            val params = player.playbackParams
            params.speed = speed.coerceIn(0.5f, 2.0f)
            player.playbackParams = params
            if (!wasPlaying && player.isPlaying) {
                player.pause()
            }
        }
    }

    private fun startProgressPolling() {
        stopProgressPolling()
        progressJob = scope.launch {
            while (isActive) {
                val player = mediaPlayer
                if (player != null && _state.value.status == PlaybackStatus.PLAYING) {
                    runCatching {
                        val pos = (player.currentPosition / 1000).coerceAtLeast(0)
                        val dur = (player.duration / 1000).coerceAtLeast(_state.value.durationSeconds)
                        _state.update { it.copy(positionSeconds = pos, durationSeconds = dur) }
                    }
                }
                delay(500L)
            }
        }
    }

    private fun stopProgressPolling() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun releasePlayerOnly() {
        runCatching { mediaPlayer?.reset() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }

    private fun requestAudioFocus(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val request = audioFocusRequest ?: AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setOnAudioFocusChangeListener(focusChangeListener)
                .build()
                .also { audioFocusRequest = it }
            audioManager.requestAudioFocus(request) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                focusChangeListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    private fun abandonAudioFocus() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        } else {
            @Suppress("DEPRECATION")
            audioManager.abandonAudioFocus(focusChangeListener)
        }
    }
}
