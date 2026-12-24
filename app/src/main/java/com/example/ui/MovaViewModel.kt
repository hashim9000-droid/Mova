package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AdmobRemoteConfig
import com.example.data.firebase.LegalDocRecord
import com.example.data.firebase.MovaRemoteConfigRepository
import com.example.data.local.MovaPreferences
import com.example.data.mock.MockCatalog
import com.example.data.model.AppSettings
import com.example.data.model.CastMember
import com.example.data.model.DownloadItem
import com.example.data.model.DownloadProgress
import com.example.data.model.Episode
import com.example.data.model.FilterState
import com.example.data.model.MainTab
import com.example.data.model.MediaDetails
import com.example.data.model.MediaItem
import com.example.data.model.MovaScreen
import com.example.data.model.NotificationItem
import com.example.data.model.PersonDetails
import com.example.data.model.ReviewComment
import com.example.data.model.UserProfile
import com.example.data.model.VideoTrailer
import com.example.data.repository.HomeFeed
import com.example.data.repository.MovaRepository
import com.example.i18n.AppLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class PlayerRequest(
    val media: MediaItem,
    val title: String,
    val youtubeKey: String? = null,
    val episodes: List<Episode> = emptyList(),
    val activeEpisodeNumber: Int? = null
)

data class MovaUiState(
    val languageMode: String = "auto",
    val activeLanguage: AppLanguage = AppLanguage.detectDeviceLanguage(),
    val tmdbApiKey: String = "",
    val admobConfig: AdmobRemoteConfig = AdmobRemoteConfig(),
    val privacyDoc: LegalDocRecord? = null,
    val isLiveTmdb: Boolean = false,
    val activeTab: MainTab = MainTab.HOME,
    val backStack: List<MovaScreen> = listOf(MovaScreen.MainTabs),
    // Home
    val isHomeLoading: Boolean = true,
    val homeFeed: HomeFeed? = null,
    val notifications: List<NotificationItem> = emptyList(),
    // Explore
    val searchQuery: String = "",
    val filterState: FilterState = FilterState(),
    val isExploreLoading: Boolean = false,
    val exploreResults: List<MediaItem> = emptyList(),
    // Details & Actor
    val isDetailsLoading: Boolean = false,
    val activeDetails: MediaDetails? = null,
    val selectedSeason: Int = 1,
    val isSeasonLoading: Boolean = false,
    val isPersonLoading: Boolean = false,
    val activePerson: PersonDetails? = null,
    // Persistence
    val myList: List<MediaItem> = emptyList(),
    val downloads: List<DownloadItem> = emptyList(),
    val interests: Set<String> = setOf("Action", "Sci-Fi", "Thriller"),
    val customRatings: Map<String, Int> = emptyMap(),
    val customComments: Map<String, List<ReviewComment>> = emptyMap(),
    val likedCommentIds: Set<String> = emptySet(),
    val profile: UserProfile = UserProfile(),
    val settings: AppSettings = AppSettings(),
    // Overlays & modals
    val playerRequest: PlayerRequest? = null,
    val downloadProgress: DownloadProgress? = null,
    val toastMessage: String? = null
) {
    val currentScreen: MovaScreen get() = backStack.lastOrNull() ?: MovaScreen.MainTabs
    val unreadNotificationCount: Int get() = notifications.count { it.isUnread }
}

class MovaViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = MovaPreferences(application)
    private val repository = MovaRepository()
    private val remoteConfigRepo = MovaRemoteConfigRepository(application)

    private val _uiState = MutableStateFlow(MovaUiState())
    val uiState: StateFlow<MovaUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var downloadJob: Job? = null
    private var toastJob: Job? = null
    private var remoteSyncJob: Job? = null
    private var initialized = false

    init {
        viewModelScope.launch {
            prefs.snapshotFlow.collect { snap ->
                val resolvedLang = if (snap.languageMode == "auto") {
                    AppLanguage.detectDeviceLanguage()
                } else {
                    AppLanguage.fromCode(snap.languageMode) ?: AppLanguage.detectDeviceLanguage()
                }
                val langChanged = !initialized ||
                    resolvedLang != _uiState.value.activeLanguage

                _uiState.update {
                    it.copy(
                        languageMode = snap.languageMode,
                        activeLanguage = resolvedLang,
                        myList = snap.myList,
                        downloads = snap.downloads,
                        interests = snap.interests,
                        customRatings = snap.customRatings,
                        customComments = snap.customComments,
                        likedCommentIds = snap.likedCommentIds,
                        profile = snap.profile,
                        settings = snap.settings,
                        notifications = if (it.notifications.isEmpty() || langChanged) {
                            MockCatalog.notifications(resolvedLang)
                        } else it.notifications
                    )
                }

                if (langChanged) {
                    initialized = true
                    loadHomeFeed()
                    runExploreQuery(immediate = true)
                }
            }
        }
        startRemoteConfigSync()
    }

    fun startRemoteConfigSync() {
        remoteSyncJob?.cancel()
        remoteSyncJob = viewModelScope.launch {
            launch {
                remoteConfigRepo.observeAdmobConfig()
                    .catch { if (it is CancellationException) throw it }
                    .collect { cfg ->
                        if (cfg != null) _uiState.update { it.copy(admobConfig = cfg) }
                    }
            }
            launch {
                remoteConfigRepo.observeTmdbConfig()
                    .catch { if (it is CancellationException) throw it }
                    .collect { cfg ->
                        val remoteKey = cfg?.apiKey?.trim().orEmpty()
                        if (remoteKey != _uiState.value.tmdbApiKey) {
                            _uiState.update { it.copy(tmdbApiKey = remoteKey) }
                            loadHomeFeed()
                            runExploreQuery(immediate = true)
                        }
                    }
            }
            launch {
                remoteConfigRepo.observePrivacyPolicy()
                    .catch { if (it is CancellationException) throw it }
                    .collect { doc ->
                        if (doc != null) _uiState.update { it.copy(privacyDoc = doc) }
                    }
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update {
            it.copy(
                activeTab = tab,
                backStack = listOf(MovaScreen.MainTabs)
            )
        }
    }

    fun navigateTo(screen: MovaScreen) {
        _uiState.update { it.copy(backStack = it.backStack + screen) }
        when (screen) {
            is MovaScreen.Details -> loadDetails(screen.media)
            is MovaScreen.Actor -> loadPerson(screen.cast)
            else -> Unit
        }
    }

    fun navigateBack(): Boolean {
        val current = _uiState.value
        if (current.playerRequest != null) {
            closePlayer()
            return true
        }
        if (current.backStack.size > 1) {
            _uiState.update { it.copy(backStack = it.backStack.dropLast(1)) }
            return true
        }
        if (current.activeTab != MainTab.HOME) {
            _uiState.update { it.copy(activeTab = MainTab.HOME) }
            return true
        }
        return false
    }

    fun loadHomeFeed() {
        val lang = _uiState.value.activeLanguage
        val key = _uiState.value.tmdbApiKey
        viewModelScope.launch {
            _uiState.update { it.copy(isHomeLoading = true) }
            val feed = repository.loadHomeFeed(lang, key)
            _uiState.update {
                it.copy(
                    isHomeLoading = false,
                    homeFeed = feed,
                    isLiveTmdb = feed.isLiveTmdb
                )
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        runExploreQuery(immediate = false)
    }

    fun updateFilters(filterState: FilterState) {
        _uiState.update { it.copy(filterState = filterState) }
        runExploreQuery(immediate = true)
    }

    fun resetFilters() {
        _uiState.update { it.copy(filterState = FilterState(), searchQuery = "") }
        runExploreQuery(immediate = true)
    }

    private fun runExploreQuery(immediate: Boolean) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (!immediate) delay(350)
            val s = _uiState.value
            _uiState.update { it.copy(isExploreLoading = true) }
            val (results, isLive) = repository.searchOrDiscover(
                query = s.searchQuery,
                filter = s.filterState,
                language = s.activeLanguage,
                userApiKey = s.tmdbApiKey
            )
            _uiState.update {
                it.copy(
                    isExploreLoading = false,
                    exploreResults = results,
                    isLiveTmdb = it.isLiveTmdb || isLive
                )
            }
        }
    }

    fun loadDetails(item: MediaItem) {
        val lang = _uiState.value.activeLanguage
        val key = _uiState.value.tmdbApiKey
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isDetailsLoading = true,
                    activeDetails = MockCatalog.buildDetails(item, lang),
                    selectedSeason = 1
                )
            }
            val details = repository.loadDetails(item, lang, key)
            val firstSeason = details.seasons.firstOrNull()?.seasonNumber ?: 1
            _uiState.update {
                it.copy(
                    isDetailsLoading = false,
                    activeDetails = details,
                    selectedSeason = firstSeason
                )
            }
        }
    }

    fun selectSeason(seasonNumber: Int) {
        val details = _uiState.value.activeDetails ?: return
        _uiState.update { it.copy(selectedSeason = seasonNumber) }
        if (details.episodesBySeason.containsKey(seasonNumber)) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSeasonLoading = true) }
            val eps = repository.loadSeasonEpisodes(
                tvId = details.item.id,
                seasonNumber = seasonNumber,
                language = _uiState.value.activeLanguage,
                userApiKey = _uiState.value.tmdbApiKey
            )
            _uiState.update { st ->
                val current = st.activeDetails ?: return@update st
                st.copy(
                    isSeasonLoading = false,
                    activeDetails = current.copy(
                        episodesBySeason = current.episodesBySeason + (seasonNumber to eps)
                    )
                )
            }
        }
    }

    private fun loadPerson(cast: CastMember) {
        val lang = _uiState.value.activeLanguage
        val key = _uiState.value.tmdbApiKey
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isPersonLoading = true,
                    activePerson = MockCatalog.personDetails(cast, lang)
                )
            }
            val person = repository.loadPersonDetails(cast, lang, key)
            _uiState.update {
                it.copy(isPersonLoading = false, activePerson = person)
            }
        }
    }

    fun toggleMyList(item: MediaItem) {
        viewModelScope.launch {
            val current = _uiState.value.myList
            val exists = current.any { it.key == item.key }
            val updated = if (exists) current.filterNot { it.key == item.key } else listOf(item) + current
            prefs.saveMyList(updated)
            val msg = if (_uiState.value.activeLanguage == AppLanguage.AR) {
                if (exists) "تمت الإزالة من قائمتي" else "تمت الإضافة إلى قائمتي"
            } else {
                if (exists) "Removed from My List" else "Added to My List"
            }
            showToast(msg)
        }
    }

    fun isInMyList(item: MediaItem): Boolean = _uiState.value.myList.any { it.key == item.key }

    fun startDownload(item: MediaItem, episodeTitle: String? = null) {
        val totalMb = (item.runtimeMinutes * 8).coerceIn(320, 2400)
        downloadJob?.cancel()
        downloadJob = viewModelScope.launch {
            var currentMb = 0
            val steps = 20
            for (i in 1..steps) {
                currentMb = (totalMb * i) / steps
                _uiState.update {
                    it.copy(
                        downloadProgress = DownloadProgress(
                            media = item,
                            progress = i.toFloat() / steps,
                            downloadedMb = currentMb,
                            totalMb = totalMb
                        )
                    )
                }
                delay(140)
            }
            val dl = DownloadItem(
                media = item,
                episodeTitle = episodeTitle,
                sizeMb = totalMb,
                quality = _uiState.value.settings.downloadQuality
            )
            val updated = listOf(dl) + _uiState.value.downloads.filterNot {
                it.media.key == item.key && it.episodeTitle == episodeTitle
            }
            prefs.saveDownloads(updated)
            _uiState.update { it.copy(downloadProgress = null) }
            showToast(
                if (_uiState.value.activeLanguage == AppLanguage.AR) "اكتمل التنزيل" else "Download complete"
            )
        }
    }

    fun hideDownloadModal() {
        _uiState.update { it.copy(downloadProgress = null) }
    }

    fun deleteDownload(download: DownloadItem) {
        viewModelScope.launch {
            val updated = _uiState.value.downloads.filterNot {
                it.media.key == download.media.key && it.episodeTitle == download.episodeTitle
            }
            prefs.saveDownloads(updated)
        }
    }

    fun submitRating(mediaKey: String, stars: Int) {
        viewModelScope.launch {
            val updated = _uiState.value.customRatings + (mediaKey to stars)
            prefs.saveRatings(updated)
            showToast(
                if (_uiState.value.activeLanguage == AppLanguage.AR) "تم حفظ تقييمك" else "Your rating has been saved"
            )
        }
    }

    fun addComment(mediaKey: String, content: String) {
        val text = content.trim()
        if (text.isEmpty()) return
        viewModelScope.launch {
            val ar = _uiState.value.activeLanguage == AppLanguage.AR
            val author = _uiState.value.profile.name.ifBlank { if (ar) "مستخدم موفا" else "Mova Viewer" }
            val comment = ReviewComment(
                id = "user_${UUID.randomUUID()}",
                author = author,
                content = text,
                timestampLabel = if (ar) "الآن" else "Just now",
                likes = 0,
                isLiked = false,
                rating = _uiState.value.customRatings[mediaKey] ?: 5
            )
            val existing = _uiState.value.customComments[mediaKey].orEmpty()
            val updated = _uiState.value.customComments + (mediaKey to (listOf(comment) + existing))
            prefs.saveComments(updated)
        }
    }

    fun toggleLikeComment(commentId: String) {
        viewModelScope.launch {
            val current = _uiState.value.likedCommentIds
            val updated = if (commentId in current) current - commentId else current + commentId
            prefs.saveLikedCommentIds(updated)
        }
    }

    fun markAllNotificationsRead() {
        _uiState.update { st ->
            st.copy(notifications = st.notifications.map { it.copy(isUnread = false) })
        }
    }

    fun openPlayer(
        media: MediaItem,
        trailer: VideoTrailer? = null,
        episode: Episode? = null
    ) {
        val details = _uiState.value.activeDetails?.takeIf { it.item.key == media.key }
        val activeEpisodes = details?.episodesBySeason?.get(_uiState.value.selectedSeason).orEmpty()
        val ytKey = trailer?.youtubeKey
            ?: details?.videos?.firstOrNull()?.youtubeKey
        val title = when {
            episode != null -> "${media.title} • ${episode.title}"
            trailer != null -> "${media.title} • ${trailer.name}"
            else -> media.title
        }
        _uiState.update {
            it.copy(
                playerRequest = PlayerRequest(
                    media = media,
                    title = title,
                    youtubeKey = ytKey,
                    episodes = activeEpisodes,
                    activeEpisodeNumber = episode?.episodeNumber
                )
            )
        }
    }

    fun selectPlayerEpisode(episode: Episode) {
        val req = _uiState.value.playerRequest ?: return
        _uiState.update {
            it.copy(
                playerRequest = req.copy(
                    title = "${req.media.title} • ${episode.title}",
                    youtubeKey = null,
                    activeEpisodeNumber = episode.episodeNumber
                )
            )
        }
    }

    fun closePlayer() {
        _uiState.update { it.copy(playerRequest = null) }
    }

    fun setLanguageMode(mode: String) {
        viewModelScope.launch { prefs.saveLanguageMode(mode) }
    }

    fun saveTmdbApiKey(key: String) {
        viewModelScope.launch {
            prefs.saveTmdbApiKey(key)
            val ar = _uiState.value.activeLanguage == AppLanguage.AR
            showToast(
                if (key.isBlank()) {
                    if (ar) "تم التحويل للكتالوج التجريبي" else "Switched to demo catalog"
                } else {
                    if (ar) "تم حفظ مفتاح TMDB" else "TMDB API key saved"
                }
            )
        }
    }

    fun saveInterests(interests: Set<String>) {
        viewModelScope.launch {
            prefs.saveInterests(interests)
            showToast(if (_uiState.value.activeLanguage == AppLanguage.AR) "تم حفظ الاهتمامات" else "Interests saved")
        }
    }

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            prefs.saveProfile(profile)
        }
    }

    fun activatePremium(planName: String, cardLast4: String) {
        viewModelScope.launch {
            val updated = _uiState.value.profile.copy(
                isPremium = true,
                premiumPlan = planName,
                cardLast4 = cardLast4
            )
            prefs.saveProfile(updated)
        }
    }

    fun saveSettings(settings: AppSettings) {
        viewModelScope.launch { prefs.saveSettings(settings) }
    }

    fun showToast(message: String) {
        toastJob?.cancel()
        toastJob = viewModelScope.launch {
            _uiState.update { it.copy(toastMessage = message) }
            delay(2400)
            _uiState.update { it.copy(toastMessage = null) }
        }
    }
}
