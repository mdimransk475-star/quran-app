package com.example.model

import androidx.annotation.DrawableRes

enum class RevelationType {
    MAKKI,
    MADANI
}

enum class RecitationStyle(val label: String) {
    MURATTAL("Murattal"),
    MUJAWWAD("Mujawwad"),
    HARAMAIN("Haramain"),
    CLASSIC("Classic")
}

enum class RepeatMode {
    OFF,
    ONE,
    ALL
}

enum class PlaybackStatus {
    IDLE,
    LOADING,
    PLAYING,
    PAUSED,
    ERROR
}

enum class SleepTimerOption(val minutes: Int?) {
    OFF(null),
    MIN_15(15),
    MIN_30(30),
    MIN_45(45),
    MIN_60(60),
    END_OF_SURAH(-1)
}

enum class AudioQualityOption {
    HIGH,
    STANDARD,
    SAVER
}

enum class DownloadPreviewStatus {
    PREVIEW_QUEUED,
    PREVIEW_PAUSED,
    NOT_DOWNLOADED
}

enum class NatureSoundId {
    BIRDS,
    WATER,
    RAIN,
    WIND,
    DUCKS,
    FOREST
}

data class NatureSoundState(
    val id: NatureSoundId,
    val isPlaying: Boolean = false,
    val volume: Float = 0.65f
)

data class Qari(
    val id: String,
    val name: String,
    val country: String,
    val style: RecitationStyle,
    val bio: String,
    val surahCount: Int,
    @DrawableRes val artworkRes: Int,
    val photoUrl: String?,
    val audioBaseUrl: String,
    val isFeatured: Boolean = false
) {
    fun streamUrlFor(surahNumber: Int): String {
        val padded = surahNumber.coerceIn(1, 114).toString().padStart(3, '0')
        return "$audioBaseUrl/$padded.mp3"
    }

    val initials: String
        get() = name
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
}

data class Surah(
    val number: Int,
    val name: String,
    val englishMeaning: String,
    val versesCount: Int,
    val revelationType: RevelationType,
    val juzLabel: String,
    val durationSeconds: Int,
    @DrawableRes val artworkRes: Int,
    val isPopular: Boolean = false
)

data class AudioTrack(
    val surah: Surah,
    val qari: Qari,
    val progressSeconds: Int = 0
)

data class Playlist(
    val id: String,
    val title: String,
    val description: String,
    val surahNumbers: List<Int>,
    val qariId: String,
    @DrawableRes val artworkRes: Int
)

data class DownloadPreviewItem(
    val id: String,
    val surah: Surah,
    val qari: Qari,
    val estimatedSizeMb: Double,
    val status: DownloadPreviewStatus
)

fun formatDuration(totalSeconds: Int): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    val hours = safeSeconds / 3600
    val minutes = (safeSeconds % 3600) / 60
    val seconds = safeSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
