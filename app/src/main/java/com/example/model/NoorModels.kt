package com.example.model

import androidx.annotation.DrawableRes

enum class RevelationType(val label: String) {
    MAKKI("Makki"),
    MADANI("Madani")
}

enum class RecitationStyle(val label: String) {
    MURATTAL("Murattal"),
    MUJAWWAD("Mujawwad"),
    HARAMAIN("Haramain"),
    CLASSIC("Classic")
}

enum class RepeatMode(val label: String) {
    OFF("Repeat Off"),
    ONE("Repeat One"),
    ALL("Repeat All")
}

enum class SleepTimerOption(val label: String, val minutes: Int?) {
    OFF("Off", null),
    MIN_15("15 minutes", 15),
    MIN_30("30 minutes", 30),
    MIN_45("45 minutes", 45),
    MIN_60("60 minutes", 60),
    END_OF_SURAH("End of Surah", -1)
}

enum class AudioQualityOption(val label: String, val detail: String) {
    HIGH("High Quality", "192 kbps • Studio clarity"),
    STANDARD("Standard", "128 kbps • Balanced"),
    SAVER("Data Saver", "64 kbps • Lightweight")
}

enum class DownloadPreviewStatus(val label: String) {
    PREVIEW_QUEUED("Preview Queued • Audio pending"),
    PREVIEW_PAUSED("Preview Paused"),
    NOT_DOWNLOADED("Not Downloaded")
}

data class Qari(
    val id: String,
    val name: String,
    val country: String,
    val style: RecitationStyle,
    val bio: String,
    val surahCount: Int,
    @DrawableRes val artworkRes: Int,
    val isFeatured: Boolean = false
)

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
