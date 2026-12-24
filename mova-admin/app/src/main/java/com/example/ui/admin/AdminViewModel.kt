package com.example.ui.admin

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AdminContentRecord
import com.example.data.firebase.AdminDemoData
import com.example.data.firebase.AdminRepository
import com.example.data.firebase.AdminUserRecord
import com.example.data.firebase.ActivityLogRecord
import com.example.data.firebase.AdmobRemoteConfig
import com.example.data.firebase.CountryStat
import com.example.data.firebase.LegalDocRecord
import com.example.data.firebase.PRIMARY_ADMIN_EMAIL
import com.example.data.firebase.TmdbRemoteConfig
import com.example.data.mock.MockCatalog
import com.example.data.remote.TMDB_IMAGE_ORIGINAL
import com.example.data.remote.TMDB_IMAGE_W500
import com.example.data.remote.TmdbClient
import com.example.data.remote.TmdbMediaDto
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AdminTab(val labelEn: String, val labelAr: String) {
    DASHBOARD("Dashboard", "لوحة التحكم"),
    CONTENT("Content", "المحتوى"),
    ADMOB("AdMob", "إعلانات AdMob"),
    TMDB("TMDB", "إعدادات TMDB"),
    LEGAL("Legal", "السياسات"),
    USERS("Users", "المستخدمون"),
    SECURITY("Security", "الأمان")
}

data class TmdbConnectionResult(
    val success: Boolean,
    val message: String,
    val latencyMs: Long
)

data class AdminUiState(
    val isAuthenticated: Boolean = false,
    val isVerifiedAdmin: Boolean = false,
    val isDemoMode: Boolean = false,
    val isCheckingAuth: Boolean = false,
    val currentUserEmail: String = "",
    val authError: String? = null,
    val selectedTab: AdminTab = AdminTab.DASHBOARD,
    val isFirebaseConnected: Boolean = false,
    val contents: List<AdminContentRecord> = AdminDemoData.demoContents,
    val admobConfig: AdmobRemoteConfig = AdmobRemoteConfig(),
    val tmdbConfig: TmdbRemoteConfig = TmdbRemoteConfig(),
    val legalDocs: Map<String, LegalDocRecord> = mapOf(
        "privacy_policy" to AdminDemoData.defaultPrivacyPolicy,
        "terms_of_service" to AdminDemoData.defaultTerms
    ),
    val users: List<AdminUserRecord> = AdminDemoData.demoUsers,
    val countryStats: List<CountryStat> = AdminDemoData.demoCountryStats,
    val activityLogs: List<ActivityLogRecord> = AdminDemoData.demoLogs,
    val liveOnlineCount: Int = 1482,
    val watchingNowCount: Int = 964,
    val totalUsersCount: Int = 16770,
    val mauCount: Int = 12840,
    val userGrowthPercent: Double = 18.4,
    val engagementPercent: Double = 76.5,
    val userGrowthSparkline: List<Float> = listOf(12f, 15f, 14f, 19f, 22f, 21f, 28f, 34f, 32f, 41f, 46f, 52f),
    val isSaving: Boolean = false,
    val isSyncingTmdb: Boolean = false,
    val tmdbSyncProgress: Float = 0f,
    val tmdbTestResult: TmdbConnectionResult? = null,
    val tmdbImportResults: List<TmdbMediaDto> = emptyList(),
    val isSearchingTmdb: Boolean = false,
    val isBatchImporting: Boolean = false,
    val batchImportProgress: Float = 0f,
    val batchImportSummary: String? = null,
    val batchImportSuccess: Boolean? = null,
    val statusBanner: String? = null
)

class AdminViewModel(
    private val repository: AdminRepository,
    private val initialTmdbApiKey: String = "",
    private val onLiveAdmobChanged: (AdmobRemoteConfig) -> Unit = {},
    private val onLiveLegalChanged: (String, LegalDocRecord) -> Unit = { _, _ -> }
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AdminUiState(
            tmdbConfig = TmdbRemoteConfig(apiKey = initialTmdbApiKey)
        )
    )
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    private var listenersJob: Job? = null

    init {
        refreshAuthState()
    }

    fun selectTab(tab: AdminTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun clearStatusBanner() {
        _uiState.update { it.copy(statusBanner = null) }
    }

    fun enterDemoMode() {
        _uiState.update {
            it.copy(
                isDemoMode = true,
                authError = null,
                isFirebaseConnected = false
            )
        }
    }

    fun exitDemoMode() {
        _uiState.update { it.copy(isDemoMode = false) }
    }

    fun onAuthError(message: String) {
        _uiState.update { it.copy(authError = message, isCheckingAuth = false) }
    }

    fun refreshAuthState() {
        val user = Firebase.auth.currentUser
        if (user == null) {
            listenersJob?.cancel()
            listenersJob = null
            _uiState.update {
                it.copy(
                    isAuthenticated = false,
                    isVerifiedAdmin = false,
                    isCheckingAuth = false,
                    isFirebaseConnected = false,
                    currentUserEmail = ""
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isAuthenticated = true,
                isCheckingAuth = true,
                currentUserEmail = user.email.orEmpty(),
                authError = null
            )
        }

        viewModelScope.launch {
            val isAdmin = repository.verifyAdminAccess()
            if (isAdmin) {
                _uiState.update {
                    it.copy(
                        isVerifiedAdmin = true,
                        isCheckingAuth = false,
                        isDemoMode = false,
                        isFirebaseConnected = true,
                        authError = null
                    )
                }
                startRealtimeListeners()
            } else {
                listenersJob?.cancel()
                listenersJob = null
                _uiState.update {
                    it.copy(
                        isVerifiedAdmin = false,
                        isCheckingAuth = false,
                        isFirebaseConnected = false,
                        authError = "Unauthorized account (${user.email}). Admin access requires role 'admin' or $PRIMARY_ADMIN_EMAIL."
                    )
                }
            }
        }
    }

    fun onSignedOut() {
        listenersJob?.cancel()
        listenersJob = null
        _uiState.update {
            it.copy(
                isAuthenticated = false,
                isVerifiedAdmin = false,
                isDemoMode = false,
                isFirebaseConnected = false,
                currentUserEmail = "",
                authError = null
            )
        }
    }

    private fun startRealtimeListeners() {
        listenersJob?.cancel()
        listenersJob = viewModelScope.launch {
            launch {
                repository.observeContents()
                    .catch { e ->
                        if (e is CancellationException) throw e
                    }
                    .collect { items ->
                        if (items.isNotEmpty()) {
                            _uiState.update { it.copy(contents = items, isFirebaseConnected = true) }
                        }
                    }
            }
            launch {
                repository.observeAdmobConfig()
                    .catch { e ->
                        if (e is CancellationException) throw e
                    }
                    .collect { cfg ->
                        if (cfg != null) {
                            _uiState.update { it.copy(admobConfig = cfg, isFirebaseConnected = true) }
                            onLiveAdmobChanged(cfg)
                        }
                    }
            }
            launch {
                repository.observeTmdbConfig()
                    .catch { e ->
                        if (e is CancellationException) throw e
                    }
                    .collect { cfg ->
                        if (cfg != null) {
                            _uiState.update { it.copy(tmdbConfig = cfg, isFirebaseConnected = true) }
                        }
                    }
            }
            launch {
                repository.observeLegalDocs()
                    .catch { e ->
                        if (e is CancellationException) throw e
                    }
                    .collect { docs ->
                        if (docs.isNotEmpty()) {
                            val map = _uiState.value.legalDocs.toMutableMap()
                            docs.forEach { d ->
                                if (d.id.isNotBlank()) {
                                    map[d.id] = d
                                    onLiveLegalChanged(d.id, d)
                                }
                            }
                            _uiState.update { it.copy(legalDocs = map, isFirebaseConnected = true) }
                        }
                    }
            }
            launch {
                repository.observeUsers()
                    .catch { e ->
                        if (e is CancellationException) throw e
                    }
                    .collect { list ->
                        if (list.isNotEmpty()) {
                            _uiState.update {
                                it.copy(
                                    users = list,
                                    totalUsersCount = maxOf(it.totalUsersCount, list.size),
                                    isFirebaseConnected = true
                                )
                            }
                        }
                    }
            }
            launch {
                repository.observeActivityLogs()
                    .catch { e ->
                        if (e is CancellationException) throw e
                    }
                    .collect { logs ->
                        if (logs.isNotEmpty()) {
                            _uiState.update {
                                it.copy(
                                    activityLogs = logs.sortedByDescending { l -> l.createdAt?.seconds ?: 0L },
                                    isFirebaseConnected = true
                                )
                            }
                        }
                    }
            }
        }
    }

    private fun pushLocalLog(action: String, category: String, detail: String) {
        val actor = _uiState.value.currentUserEmail.ifBlank { "demo-admin@mova.stream" }
        val log = ActivityLogRecord(
            id = "log_${System.currentTimeMillis()}",
            action = action,
            category = category,
            actor = actor,
            detail = detail
        )
        _uiState.update { it.copy(activityLogs = listOf(log) + it.activityLogs.take(24)) }
    }

    fun showBanner(message: String) {
        _uiState.update { it.copy(statusBanner = message) }
        viewModelScope.launch {
            delay(2800)
            _uiState.update { if (it.statusBanner == message) it.copy(statusBanner = null) else it }
        }
    }

    // ---- Content Management ----
    fun saveContent(content: AdminContentRecord, isNew: Boolean) {
        val normalized = if (content.id.isBlank()) {
            content.copy(id = "${content.type}_${System.currentTimeMillis() % 100000}")
        } else content

        if (_uiState.value.isVerifiedAdmin) {
            _uiState.update { it.copy(isSaving = true) }
            viewModelScope.launch {
                val res = repository.saveContent(normalized, isNew)
                _uiState.update { state ->
                    val updated = if (isNew) listOf(normalized) + state.contents
                    else state.contents.map { if (it.id == normalized.id) normalized else it }
                    state.copy(isSaving = false, contents = if (res.isSuccess) updated else state.contents)
                }
                showBanner(if (res.isSuccess) "Saved to Firestore" else "Failed: ${res.exceptionOrNull()?.localizedMessage}")
            }
        } else {
            _uiState.update { state ->
                val updated = if (isNew) listOf(normalized) + state.contents
                else state.contents.map { if (it.id == normalized.id) normalized else it }
                state.copy(contents = updated)
            }
            pushLocalLog(if (isNew) "Added ${normalized.type}" else "Edited ${normalized.type}", "content", normalized.title)
            showBanner("Saved (Demo Mode)")
        }
    }

    fun deleteContent(ids: Set<String>) {
        if (ids.isEmpty()) return
        if (_uiState.value.isVerifiedAdmin) {
            _uiState.update { it.copy(isSaving = true) }
            viewModelScope.launch {
                ids.forEach { repository.deleteContent(it) }
                _uiState.update { state ->
                    state.copy(
                        isSaving = false,
                        contents = state.contents.filterNot { it.id in ids }
                    )
                }
                showBanner("Deleted ${ids.size} item(s)")
            }
        } else {
            _uiState.update { state ->
                state.copy(contents = state.contents.filterNot { it.id in ids })
            }
            pushLocalLog("Deleted Content", "content", "Removed ${ids.size} item(s)")
            showBanner("Deleted ${ids.size} item(s) (Demo)")
        }
    }

    fun bulkUpdateContentStatus(ids: Set<String>, status: String) {
        if (ids.isEmpty()) return
        val targets = _uiState.value.contents.filter { it.id in ids }
        _uiState.update { state ->
            state.copy(
                contents = state.contents.map { item ->
                    if (item.id in ids) item.copy(status = status) else item
                }
            )
        }
        if (_uiState.value.isVerifiedAdmin) {
            viewModelScope.launch {
                targets.forEach { item ->
                    repository.saveContent(item.copy(status = status), isNew = false)
                }
                showBanner("Updated ${targets.size} item(s) → $status")
            }
        } else {
            pushLocalLog("Bulk Status", "content", "Set ${targets.size} item(s) to $status")
            showBanner("Updated ${targets.size} item(s) (Demo)")
        }
    }

    // ---- TMDB Quick Import & Connection Test ----
    fun searchTmdbForImport(query: String) {
        val key = _uiState.value.tmdbConfig.apiKey.ifBlank { initialTmdbApiKey }.trim()
        if (query.isBlank()) {
            _uiState.update { it.copy(tmdbImportResults = emptyList()) }
            return
        }
        if (key.isBlank()) {
            showBanner("Enter a TMDB API key in TMDB Settings first")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSearchingTmdb = true) }
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    TmdbClient.api.searchMulti(key, query, "en-US", includeAdult = false).results
                        .filter { it.mediaType == "movie" || it.mediaType == "tv" }
                        .take(8)
                }
            }
            _uiState.update {
                it.copy(
                    isSearchingTmdb = false,
                    tmdbImportResults = result.getOrDefault(emptyList())
                )
            }
            result.onFailure { err ->
                showBanner("TMDB search error: ${err.localizedMessage}")
            }
        }
    }

    fun clearTmdbImportResults() {
        _uiState.update { it.copy(tmdbImportResults = emptyList()) }
    }

    fun dtoToPosterUrl(path: String?): String = if (path.isNullOrBlank()) "" else "$TMDB_IMAGE_W500$path"
    fun dtoToBackdropUrl(path: String?): String = if (path.isNullOrBlank()) "" else "$TMDB_IMAGE_ORIGINAL$path"

    fun clearBatchImportSummary() {
        _uiState.update { it.copy(batchImportSummary = null, batchImportSuccess = null) }
    }

    private fun buildTmdbImageUrl(size: String, path: String?): String {
        if (path.isNullOrBlank() || !path.startsWith("/")) return ""
        val allowedSizes = setOf("w342", "w500", "w780", "original")
        val safeSize = if (size in allowedSizes) size else "w500"
        return "https://image.tmdb.org/t/p/$safeSize$path"
    }

    private fun mapMovieGenreToTvGenre(genreId: Int): Int = when (genreId) {
        28, 12 -> 10759 // Action & Adventure
        14, 878 -> 10765 // Sci-Fi & Fantasy
        27, 53 -> 9648 // Closest TV suspense/mystery genre
        10749 -> 18 // Drama fallback for Romance TV
        else -> genreId
    }

    private fun mapGenreNames(genreIds: List<Int>?): List<String> {
        if (genreIds.isNullOrEmpty()) return emptyList()
        val lookup = MockCatalog.genres.associate { it.id to it.nameEn } + mapOf(
            10759 to "Action & Adventure",
            10765 to "Sci-Fi & Fantasy"
        )
        return genreIds.mapNotNull { lookup[it] }.distinct().take(12)
    }

    fun batchImportFromTmdb(
        apiKeyOverride: String,
        mediaType: String,
        year: Int?,
        genreId: Int?,
        limit: Int,
        status: String,
        isArabic: Boolean = false
    ) {
        if (_uiState.value.isBatchImporting) return

        val key = apiKeyOverride.ifBlank { _uiState.value.tmdbConfig.apiKey }
            .ifBlank { initialTmdbApiKey }
            .trim()
        if (key.isBlank()) {
            val msg = if (isArabic) "أدخل مفتاح TMDB API أولاً في الأعلى" else "Enter a TMDB API key first"
            _uiState.update { it.copy(batchImportSummary = msg, batchImportSuccess = false) }
            showBanner(msg)
            return
        }

        if (year != null && year !in 1900..2035) {
            val msg = if (isArabic) "السنة يجب أن تكون بين 1900 و 2035" else "Year must be between 1900 and 2035"
            _uiState.update { it.copy(batchImportSummary = msg, batchImportSuccess = false) }
            showBanner(msg)
            return
        }

        val safeLimit = limit.coerceIn(1, 40)
        val safeStatus = if (status == "draft") "draft" else "published"
        val cfg = _uiState.value.tmdbConfig
        val existingIds = _uiState.value.contents.mapTo(mutableSetOf()) { it.id }
        val existingTmdbKeys = _uiState.value.contents
            .filter { it.tmdbId > 0L }
            .mapTo(mutableSetOf()) { "${it.type}_${it.tmdbId}" }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isBatchImporting = true,
                    batchImportProgress = 0.08f,
                    batchImportSummary = null,
                    batchImportSuccess = null
                )
            }

            try {
                val (candidates, skippedDuplicates) = withContext(Dispatchers.IO) {
                    val fetchMovies = mediaType == "movie" || mediaType == "both"
                    val fetchTv = mediaType == "tv" || mediaType == "both"
                    val movieTarget = if (fetchMovies && fetchTv) (safeLimit + 1) / 2 else safeLimit
                    val tvTarget = if (fetchMovies && fetchTv) safeLimit / 2 else safeLimit

                    val gathered = mutableListOf<AdminContentRecord>()
                    var skipped = 0

                    if (fetchMovies) {
                        val enMovies = TmdbClient.api.discoverMovies(
                            apiKey = key,
                            language = "en-US",
                            sortBy = "popularity.desc",
                            withGenres = genreId?.toString(),
                            year = year
                        ).results
                        val arMoviesById = runCatching {
                            TmdbClient.api.discoverMovies(
                                apiKey = key,
                                language = "ar-SA",
                                sortBy = "popularity.desc",
                                withGenres = genreId?.toString(),
                                year = year
                            ).results.associateBy { it.id }
                        }.getOrDefault(emptyMap())

                        var addedForMovies = 0
                        for (dto in enMovies) {
                            if (addedForMovies >= movieTarget) break
                            val docId = "movie_${dto.id}"
                            if (docId in existingIds || docId in existingTmdbKeys) {
                                skipped++
                                continue
                            }
                            val titleEn = (dto.title ?: dto.originalTitle ?: "").trim().take(200)
                            if (titleEn.isBlank()) continue
                            val arDto = arMoviesById[dto.id]
                            val titleAr = (arDto?.title ?: titleEn).trim().take(200)
                            val parsedYear = dto.releaseDate?.take(4)?.toLongOrNull()
                                ?: year?.toLong()
                                ?: 2026L
                            val rating = (dto.voteAverage ?: 0.0).coerceIn(0.0, 10.0)
                            gathered += AdminContentRecord(
                                id = docId,
                                tmdbId = dto.id.toLong(),
                                type = "movie",
                                title = titleEn,
                                titleAr = titleAr,
                                overview = dto.overview.orEmpty().trim().take(4000),
                                overviewAr = arDto?.overview.orEmpty().trim().take(4000),
                                posterUrl = buildTmdbImageUrl(cfg.posterSize, dto.posterPath),
                                backdropUrl = buildTmdbImageUrl(cfg.backdropSize, dto.backdropPath),
                                releaseYear = parsedYear.coerceIn(1900L, 2035L),
                                rating = rating,
                                genres = mapGenreNames(dto.genreIds),
                                country = dto.originCountry?.firstOrNull()?.take(80) ?: "US",
                                isFeatured = rating >= 8.0,
                                status = safeStatus,
                                seasonCount = 0L
                            )
                            addedForMovies++
                        }
                    }

                    if (fetchTv) {
                        val tvGenreParam = genreId?.let { mapMovieGenreToTvGenre(it).toString() }
                        val enTv = TmdbClient.api.discoverTv(
                            apiKey = key,
                            language = "en-US",
                            sortBy = "popularity.desc",
                            withGenres = tvGenreParam,
                            year = year
                        ).results
                        val arTvById = runCatching {
                            TmdbClient.api.discoverTv(
                                apiKey = key,
                                language = "ar-SA",
                                sortBy = "popularity.desc",
                                withGenres = tvGenreParam,
                                year = year
                            ).results.associateBy { it.id }
                        }.getOrDefault(emptyMap())

                        var addedForTv = 0
                        for (dto in enTv) {
                            if (addedForTv >= tvTarget) break
                            val docId = "tv_${dto.id}"
                            if (docId in existingIds || docId in existingTmdbKeys) {
                                skipped++
                                continue
                            }
                            val titleEn = (dto.name ?: dto.originalName ?: "").trim().take(200)
                            if (titleEn.isBlank()) continue
                            val arDto = arTvById[dto.id]
                            val titleAr = (arDto?.name ?: titleEn).trim().take(200)
                            val parsedYear = dto.firstAirDate?.take(4)?.toLongOrNull()
                                ?: year?.toLong()
                                ?: 2026L
                            val rating = (dto.voteAverage ?: 0.0).coerceIn(0.0, 10.0)
                            gathered += AdminContentRecord(
                                id = docId,
                                tmdbId = dto.id.toLong(),
                                type = "tv",
                                title = titleEn,
                                titleAr = titleAr,
                                overview = dto.overview.orEmpty().trim().take(4000),
                                overviewAr = arDto?.overview.orEmpty().trim().take(4000),
                                posterUrl = buildTmdbImageUrl(cfg.posterSize, dto.posterPath),
                                backdropUrl = buildTmdbImageUrl(cfg.backdropSize, dto.backdropPath),
                                releaseYear = parsedYear.coerceIn(1900L, 2035L),
                                rating = rating,
                                genres = mapGenreNames(dto.genreIds),
                                country = dto.originCountry?.firstOrNull()?.take(80) ?: "US",
                                isFeatured = rating >= 8.0,
                                status = safeStatus,
                                seasonCount = 1L
                            )
                            addedForTv++
                        }
                    }

                    gathered to skipped
                }

                if (candidates.isEmpty()) {
                    val msg = if (skippedDuplicates > 0) {
                        if (isArabic) "جميع النتائج ($skippedDuplicates) موجودة مسبقاً في التطبيق"
                        else "All $skippedDuplicates matching title(s) are already imported"
                    } else {
                        if (isArabic) "لم يتم العثور على نتائج مطابقة للسنة والنوع المحددين"
                        else "No matching titles found for the selected year and genre"
                    }
                    _uiState.update {
                        it.copy(
                            isBatchImporting = false,
                            batchImportProgress = 1f,
                            batchImportSummary = msg,
                            batchImportSuccess = skippedDuplicates > 0
                        )
                    }
                    showBanner(msg)
                    return@launch
                }

                _uiState.update { it.copy(batchImportProgress = 0.25f) }

                val savedRecords = mutableListOf<AdminContentRecord>()
                var failedCount = 0
                val isAdmin = _uiState.value.isVerifiedAdmin

                candidates.forEachIndexed { index, record ->
                    if (isAdmin) {
                        val res = repository.saveContent(record, isNew = true)
                        if (res.isSuccess) {
                            savedRecords += record
                        } else {
                            failedCount++
                        }
                    } else {
                        savedRecords += record
                    }
                    val progress = 0.25f + 0.75f * ((index + 1).toFloat() / candidates.size.toFloat())
                    _uiState.update { it.copy(batchImportProgress = progress.coerceIn(0f, 1f)) }
                }

                if (!isAdmin && savedRecords.isNotEmpty()) {
                    pushLocalLog(
                        "Batch TMDB Import",
                        "tmdb",
                        "Imported ${savedRecords.size} ($mediaType, year=${year ?: "all"}, genre=${genreId ?: "all"})"
                    )
                }

                val summary = if (isArabic) {
                    buildString {
                        append("تمت إضافة ${savedRecords.size} عمل جديد")
                        if (skippedDuplicates > 0) append(" • تم تخطي $skippedDuplicates مكرر")
                        if (failedCount > 0) append(" • فشل $failedCount")
                        if (!isAdmin) append(" (وضع العرض)")
                    }
                } else {
                    buildString {
                        append("Imported ${savedRecords.size} new title(s)")
                        if (skippedDuplicates > 0) append(" • $skippedDuplicates skipped as duplicates")
                        if (failedCount > 0) append(" • $failedCount failed")
                        if (!isAdmin) append(" (Demo)")
                    }
                }

                _uiState.update { state ->
                    val currentIds = state.contents.mapTo(mutableSetOf()) { it.id }
                    val uniqueAdded = savedRecords.filterNot { it.id in currentIds }
                    state.copy(
                        isBatchImporting = false,
                        batchImportProgress = 1f,
                        contents = uniqueAdded + state.contents,
                        batchImportSummary = summary,
                        batchImportSuccess = savedRecords.isNotEmpty()
                    )
                }
                showBanner(summary)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = if (isArabic) {
                    "فشل الاستيراد من TMDB: ${e.localizedMessage ?: "خطأ في الاتصال"}"
                } else {
                    "TMDB batch import failed: ${e.localizedMessage ?: "Connection error"}"
                }
                _uiState.update {
                    it.copy(
                        isBatchImporting = false,
                        batchImportProgress = 0f,
                        batchImportSummary = msg,
                        batchImportSuccess = false
                    )
                }
                showBanner(msg)
            }
        }
    }

    fun testTmdbConnection(apiKey: String) {
        val key = apiKey.trim()
        if (key.isBlank()) {
            _uiState.update {
                it.copy(tmdbTestResult = TmdbConnectionResult(false, "API key is empty", 0))
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(tmdbTestResult = null, isSaving = true) }
            val started = System.currentTimeMillis()
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    TmdbClient.api.getTrendingAll(key, "en-US")
                }
            }
            val elapsed = System.currentTimeMillis() - started
            _uiState.update {
                it.copy(
                    isSaving = false,
                    tmdbTestResult = if (result.isSuccess) {
                        val count = result.getOrNull()?.results?.size ?: 0
                        TmdbConnectionResult(true, "Connected • $count trending titles fetched", elapsed)
                    } else {
                        TmdbConnectionResult(false, result.exceptionOrNull()?.localizedMessage ?: "Request failed", elapsed)
                    }
                )
            }
        }
    }

    // ---- AdMob Config ----
    fun saveAdmobConfig(config: AdmobRemoteConfig) {
        _uiState.update { it.copy(admobConfig = config) }
        onLiveAdmobChanged(config)
        if (_uiState.value.isVerifiedAdmin) {
            _uiState.update { it.copy(isSaving = true) }
            viewModelScope.launch {
                val res = repository.saveAdmobConfig(config)
                _uiState.update { it.copy(isSaving = false) }
                showBanner(if (res.isSuccess) "AdMob config pushed live" else "Failed: ${res.exceptionOrNull()?.localizedMessage}")
            }
        } else {
            pushLocalLog("Updated AdMob", "admob", "Enabled=${config.enabled}, Test=${config.testMode}")
            showBanner("AdMob config applied live (Demo)")
        }
    }

    // ---- TMDB Config & Sync ----
    fun saveTmdbConfig(config: TmdbRemoteConfig, triggerSync: Boolean = false) {
        _uiState.update { it.copy(tmdbConfig = config) }
        if (triggerSync) {
            viewModelScope.launch {
                _uiState.update { it.copy(isSyncingTmdb = true, tmdbSyncProgress = 0.2f) }
                delay(350)
                _uiState.update { it.copy(tmdbSyncProgress = 0.6f) }
                if (_uiState.value.isVerifiedAdmin) {
                    repository.saveTmdbConfig(config, syncedNow = true)
                } else {
                    pushLocalLog("TMDB Sync", "tmdb", "Synced catalog (${config.defaultLanguage})")
                }
                delay(350)
                _uiState.update { it.copy(isSyncingTmdb = false, tmdbSyncProgress = 1f) }
                showBanner("TMDB settings & sync completed")
            }
        } else {
            if (_uiState.value.isVerifiedAdmin) {
                viewModelScope.launch {
                    val res = repository.saveTmdbConfig(config, syncedNow = false)
                    showBanner(if (res.isSuccess) "TMDB settings saved" else "Save failed")
                }
            } else {
                pushLocalLog("Updated TMDB", "tmdb", "Lang=${config.defaultLanguage}")
                showBanner("TMDB settings saved (Demo)")
            }
        }
    }

    // ---- Legal Docs ----
    fun saveLegalDoc(docId: String, doc: LegalDocRecord) {
        _uiState.update { state ->
            state.copy(legalDocs = state.legalDocs + (docId to doc))
        }
        onLiveLegalChanged(docId, doc)
        if (_uiState.value.isVerifiedAdmin) {
            _uiState.update { it.copy(isSaving = true) }
            viewModelScope.launch {
                val res = repository.saveLegalDoc(docId, doc)
                _uiState.update { it.copy(isSaving = false) }
                showBanner(if (res.isSuccess) "Legal doc published live" else "Failed: ${res.exceptionOrNull()?.localizedMessage}")
            }
        } else {
            pushLocalLog("Updated Legal Doc", "legal", "$docId (${doc.version})")
            showBanner("Legal doc applied live (Demo)")
        }
    }

    // ---- User Moderation ----
    fun updateUserModeration(user: AdminUserRecord, isPremium: Boolean, status: String) {
        _uiState.update { state ->
            state.copy(
                users = state.users.map {
                    if (it.userId == user.userId) it.copy(isPremium = isPremium, status = status) else it
                }
            )
        }
        if (_uiState.value.isVerifiedAdmin) {
            viewModelScope.launch {
                val res = repository.updateUserModeration(user, isPremium, status)
                showBanner(if (res.isSuccess) "User updated" else "Update failed")
            }
        } else {
            pushLocalLog("Moderated User", "users", "${user.displayName}: $status, Premium=$isPremium")
            showBanner("Updated ${user.displayName} (Demo)")
        }
    }

    companion object {
        fun buildRepository(context: Context): AdminRepository = AdminRepository(context)
    }
}
