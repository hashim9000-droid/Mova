package com.example.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.firebase.attemptAutoGoogleSignIn
import com.example.data.mock.MockCatalog
import com.example.data.model.MainTab
import com.example.data.model.MovaScreen
import com.example.i18n.LocalMovaStrings
import com.example.ui.components.DownloadProgressDialog
import com.example.ui.components.MovaLogo
import com.example.ui.components.MovaPillChip
import com.example.ui.player.VideoPlayerOverlay
import com.example.ui.screens.ActorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DetailsScreen
import com.example.ui.screens.DownloadsScreen
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HelpCenterScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InterestsScreen
import com.example.ui.screens.MyListScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.PremiumFlowScreen
import com.example.ui.screens.PrivacyPolicyScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SeeAllScreen
import com.example.ui.screens.SettingsToggleScreen
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaObsidian
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaTheme
import com.example.ui.theme.MovaWhite

@Composable
fun MovaApp(vm: MovaViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        attemptAutoGoogleSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { vm.startRemoteConfigSync() },
            onUnauthenticated = {},
            scope = scope
        )
    }

    MovaTheme(language = state.activeLanguage) {
        val s = LocalMovaStrings.current
        val navItems = listOf(
            Triple(MainTab.HOME, s.navHome, Icons.Rounded.Home to Icons.Outlined.Home),
            Triple(MainTab.EXPLORE, s.navExplore, Icons.Rounded.Explore to Icons.Outlined.Explore),
            Triple(MainTab.MY_LIST, s.navMyList, Icons.Rounded.Bookmark to Icons.Outlined.BookmarkBorder),
            Triple(MainTab.DOWNLOADS, s.navDownloads, Icons.Rounded.Download to Icons.Outlined.Download),
            Triple(MainTab.PROFILE, s.navProfile, Icons.Rounded.Person to Icons.Outlined.Person)
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MovaObsidian)
        ) {
            val isWide = maxWidth >= 600.dp
            val showChrome = state.currentScreen is MovaScreen.MainTabs

            Scaffold(
                containerColor = MovaObsidian,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showChrome && !isWide) {
                        NavigationBar(
                            containerColor = MovaObsidian.copy(alpha = 0.96f),
                            tonalElevation = 0.dp,
                            modifier = Modifier.border(0.5.dp, MovaBorder)
                        ) {
                            navItems.forEach { (tab, label, icons) ->
                                val selected = state.activeTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MovaCrimson,
                                        selectedTextColor = MovaCrimson,
                                        unselectedIconColor = MovaGreyText,
                                        unselectedTextColor = MovaGreyText,
                                        indicatorColor = MovaCrimsonSoft
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showChrome && isWide) {
                        NavigationRail(
                            containerColor = MovaSurface,
                            header = {
                                Box(modifier = Modifier.padding(vertical = 16.dp)) {
                                    MovaLogo(iconSize = 28.dp, showWordmark = false)
                                }
                            }
                        ) {
                            navItems.forEach { (tab, label, icons) ->
                                val selected = state.activeTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { vm.selectTab(tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) icons.first else icons.second,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = MovaCrimson,
                                        selectedTextColor = MovaCrimson,
                                        unselectedIconColor = MovaGreyText,
                                        unselectedTextColor = MovaGreyText,
                                        indicatorColor = MovaCrimsonSoft
                                    )
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        AnimatedContent(
                            targetState = state.currentScreen,
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "screen_nav"
                        ) { screen ->
                            when (screen) {
                                MovaScreen.MainTabs -> {
                                    when (state.activeTab) {
                                        MainTab.HOME -> HomeScreen(
                                            feed = state.homeFeed,
                                            isLoading = state.isHomeLoading,
                                            isLiveTmdb = state.isLiveTmdb,
                                            isPremium = state.profile.isPremium,
                                            admobConfig = state.admobConfig,
                                            activeLanguage = state.activeLanguage,
                                            myListKeys = state.myList.map { it.key }.toSet(),
                                            unreadNotifications = state.unreadNotificationCount,
                                            onHeroPlay = { vm.openPlayer(it) },
                                            onToggleMyList = { vm.toggleMyList(it) },
                                            onMediaClick = { vm.navigateTo(MovaScreen.Details(it)) },
                                            onSeeAll = { title, items -> vm.navigateTo(MovaScreen.SeeAll(title, items)) },
                                            onSearchClick = { vm.selectTab(MainTab.EXPLORE) },
                                            onNotificationsClick = { vm.navigateTo(MovaScreen.Notifications) },
                                            onToggleLanguage = {
                                                val next = if (state.activeLanguage.code == "ar") "en" else "ar"
                                                vm.setLanguageMode(next)
                                            }
                                        )

                                        MainTab.EXPLORE -> ExploreScreen(
                                            query = state.searchQuery,
                                            filterState = state.filterState,
                                            results = state.exploreResults,
                                            isLoading = state.isExploreLoading,
                                            activeLanguage = state.activeLanguage,
                                            onQueryChange = vm::updateSearchQuery,
                                            onFilterChange = vm::updateFilters,
                                            onResetFilters = vm::resetFilters,
                                            onMediaClick = { vm.navigateTo(MovaScreen.Details(it)) }
                                        )

                                        MainTab.MY_LIST -> MyListScreen(
                                            items = state.myList,
                                            onMediaClick = { vm.navigateTo(MovaScreen.Details(it)) },
                                            onRemoveClick = vm::toggleMyList,
                                            onExploreClick = { vm.selectTab(MainTab.EXPLORE) }
                                        )

                                        MainTab.DOWNLOADS -> DownloadsScreen(
                                            downloads = state.downloads,
                                            onPlay = { vm.openPlayer(it.media) },
                                            onDelete = vm::deleteDownload,
                                            onExploreClick = { vm.selectTab(MainTab.EXPLORE) }
                                        )

                                        MainTab.PROFILE -> ProfileScreen(
                                            profile = state.profile,
                                            languageMode = state.languageMode,
                                            activeLanguage = state.activeLanguage,
                                            onNavigate = vm::navigateTo,
                                            onSetLanguageMode = vm::setLanguageMode
                                        )
                                    }
                                }

                                is MovaScreen.Details -> {
                                    val details = state.activeDetails?.takeIf { it.item.key == screen.media.key }
                                        ?: MockCatalog.buildDetails(screen.media, state.activeLanguage)
                                    DetailsScreen(
                                        details = details,
                                        isLoading = state.isDetailsLoading,
                                        isSaved = state.myList.any { it.key == screen.media.key },
                                        isDownloaded = state.downloads.any { it.media.key == screen.media.key },
                                        selectedSeason = state.selectedSeason,
                                        isSeasonLoading = state.isSeasonLoading,
                                        userRating = state.customRatings[screen.media.key] ?: 0,
                                        extraComments = state.customComments[screen.media.key].orEmpty(),
                                        likedCommentIds = state.likedCommentIds,
                                        onBack = { vm.navigateBack() },
                                        onToggleMyList = vm::toggleMyList,
                                        onPlay = { media, trailer, episode -> vm.openPlayer(media, trailer, episode) },
                                        onDownload = vm::startDownload,
                                        onSelectSeason = vm::selectSeason,
                                        onSubmitRating = vm::submitRating,
                                        onAddComment = vm::addComment,
                                        onToggleLikeComment = vm::toggleLikeComment,
                                        onCastClick = { vm.navigateTo(MovaScreen.Actor(it)) },
                                        onMediaClick = { vm.navigateTo(MovaScreen.Details(it)) },
                                        onShowMessage = vm::showToast
                                    )
                                }

                                is MovaScreen.Actor -> {
                                    val person = state.activePerson?.takeIf { it.id == screen.cast.id }
                                        ?: MockCatalog.personDetails(screen.cast, state.activeLanguage)
                                    ActorScreen(
                                        person = person,
                                        isLoading = state.isPersonLoading,
                                        onBack = { vm.navigateBack() },
                                        onMediaClick = { vm.navigateTo(MovaScreen.Details(it)) }
                                    )
                                }

                                is MovaScreen.SeeAll -> SeeAllScreen(
                                    title = screen.title,
                                    items = screen.items,
                                    onBack = { vm.navigateBack() },
                                    onMediaClick = { vm.navigateTo(MovaScreen.Details(it)) }
                                )

                                MovaScreen.Notifications -> NotificationsScreen(
                                    notifications = state.notifications,
                                    onBack = { vm.navigateBack() },
                                    onMarkAllRead = vm::markAllNotificationsRead,
                                    onNotificationClick = { notif ->
                                        val match = MockCatalog.allItems(state.activeLanguage)
                                            .firstOrNull { it.id == notif.mediaId }
                                            ?: state.homeFeed?.top10?.firstOrNull()
                                        if (match != null) vm.navigateTo(MovaScreen.Details(match))
                                    }
                                )

                                MovaScreen.Auth -> AuthScreen(
                                    profile = state.profile,
                                    onSignedIn = { updated ->
                                        vm.saveProfile(updated)
                                        vm.startRemoteConfigSync()
                                    },
                                    onBack = { vm.navigateBack() }
                                )

                                MovaScreen.Premium -> PremiumFlowScreen(
                                    onBack = { vm.navigateBack() },
                                    onSubscribed = vm::activatePremium
                                )

                                MovaScreen.Interests -> InterestsScreen(
                                    selected = state.interests,
                                    onSave = vm::saveInterests,
                                    onBack = { vm.navigateBack() }
                                )

                                MovaScreen.EditProfile -> EditProfileScreen(
                                    profile = state.profile,
                                    onSave = vm::saveProfile,
                                    onBack = { vm.navigateBack() }
                                )

                                MovaScreen.NotificationSettings -> SettingsToggleScreen(
                                    title = s.notificationSettings,
                                    items = listOf(
                                        Triple(s.newReleasesAlerts, state.settings.notifyNewReleases) {
                                            vm.saveSettings(state.settings.copy(notifyNewReleases = it))
                                        },
                                        Triple(s.generalNotifications, state.settings.notifyGeneral) {
                                            vm.saveSettings(state.settings.copy(notifyGeneral = it))
                                        },
                                        Triple(s.appUpdates, state.settings.notifyUpdates) {
                                            vm.saveSettings(state.settings.copy(notifyUpdates = it))
                                        },
                                        Triple(s.subscriptionAlerts, state.settings.notifySubscriptions) {
                                            vm.saveSettings(state.settings.copy(notifySubscriptions = it))
                                        }
                                    ),
                                    onBack = { vm.navigateBack() }
                                )

                                MovaScreen.DownloadSettings -> SettingsToggleScreen(
                                    title = s.downloadSettings,
                                    items = listOf(
                                        Triple(s.wifiOnly, state.settings.wifiOnly) {
                                            vm.saveSettings(state.settings.copy(wifiOnly = it))
                                        }
                                    ),
                                    onBack = { vm.navigateBack() },
                                    footer = {
                                        Text(
                                            text = s.videoQuality,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MovaWhite,
                                            modifier = Modifier.padding(top = 8.dp)
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            listOf("720p", "1080p", "4K HDR").forEach { q ->
                                                MovaPillChip(
                                                    label = q,
                                                    selected = state.settings.downloadQuality == q,
                                                    onClick = { vm.saveSettings(state.settings.copy(downloadQuality = q)) }
                                                )
                                            }
                                        }
                                    }
                                )

                                MovaScreen.SecuritySettings -> SettingsToggleScreen(
                                    title = s.security,
                                    items = listOf(
                                        Triple(s.rememberPin, state.settings.pinLockEnabled) {
                                            vm.saveSettings(state.settings.copy(pinLockEnabled = it))
                                        },
                                        Triple(s.biometricLock, state.settings.biometricEnabled) {
                                            vm.saveSettings(state.settings.copy(biometricEnabled = it))
                                        }
                                    ),
                                    onBack = { vm.navigateBack() }
                                )

                                MovaScreen.HelpCenter -> HelpCenterScreen(
                                    activeLanguage = state.activeLanguage,
                                    onBack = { vm.navigateBack() }
                                )

                                MovaScreen.PrivacyPolicy -> PrivacyPolicyScreen(
                                    liveDoc = state.privacyDoc,
                                    onBack = { vm.navigateBack() }
                                )
                            }
                        }

                        // Toast Feedback Banner
                        androidx.compose.animation.AnimatedVisibility(
                            visible = state.toastMessage != null,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(bottom = 20.dp, start = 24.dp, end = 24.dp)
                        ) {
                            state.toastMessage?.let { msg ->
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xEE1F222A))
                                        .border(1.dp, MovaCrimson, CircleShape)
                                        .padding(horizontal = 20.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MovaWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Full-Screen Video Player Overlay
            state.playerRequest?.let { req ->
                VideoPlayerOverlay(
                    request = req,
                    onClose = vm::closePlayer,
                    onSelectEpisode = vm::selectPlayerEpisode
                )
            }

            // Animated Download Progress Modal
            state.downloadProgress?.let { prog ->
                DownloadProgressDialog(
                    progress = prog,
                    onHide = vm::hideDownloadModal
                )
            }
        }
    }
}
