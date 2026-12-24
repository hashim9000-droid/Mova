package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppSettings
import com.example.data.model.DownloadItem
import com.example.data.model.MediaItem
import com.example.data.model.ReviewComment
import com.example.data.model.UserProfile
import com.example.data.remote.TmdbClient
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.movaDataStore: DataStore<Preferences> by preferencesDataStore(name = "mova_preferences")

data class PersistedSnapshot(
    val languageMode: String = "auto", // auto, en, ar
    val tmdbApiKey: String = "",
    val myList: List<MediaItem> = emptyList(),
    val downloads: List<DownloadItem> = emptyList(),
    val interests: Set<String> = setOf("Action", "Sci-Fi", "Thriller"),
    val customRatings: Map<String, Int> = emptyMap(),
    val customComments: Map<String, List<ReviewComment>> = emptyMap(),
    val likedCommentIds: Set<String> = emptySet(),
    val profile: UserProfile = UserProfile(),
    val settings: AppSettings = AppSettings()
)

class MovaPreferences(private val context: Context) {
    private val moshi = TmdbClient.buildMoshi()
    private val mediaListAdapter = moshi.adapter<List<MediaItem>>(
        Types.newParameterizedType(List::class.java, MediaItem::class.java)
    )
    private val downloadListAdapter = moshi.adapter<List<DownloadItem>>(
        Types.newParameterizedType(List::class.java, DownloadItem::class.java)
    )
    private val ratingsMapAdapter = moshi.adapter<Map<String, Int>>(
        Types.newParameterizedType(Map::class.java, String::class.java, Int::class.javaObjectType)
    )
    private val commentsMapAdapter = moshi.adapter<Map<String, List<ReviewComment>>>(
        Types.newParameterizedType(
            Map::class.java,
            String::class.java,
            Types.newParameterizedType(List::class.java, ReviewComment::class.java)
        )
    )
    private val profileAdapter = moshi.adapter(UserProfile::class.java)
    private val settingsAdapter = moshi.adapter(AppSettings::class.java)

    private object Keys {
        val LANG_MODE = stringPreferencesKey("language_mode")
        val TMDB_KEY = stringPreferencesKey("tmdb_api_key")
        val MY_LIST = stringPreferencesKey("my_list_json")
        val DOWNLOADS = stringPreferencesKey("downloads_json")
        val INTERESTS = stringSetPreferencesKey("interests")
        val RATINGS = stringPreferencesKey("ratings_json")
        val COMMENTS = stringPreferencesKey("comments_json")
        val LIKED_COMMENTS = stringSetPreferencesKey("liked_comments")
        val PROFILE = stringPreferencesKey("profile_json")
        val SETTINGS = stringPreferencesKey("settings_json")
    }

    val snapshotFlow: Flow<PersistedSnapshot> = context.movaDataStore.data.map { prefs ->
        PersistedSnapshot(
            languageMode = prefs[Keys.LANG_MODE] ?: "auto",
            tmdbApiKey = prefs[Keys.TMDB_KEY] ?: "",
            myList = runCatching {
                prefs[Keys.MY_LIST]?.let { mediaListAdapter.fromJson(it) }
            }.getOrNull().orEmpty(),
            downloads = runCatching {
                prefs[Keys.DOWNLOADS]?.let { downloadListAdapter.fromJson(it) }
            }.getOrNull().orEmpty(),
            interests = prefs[Keys.INTERESTS] ?: setOf("Action", "Sci-Fi", "Thriller"),
            customRatings = runCatching {
                prefs[Keys.RATINGS]?.let { ratingsMapAdapter.fromJson(it) }
            }.getOrNull().orEmpty(),
            customComments = runCatching {
                prefs[Keys.COMMENTS]?.let { commentsMapAdapter.fromJson(it) }
            }.getOrNull().orEmpty(),
            likedCommentIds = prefs[Keys.LIKED_COMMENTS] ?: emptySet(),
            profile = runCatching {
                prefs[Keys.PROFILE]?.let { profileAdapter.fromJson(it) }
            }.getOrNull() ?: UserProfile(),
            settings = runCatching {
                prefs[Keys.SETTINGS]?.let { settingsAdapter.fromJson(it) }
            }.getOrNull() ?: AppSettings()
        )
    }

    suspend fun saveLanguageMode(mode: String) {
        context.movaDataStore.edit { it[Keys.LANG_MODE] = mode }
    }

    suspend fun saveTmdbApiKey(key: String) {
        context.movaDataStore.edit { it[Keys.TMDB_KEY] = key.trim() }
    }

    suspend fun saveMyList(list: List<MediaItem>) {
        context.movaDataStore.edit { it[Keys.MY_LIST] = mediaListAdapter.toJson(list) }
    }

    suspend fun saveDownloads(list: List<DownloadItem>) {
        context.movaDataStore.edit { it[Keys.DOWNLOADS] = downloadListAdapter.toJson(list) }
    }

    suspend fun saveInterests(interests: Set<String>) {
        context.movaDataStore.edit { it[Keys.INTERESTS] = interests }
    }

    suspend fun saveRatings(map: Map<String, Int>) {
        context.movaDataStore.edit { it[Keys.RATINGS] = ratingsMapAdapter.toJson(map) }
    }

    suspend fun saveComments(map: Map<String, List<ReviewComment>>) {
        context.movaDataStore.edit { it[Keys.COMMENTS] = commentsMapAdapter.toJson(map) }
    }

    suspend fun saveLikedCommentIds(ids: Set<String>) {
        context.movaDataStore.edit { it[Keys.LIKED_COMMENTS] = ids }
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.movaDataStore.edit { it[Keys.PROFILE] = profileAdapter.toJson(profile) }
    }

    suspend fun saveSettings(settings: AppSettings) {
        context.movaDataStore.edit { it[Keys.SETTINGS] = settingsAdapter.toJson(settings) }
    }
}
