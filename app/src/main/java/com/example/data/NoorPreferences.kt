package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.i18n.AppLanguage
import com.example.model.AudioQualityOption
import com.example.ui.theme.NoorThemePreference

class NoorPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadLanguage(): AppLanguage =
        AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code))

    fun saveLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun loadTheme(): NoorThemePreference {
        val raw = prefs.getString(KEY_THEME, NoorThemePreference.SYSTEM.name)
        return NoorThemePreference.entries.firstOrNull { it.name == raw } ?: NoorThemePreference.SYSTEM
    }

    fun saveTheme(theme: NoorThemePreference) {
        prefs.edit().putString(KEY_THEME, theme.name).apply()
    }

    fun loadVolume(): Float = prefs.getFloat(KEY_VOLUME, 0.85f).coerceIn(0f, 1f)

    fun saveVolume(volume: Float) {
        prefs.edit().putFloat(KEY_VOLUME, volume.coerceIn(0f, 1f)).apply()
    }

    fun loadPlaybackSpeed(): Float = prefs.getFloat(KEY_SPEED, 1.0f)

    fun savePlaybackSpeed(speed: Float) {
        prefs.edit().putFloat(KEY_SPEED, speed).apply()
    }

    fun loadAudioQuality(): AudioQualityOption {
        val raw = prefs.getString(KEY_QUALITY, AudioQualityOption.HIGH.name)
        return AudioQualityOption.entries.firstOrNull { it.name == raw } ?: AudioQualityOption.HIGH
    }

    fun saveAudioQuality(option: AudioQualityOption) {
        prefs.edit().putString(KEY_QUALITY, option.name).apply()
    }

    fun loadAutoPlayNext(): Boolean = prefs.getBoolean(KEY_AUTO_PLAY, true)

    fun saveAutoPlayNext(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_PLAY, enabled).apply()
    }

    fun loadGapless(): Boolean = prefs.getBoolean(KEY_GAPLESS, true)

    fun saveGapless(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_GAPLESS, enabled).apply()
    }

    fun loadWifiOnly(): Boolean = prefs.getBoolean(KEY_WIFI_ONLY, true)

    fun saveWifiOnly(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WIFI_ONLY, enabled).apply()
    }

    fun loadFavoriteSurahs(): Set<Int> {
        val raw = prefs.getStringSet(KEY_FAV_SURAHS, null) ?: return setOf(1, 18, 55, 67)
        return raw.mapNotNull { it.toIntOrNull() }.toSet()
    }

    fun saveFavoriteSurahs(numbers: Set<Int>) {
        prefs.edit().putStringSet(KEY_FAV_SURAHS, numbers.map { it.toString() }.toSet()).apply()
    }

    fun loadFavoriteQaris(): Set<String> =
        prefs.getStringSet(KEY_FAV_QARIS, setOf("alafasy", "muaiqly")) ?: setOf("alafasy", "muaiqly")

    fun saveFavoriteQaris(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_FAV_QARIS, ids).apply()
    }

    fun loadLastQariId(): String = prefs.getString(KEY_LAST_QARI, "alafasy") ?: "alafasy"

    fun saveLastQariId(id: String) {
        prefs.edit().putString(KEY_LAST_QARI, id).apply()
    }

    fun loadLastSurahNumber(): Int = prefs.getInt(KEY_LAST_SURAH, 1)

    fun saveLastSurahNumber(number: Int) {
        prefs.edit().putInt(KEY_LAST_SURAH, number).apply()
    }

    private companion object {
        const val PREFS_NAME = "noor_audio_preferences"
        const val KEY_LANGUAGE = "language"
        const val KEY_THEME = "theme"
        const val KEY_VOLUME = "volume"
        const val KEY_SPEED = "playback_speed"
        const val KEY_QUALITY = "audio_quality"
        const val KEY_AUTO_PLAY = "auto_play"
        const val KEY_GAPLESS = "gapless"
        const val KEY_WIFI_ONLY = "wifi_only"
        const val KEY_FAV_SURAHS = "fav_surahs"
        const val KEY_FAV_QARIS = "fav_qaris"
        const val KEY_LAST_QARI = "last_qari"
        const val KEY_LAST_SURAH = "last_surah"
    }
}
