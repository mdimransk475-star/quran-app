package com.example.data

import com.example.R
import com.example.model.AudioTrack
import com.example.model.DownloadPreviewItem
import com.example.model.DownloadPreviewStatus
import com.example.model.NatureSoundId
import com.example.model.NatureSoundState
import com.example.model.Playlist
import com.example.model.Qari
import com.example.model.RecitationStyle
import com.example.model.RevelationType
import com.example.model.Surah

object MockNoorData {

    val qaris: List<Qari> = listOf(
        Qari(
            id = "alafasy",
            name = "Mishary Rashid Alafasy",
            country = "Kuwait",
            style = RecitationStyle.MURATTAL,
            bio = "Renowned for melodic clarity, balanced pacing, and deeply moving tonal resonance.",
            surahCount = 114,
            artworkRes = R.drawable.img_player_art_emerald,
            photoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/%D0%9C%D0%B8%D1%88%D0%B0%D1%80%D0%B8_%D0%A0%D0%B0%D1%88%D0%B8%D0%B4.jpg?width=480",
            audioBaseUrl = "https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee",
            isFeatured = true
        ),
        Qari(
            id = "muaiqly",
            name = "Maher Al-Muaiqly",
            country = "Saudi Arabia",
            style = RecitationStyle.HARAMAIN,
            bio = "Imam of Masjid al-Haram known for serene, composed, and reassuring midnight recitations.",
            surahCount = 114,
            artworkRes = R.drawable.img_art_night,
            photoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Maher_Al_Mueaqly.jpg?width=480",
            audioBaseUrl = "https://download.quranicaudio.com/quran/maher_almu3aiqly",
            isFeatured = true
        ),
        Qari(
            id = "al_dosari",
            name = "Yasser Al-Dosari",
            country = "Saudi Arabia",
            style = RecitationStyle.HARAMAIN,
            bio = "Celebrated for expressive, soaring cadence and deeply reflective Taraweeh recitations.",
            surahCount = 114,
            artworkRes = R.drawable.img_art_dawn,
            photoUrl = null, // No verified Wikimedia Commons portrait available; uses elegant monogram placeholder
            audioBaseUrl = "https://download.quranicaudio.com/quran/yasser_ad-dussary",
            isFeatured = true
        ),
        Qari(
            id = "abdul_basit",
            name = "Abdul Basit Abdus Samad",
            country = "Egypt",
            style = RecitationStyle.MUJAWWAD,
            bio = "Master of classical Egyptian Tajweed artistry with unforgettable breath control and depth.",
            surahCount = 114,
            artworkRes = R.drawable.img_player_art_emerald,
            photoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Abdul_Basit_Abd_us-Samad.jpg?width=480",
            audioBaseUrl = "https://download.quranicaudio.com/quran/abdul_basit_mujawwad",
            isFeatured = true
        ),
        Qari(
            id = "al_husary",
            name = "Mahmoud Khalil Al-Husary",
            country = "Egypt",
            style = RecitationStyle.CLASSIC,
            bio = "Benchmark voice of measured Murattal precision and timeless classical Tajweed discipline.",
            surahCount = 114,
            artworkRes = R.drawable.img_art_dawn,
            photoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Hussary.jpg?width=480",
            audioBaseUrl = "https://download.quranicaudio.com/quran/hussary",
            isFeatured = false
        ),
        Qari(
            id = "al_ghamdi",
            name = "Saad Al-Ghamdi",
            country = "Saudi Arabia",
            style = RecitationStyle.MURATTAL,
            bio = "Gentle, flowing recitation style favored for daily study, commute, and calm reflection.",
            surahCount = 114,
            artworkRes = R.drawable.img_art_night,
            photoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Saad_al_Ghamdi.jpg?width=480",
            audioBaseUrl = "https://download.quranicaudio.com/quran/saad_al-ghaamidi",
            isFeatured = false
        ),
        Qari(
            id = "as_sudais",
            name = "Abdur-Rahman As-Sudais",
            country = "Saudi Arabia",
            style = RecitationStyle.HARAMAIN,
            bio = "Iconic voice of Makkah's Grand Mosque with commanding, devotional poise.",
            surahCount = 114,
            artworkRes = R.drawable.img_player_art_emerald,
            photoUrl = "https://commons.wikimedia.org/wiki/Special:FilePath/Abdul-Rahman_Al-Sudais_(Cropped,_2011).jpg?width=480",
            audioBaseUrl = "https://download.quranicaudio.com/quran/abdurrahmaan_as-sudais",
            isFeatured = false
        ),
        Qari(
            id = "al_minshawi",
            name = "Muhammad Siddiq Al-Minshawi",
            country = "Egypt",
            style = RecitationStyle.CLASSIC,
            bio = "Deeply spiritual, contemplative recitation revered across generations for soulful humility.",
            surahCount = 114,
            artworkRes = R.drawable.img_art_night,
            photoUrl = null, // No verified Wikimedia Commons portrait available; uses elegant monogram placeholder
            audioBaseUrl = "https://download.quranicaudio.com/quran/muhammad_siddeeq_al-minshaawee",
            isFeatured = false
        )
    )

    val surahs: List<Surah> = listOf(
        Surah(1, "Al-Fatihah", "The Opening", 7, RevelationType.MAKKI, "Juz 1", 62, R.drawable.img_player_art_emerald, isPopular = true),
        Surah(2, "Al-Baqarah", "The Cow", 286, RevelationType.MADANI, "Juz 1–3", 8240, R.drawable.img_art_dawn, isPopular = true),
        Surah(3, "Ali 'Imran", "Family of Imran", 200, RevelationType.MADANI, "Juz 3–4", 4680, R.drawable.img_art_night),
        Surah(12, "Yusuf", "Prophet Joseph", 111, RevelationType.MAKKI, "Juz 12–13", 2340, R.drawable.img_art_dawn, isPopular = true),
        Surah(18, "Al-Kahf", "The Cave", 110, RevelationType.MAKKI, "Juz 15–16", 1985, R.drawable.img_player_art_emerald, isPopular = true),
        Surah(19, "Maryam", "Mary", 98, RevelationType.MAKKI, "Juz 16", 1190, R.drawable.img_art_dawn),
        Surah(20, "Ta-Ha", "Ta-Ha", 135, RevelationType.MAKKI, "Juz 16", 1620, R.drawable.img_art_night),
        Surah(24, "An-Nur", "The Light", 64, RevelationType.MADANI, "Juz 18", 1480, R.drawable.img_player_art_emerald),
        Surah(36, "Ya-Sin", "Ya-Sin", 83, RevelationType.MAKKI, "Juz 22–23", 945, R.drawable.img_art_night, isPopular = true),
        Surah(55, "Ar-Rahman", "The Most Merciful", 78, RevelationType.MADANI, "Juz 27", 615, R.drawable.img_player_art_emerald, isPopular = true),
        Surah(56, "Al-Waqi'ah", "The Inevitable", 96, RevelationType.MAKKI, "Juz 27", 590, R.drawable.img_art_dawn),
        Surah(67, "Al-Mulk", "The Sovereignty", 30, RevelationType.MAKKI, "Juz 29", 475, R.drawable.img_art_night, isPopular = true),
        Surah(73, "Al-Muzzammil", "The Enshrouded One", 20, RevelationType.MAKKI, "Juz 29", 310, R.drawable.img_art_night),
        Surah(78, "An-Naba", "The Tidings", 40, RevelationType.MAKKI, "Juz 30", 285, R.drawable.img_art_dawn),
        Surah(87, "Al-A'la", "The Most High", 19, RevelationType.MAKKI, "Juz 30", 125, R.drawable.img_player_art_emerald),
        Surah(93, "Ad-Duhaa", "The Morning Hours", 11, RevelationType.MAKKI, "Juz 30", 95, R.drawable.img_art_dawn, isPopular = true),
        Surah(94, "Ash-Sharh", "The Relief", 8, RevelationType.MAKKI, "Juz 30", 64, R.drawable.img_art_dawn),
        Surah(97, "Al-Qadr", "The Power", 5, RevelationType.MAKKI, "Juz 30", 48, R.drawable.img_art_night),
        Surah(103, "Al-'Asr", "The Declining Day", 3, RevelationType.MAKKI, "Juz 30", 34, R.drawable.img_art_dawn),
        Surah(112, "Al-Ikhlas", "The Sincerity", 4, RevelationType.MAKKI, "Juz 30", 30, R.drawable.img_player_art_emerald),
        Surah(113, "Al-Falaq", "The Daybreak", 5, RevelationType.MAKKI, "Juz 30", 42, R.drawable.img_art_dawn),
        Surah(114, "An-Nas", "Mankind", 6, RevelationType.MAKKI, "Juz 30", 46, R.drawable.img_art_night)
    )

    val initialPlaylists: List<Playlist> = listOf(
        Playlist(
            id = "pl_morning",
            title = "Morning Serenity",
            description = "Uplifting short & medium chapters for calm early morning listening.",
            surahNumbers = listOf(1, 55, 93, 94, 112),
            qariId = "alafasy",
            artworkRes = R.drawable.img_art_dawn
        ),
        Playlist(
            id = "pl_night",
            title = "Nightly Peace",
            description = "Soothing evening recitations before rest.",
            surahNumbers = listOf(67, 73, 97, 113, 114),
            qariId = "muaiqly",
            artworkRes = R.drawable.img_art_night
        ),
        Playlist(
            id = "pl_friday",
            title = "Friday Illumination",
            description = "Al-Kahf and contemplative reflections for Jumu'ah.",
            surahNumbers = listOf(18, 24, 36),
            qariId = "al_dosari",
            artworkRes = R.drawable.img_player_art_emerald
        )
    )

    val initialRecentTracks: List<AudioTrack> = listOf(
        AudioTrack(surah = surahs[0], qari = qaris[0], progressSeconds = 0),
        AudioTrack(surah = surahs[9], qari = qaris[1], progressSeconds = 0),
        AudioTrack(surah = surahs[11], qari = qaris[2], progressSeconds = 0),
        AudioTrack(surah = surahs[15], qari = qaris[0], progressSeconds = 0)
    )

    val initialDownloadPreviewItems: List<DownloadPreviewItem> = listOf(
        DownloadPreviewItem(
            id = "dl_1",
            surah = surahs[4],
            qari = qaris[0],
            estimatedSizeMb = 28.4,
            status = DownloadPreviewStatus.PREVIEW_QUEUED
        ),
        DownloadPreviewItem(
            id = "dl_2",
            surah = surahs[9],
            qari = qaris[1],
            estimatedSizeMb = 11.2,
            status = DownloadPreviewStatus.PREVIEW_PAUSED
        )
    )

    val initialNatureSounds: List<NatureSoundState> =
        NatureSoundId.entries.map { NatureSoundState(id = it, isPlaying = false, volume = 0.65f) }
}
