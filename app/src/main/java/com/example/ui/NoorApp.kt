package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DownloadForOffline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.Surah
import com.example.ui.components.AddToPlaylistBottomSheet
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.NoorLogoMark
import com.example.ui.screens.AudioPlayerScreen
import com.example.ui.screens.CreatePlaylistDialog
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryHubScreen
import com.example.ui.screens.LibraryTab
import com.example.ui.screens.PlaylistsContent
import com.example.ui.screens.QariLibraryContent
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StandaloneHeaderScreen
import com.example.ui.screens.SurahLibraryContent
import com.example.ui.theme.LocalNoorAccents
import com.example.ui.theme.NoorTheme
import com.example.ui.theme.NoorThemePreference
import com.example.viewmodel.NoorViewModel

object NoorRoutes {
    const val HOME = "home"
    const val LIBRARY = "library"
    const val DOWNLOADS = "downloads"
    const val FAVORITES = "favorites"
    const val SETTINGS = "settings"
    const val QARI_LIBRARY = "qari_library"
    const val SURAH_LIBRARY = "surah_library"
    const val PLAYLISTS = "playlists"
}

private data class NoorTopDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topDestinations = listOf(
    NoorTopDestination(NoorRoutes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    NoorTopDestination(NoorRoutes.LIBRARY, "Library", Icons.Rounded.LibraryMusic, Icons.Outlined.LibraryMusic),
    NoorTopDestination(NoorRoutes.DOWNLOADS, "Downloads", Icons.Rounded.DownloadForOffline, Icons.Outlined.DownloadForOffline),
    NoorTopDestination(NoorRoutes.FAVORITES, "Favorites", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder),
    NoorTopDestination(NoorRoutes.SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
)

@Composable
fun NoorApp(
    noorViewModel: NoorViewModel = viewModel()
) {
    val uiState by noorViewModel.uiState.collectAsStateWithLifecycle()

    NoorTheme(themePreference = uiState.themePreference) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val snackbarHostState = remember { SnackbarHostState() }

        var isPlayerExpanded by remember { mutableStateOf(false) }
        var playlistSheetSurah by remember { mutableStateOf<Surah?>(null) }
        var showCreatePlaylistFromSheet by remember { mutableStateOf(false) }

        LaunchedEffect(uiState.statusBannerMessage) {
            val msg = uiState.statusBannerMessage
            if (msg != null) {
                snackbarHostState.showSnackbar(msg)
                noorViewModel.consumeStatusMessage()
            }
        }

        BackHandler(enabled = isPlayerExpanded) {
            isPlayerExpanded = false
        }

        fun navigateTopLevel(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = {
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier.padding(bottom = if (useNavigationRail) 76.dp else 72.dp)
                    )
                },
                bottomBar = {
                    if (!useNavigationRail && !isPlayerExpanded) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            MiniPlayerBar(
                                track = uiState.currentTrack,
                                isPlaying = uiState.isPreviewActive,
                                onOpenPlayer = { isPlayerExpanded = true },
                                onTogglePlay = { noorViewModel.togglePlayPause() },
                                onNext = { noorViewModel.skipNext() }
                            )
                            NoorBottomBar(
                                currentDestination = currentDestination,
                                onNavigate = ::navigateTopLevel
                            )
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail && !isPlayerExpanded) {
                        NoorNavRail(
                            currentDestination = currentDestination,
                            onNavigate = ::navigateTopLevel
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .statusBarsPadding(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = NoorRoutes.HOME,
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 980.dp)
                        ) {
                            composable(NoorRoutes.HOME) {
                                HomeScreen(
                                    uiState = uiState,
                                    onResumeContinueListening = { noorViewModel.resumeContinueListening() },
                                    onOpenPlayer = { isPlayerExpanded = true },
                                    onNavigateToQaris = { navController.navigate(NoorRoutes.QARI_LIBRARY) },
                                    onNavigateToSurahs = { navController.navigate(NoorRoutes.SURAH_LIBRARY) },
                                    onNavigateToDownloads = { navigateTopLevel(NoorRoutes.DOWNLOADS) },
                                    onNavigateToFavorites = { navigateTopLevel(NoorRoutes.FAVORITES) },
                                    onNavigateToPlaylists = { navController.navigate(NoorRoutes.PLAYLISTS) },
                                    onSelectQari = { qari ->
                                        noorViewModel.selectQariForListening(qari)
                                        navController.navigate(NoorRoutes.SURAH_LIBRARY)
                                    },
                                    onToggleFavoriteQari = { noorViewModel.toggleFavoriteQari(it) },
                                    onPlaySurah = { surah ->
                                        noorViewModel.selectTrack(surah)
                                        isPlayerExpanded = true
                                    },
                                    onToggleFavoriteSurah = { noorViewModel.toggleFavoriteSurah(it) },
                                    onOpenPlaylistSheet = { playlistSheetSurah = it },
                                    onToggleDownloadPreview = { noorViewModel.toggleDownloadPreview(it) },
                                    onCycleTheme = {
                                        val next = when (uiState.themePreference) {
                                            NoorThemePreference.SYSTEM -> NoorThemePreference.DARK
                                            NoorThemePreference.DARK -> NoorThemePreference.LIGHT
                                            NoorThemePreference.LIGHT -> NoorThemePreference.SYSTEM
                                        }
                                        noorViewModel.setThemePreference(next)
                                    }
                                )
                            }

                            composable(NoorRoutes.LIBRARY) {
                                LibraryHubScreen(
                                    uiState = uiState,
                                    initialTab = LibraryTab.SURAHS,
                                    onPlaySurah = { surah ->
                                        noorViewModel.selectTrack(surah)
                                        isPlayerExpanded = true
                                    },
                                    onToggleFavoriteSurah = { noorViewModel.toggleFavoriteSurah(it) },
                                    onOpenPlaylistSheet = { playlistSheetSurah = it },
                                    onToggleDownloadPreview = { noorViewModel.toggleDownloadPreview(it) },
                                    onSelectQari = { noorViewModel.selectQariForListening(it) },
                                    onToggleFavoriteQari = { noorViewModel.toggleFavoriteQari(it) },
                                    onCreatePlaylist = { title, desc -> noorViewModel.createPlaylist(title, desc) },
                                    onDeletePlaylist = { noorViewModel.deletePlaylist(it) },
                                    onRemoveSurahFromPlaylist = { plId, surahNum ->
                                        noorViewModel.removeSurahFromPlaylist(plId, surahNum)
                                    }
                                )
                            }

                            composable(NoorRoutes.QARI_LIBRARY) {
                                StandaloneHeaderScreen(
                                    title = "Qari Library",
                                    subtitle = "Select a reciter for your listening session",
                                    onBack = { navController.popBackStack() }
                                ) {
                                    QariLibraryContent(
                                        uiState = uiState,
                                        onSelectQari = { qari ->
                                            noorViewModel.selectQariForListening(qari)
                                            navController.navigate(NoorRoutes.SURAH_LIBRARY)
                                        },
                                        onToggleFavoriteQari = { noorViewModel.toggleFavoriteQari(it) }
                                    )
                                }
                            }

                            composable(NoorRoutes.SURAH_LIBRARY) {
                                StandaloneHeaderScreen(
                                    title = "Surah Library",
                                    subtitle = "Chapters of the Noble Quran (Audio)",
                                    onBack = { navController.popBackStack() }
                                ) {
                                    SurahLibraryContent(
                                        uiState = uiState,
                                        onPlaySurah = { surah ->
                                            noorViewModel.selectTrack(surah)
                                            isPlayerExpanded = true
                                        },
                                        onToggleFavoriteSurah = { noorViewModel.toggleFavoriteSurah(it) },
                                        onOpenPlaylistSheet = { playlistSheetSurah = it },
                                        onToggleDownloadPreview = { noorViewModel.toggleDownloadPreview(it) },
                                        onSwitchToQaris = { navController.navigate(NoorRoutes.QARI_LIBRARY) }
                                    )
                                }
                            }

                            composable(NoorRoutes.PLAYLISTS) {
                                StandaloneHeaderScreen(
                                    title = "Playlists",
                                    subtitle = "Curated Quran listening collections",
                                    onBack = { navController.popBackStack() }
                                ) {
                                    PlaylistsContent(
                                        uiState = uiState,
                                        onPlaySurah = { surah ->
                                            noorViewModel.selectTrack(surah)
                                            isPlayerExpanded = true
                                        },
                                        onCreatePlaylist = { title, desc -> noorViewModel.createPlaylist(title, desc) },
                                        onDeletePlaylist = { noorViewModel.deletePlaylist(it) },
                                        onRemoveSurahFromPlaylist = { plId, surahNum ->
                                            noorViewModel.removeSurahFromPlaylist(plId, surahNum)
                                        }
                                    )
                                }
                            }

                            composable(NoorRoutes.DOWNLOADS) {
                                DownloadsScreen(
                                    uiState = uiState,
                                    onToggleItemStatus = { noorViewModel.toggleDownloadItemStatus(it) },
                                    onRemoveItem = { noorViewModel.removeDownloadItem(it) },
                                    onClearQueue = { noorViewModel.clearDownloadQueue() },
                                    onBrowseLibrary = { navigateTopLevel(NoorRoutes.LIBRARY) }
                                )
                            }

                            composable(NoorRoutes.FAVORITES) {
                                FavoritesScreen(
                                    uiState = uiState,
                                    onPlaySurah = { surah ->
                                        noorViewModel.selectTrack(surah)
                                        isPlayerExpanded = true
                                    },
                                    onToggleFavoriteSurah = { noorViewModel.toggleFavoriteSurah(it) },
                                    onOpenPlaylistSheet = { playlistSheetSurah = it },
                                    onToggleDownloadPreview = { noorViewModel.toggleDownloadPreview(it) },
                                    onSelectQari = { qari ->
                                        noorViewModel.selectQariForListening(qari)
                                        navController.navigate(NoorRoutes.SURAH_LIBRARY)
                                    },
                                    onToggleFavoriteQari = { noorViewModel.toggleFavoriteQari(it) },
                                    onBrowseLibrary = { navigateTopLevel(NoorRoutes.LIBRARY) }
                                )
                            }

                            composable(NoorRoutes.SETTINGS) {
                                SettingsScreen(
                                    uiState = uiState,
                                    onThemeChange = { noorViewModel.setThemePreference(it) },
                                    onAudioQualityChange = { noorViewModel.setAudioQuality(it) },
                                    onAutoPlayChange = { noorViewModel.setAutoPlayNext(it) },
                                    onGaplessChange = { noorViewModel.setGaplessPlayback(it) },
                                    onWifiOnlyChange = { noorViewModel.setWifiOnlyDownloads(it) },
                                    onPlaybackSpeedChange = { noorViewModel.setPlaybackSpeed(it) },
                                    onClearHistory = { noorViewModel.clearRecentHistory() }
                                )
                            }
                        }

                        if (useNavigationRail && !isPlayerExpanded) {
                            MiniPlayerBar(
                                track = uiState.currentTrack,
                                isPlaying = uiState.isPreviewActive,
                                onOpenPlayer = { isPlayerExpanded = true },
                                onTogglePlay = { noorViewModel.togglePlayPause() },
                                onNext = { noorViewModel.skipNext() },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .widthIn(max = 620.dp)
                                    .padding(bottom = 12.dp)
                            )
                        }
                    }
                }
            }

            // Full-Screen Audio Player Overlay with smooth spring/slide transition
            AnimatedVisibility(
                visible = isPlayerExpanded,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                AudioPlayerScreen(
                    uiState = uiState,
                    onCollapse = { isPlayerExpanded = false },
                    onTogglePlayPause = { noorViewModel.togglePlayPause() },
                    onPrevious = { noorViewModel.skipPrevious() },
                    onNext = { noorViewModel.skipNext() },
                    onSeek = { noorViewModel.seekTo(it) },
                    onSpeedChange = { noorViewModel.setPlaybackSpeed(it) },
                    onCycleRepeat = { noorViewModel.cycleRepeatMode() },
                    onSelectSleepTimer = { noorViewModel.setSleepTimer(it) },
                    onToggleDownload = { noorViewModel.toggleDownloadPreview(uiState.currentTrack.surah) },
                    onToggleFavorite = { noorViewModel.toggleFavoriteSurah(uiState.currentTrack.surah.number) },
                    onOpenPlaylistSheet = { playlistSheetSurah = uiState.currentTrack.surah }
                )
            }
        }

        playlistSheetSurah?.let { surah ->
            AddToPlaylistBottomSheet(
                surah = surah,
                playlists = uiState.playlists,
                onDismiss = { playlistSheetSurah = null },
                onSelectPlaylist = { playlistId ->
                    noorViewModel.addSurahToPlaylist(playlistId, surah.number)
                },
                onCreateNewPlaylistClick = {
                    showCreatePlaylistFromSheet = true
                }
            )
        }

        if (showCreatePlaylistFromSheet) {
            CreatePlaylistDialog(
                onDismiss = { showCreatePlaylistFromSheet = false },
                onConfirm = { title, desc ->
                    noorViewModel.createPlaylist(title, desc)
                    showCreatePlaylistFromSheet = false
                }
            )
        }
    }
}

@Composable
private fun NoorBottomBar(
    currentDestination: androidx.navigation.NavDestination?,
    onNavigate: (String) -> Unit
) {
    val accents = LocalNoorAccents.current
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars,
        modifier = Modifier.testTag("bottom_navigation_bar")
    ) {
        topDestinations.forEach { destination ->
            val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true ||
                (destination.route == NoorRoutes.LIBRARY && currentDestination?.route in setOf(
                    NoorRoutes.QARI_LIBRARY,
                    NoorRoutes.SURAH_LIBRARY,
                    NoorRoutes.PLAYLISTS
                ))
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(destination.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = destination.label
                    )
                },
                label = {
                    Text(
                        text = destination.label,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = accents.gold,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                modifier = Modifier.testTag("nav_${destination.route}")
            )
        }
    }
}

@Composable
private fun NoorNavRail(
    currentDestination: androidx.navigation.NavDestination?,
    onNavigate: (String) -> Unit
) {
    val accents = LocalNoorAccents.current
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp
    ) {
        NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            header = {
                NoorLogoMark(
                    size = 40.dp,
                    modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                )
            },
            modifier = Modifier
                .statusBarsPadding()
                .testTag("navigation_rail")
        ) {
            Spacer(modifier = Modifier.weight(0.2f))
            topDestinations.forEach { destination ->
                val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true ||
                    (destination.route == NoorRoutes.LIBRARY && currentDestination?.route in setOf(
                        NoorRoutes.QARI_LIBRARY,
                        NoorRoutes.SURAH_LIBRARY,
                        NoorRoutes.PLAYLISTS
                    ))
                NavigationRailItem(
                    selected = selected,
                    onClick = { onNavigate(destination.route) },
                    icon = {
                        Icon(
                            imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                            contentDescription = destination.label
                        )
                    },
                    label = { Text(destination.label) },
                    colors = NavigationRailItemDefaults.colors(
                        selectedIconColor = accents.gold,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    modifier = Modifier.testTag("rail_${destination.route}")
                )
            }
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}
