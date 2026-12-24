package com.example.data.model

import androidx.annotation.DrawableRes

enum class MediaType { MOVIE, TV }

data class MediaItem(
    val id: Int,
    val mediaType: MediaType,
    val title: String,
    val originalTitle: String,
    val overview: String,
    val rating: Double,
    val voteCount: Int = 1200,
    val releaseDate: String,
    val year: Int,
    val region: String = "US",
    val genres: List<String> = emptyList(),
    val genreIds: List<Int> = emptyList(),
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    @DrawableRes val localPosterRes: Int? = null,
    @DrawableRes val localBackdropRes: Int? = null,
    val runtimeMinutes: Int = 118,
    val sizeLabel: String = "1.4 GB",
    val isAnime: Boolean = false,
    val isKDrama: Boolean = false
) {
    val key: String get() = "${mediaType.name}_$id"
    val ratingFormatted: String get() = String.format(java.util.Locale.US, "%.1f", rating)
}

data class CastMember(
    val id: Int,
    val name: String,
    val character: String,
    val role: String = "Actor",
    val profileUrl: String? = null,
    @DrawableRes val localRes: Int? = null
)

data class Episode(
    val id: Int,
    val seasonNumber: Int,
    val episodeNumber: Int,
    val title: String,
    val overview: String,
    val runtimeMinutes: Int,
    val stillUrl: String? = null,
    @DrawableRes val localStillRes: Int? = null,
    val airDate: String = "2026"
)

data class SeasonSummary(
    val seasonNumber: Int,
    val name: String,
    val episodeCount: Int
)

data class VideoTrailer(
    val id: String,
    val name: String,
    val site: String,
    val youtubeKey: String,
    val type: String,
    val thumbnailUrl: String? = null,
    @DrawableRes val localThumbRes: Int? = null
)

data class ReviewComment(
    val id: String,
    val author: String,
    val content: String,
    val timestampLabel: String,
    val likes: Int,
    val isLiked: Boolean = false,
    val rating: Int = 5
)

data class MediaDetails(
    val item: MediaItem,
    val cast: List<CastMember>,
    val videos: List<VideoTrailer>,
    val similar: List<MediaItem>,
    val reviews: List<ReviewComment>,
    val seasons: List<SeasonSummary> = emptyList(),
    val episodesBySeason: Map<Int, List<Episode>> = emptyMap(),
    val ageRating: String = "16+",
    val tagline: String = ""
)

data class PersonDetails(
    val id: Int,
    val name: String,
    val biography: String,
    val knownFor: String,
    val birthday: String,
    val placeOfBirth: String,
    val profileUrl: String? = null,
    @DrawableRes val localRes: Int? = null,
    val filmography: List<MediaItem> = emptyList()
)

data class DownloadItem(
    val media: MediaItem,
    val episodeTitle: String? = null,
    val sizeMb: Int = 920,
    val quality: String = "1080p",
    val downloadedAt: Long = System.currentTimeMillis()
)

data class DownloadProgress(
    val media: MediaItem,
    val progress: Float,
    val downloadedMb: Int,
    val totalMb: Int
)

data class NotificationItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val dateLabel: String,
    val isNewRelease: Boolean,
    val isUnread: Boolean,
    val mediaId: Int,
    val mediaType: MediaType,
    @DrawableRes val localPosterRes: Int? = null,
    val posterUrl: String? = null
)

enum class SortOption(val tmdbMovieValue: String, val tmdbTvValue: String) {
    POPULARITY("popularity.desc", "popularity.desc"),
    RATING("vote_average.desc", "vote_average.desc"),
    LATEST("primary_release_date.desc", "first_air_date.desc")
}

data class FilterState(
    val category: String = "ALL", // ALL, MOVIE, TV, ANIME
    val region: String = "ALL",   // ALL, US, KR, JP, GB, FR, EG, ES
    val genreId: Int? = null,
    val year: Int? = null,
    val sort: SortOption = SortOption.POPULARITY
) {
    val activeCount: Int
        get() = listOf(
            category != "ALL",
            region != "ALL",
            genreId != null,
            year != null,
            sort != SortOption.POPULARITY
        ).count { it }
}

data class GenreOption(
    val id: Int,
    val nameEn: String,
    val nameAr: String
)

data class UserProfile(
    val name: String = "Alex Mercer",
    val email: String = "alex.mercer@mova.stream",
    val phone: String = "+1 555 240 8890",
    val isSignedIn: Boolean = true,
    val isPremium: Boolean = false,
    val premiumPlan: String = "",
    val cardLast4: String = ""
)

data class AppSettings(
    val wifiOnly: Boolean = true,
    val downloadQuality: String = "1080p",
    val notifyNewReleases: Boolean = true,
    val notifyGeneral: Boolean = true,
    val notifyUpdates: Boolean = false,
    val notifySubscriptions: Boolean = true,
    val pinLockEnabled: Boolean = false,
    val biometricEnabled: Boolean = true
)

sealed interface MovaScreen {
    data object MainTabs : MovaScreen
    data class Details(val media: MediaItem) : MovaScreen
    data class Actor(val cast: CastMember) : MovaScreen
    data class SeeAll(val title: String, val items: List<MediaItem>) : MovaScreen
    data object Notifications : MovaScreen
    data object Auth : MovaScreen
    data object Premium : MovaScreen
    data object Interests : MovaScreen
    data object EditProfile : MovaScreen
    data object NotificationSettings : MovaScreen
    data object DownloadSettings : MovaScreen
    data object SecuritySettings : MovaScreen
    data object HelpCenter : MovaScreen
    data object PrivacyPolicy : MovaScreen
    data object Admin : MovaScreen
}

enum class MainTab { HOME, EXPLORE, MY_LIST, DOWNLOADS, PROFILE }
