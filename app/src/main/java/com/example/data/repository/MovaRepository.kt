package com.example.data.repository

import com.example.BuildConfig
import com.example.data.mock.MockCatalog
import com.example.data.model.CastMember
import com.example.data.model.Episode
import com.example.data.model.FilterState
import com.example.data.model.MediaDetails
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.PersonDetails
import com.example.data.model.ReviewComment
import com.example.data.model.SeasonSummary
import com.example.data.model.SortOption
import com.example.data.model.VideoTrailer
import com.example.data.remote.TMDB_IMAGE_ORIGINAL
import com.example.data.remote.TMDB_IMAGE_W500
import com.example.data.remote.TmdbApiService
import com.example.data.remote.TmdbClient
import com.example.data.remote.TmdbMediaDto
import com.example.i18n.AppLanguage

data class HomeFeed(
    val hero: MediaItem,
    val top10: List<MediaItem>,
    val trendingMovies: List<MediaItem>,
    val newMovies: List<MediaItem>,
    val featuredMovies: List<MediaItem>,
    val trendingSeries: List<MediaItem>,
    val newSeries: List<MediaItem>,
    val featuredSeries: List<MediaItem>,
    val newReleases: List<MediaItem>,
    val popularSeries: List<MediaItem>,
    val animeAndKDrama: List<MediaItem>,
    val isLiveTmdb: Boolean
)

class MovaRepository(
    private val api: TmdbApiService = TmdbClient.api
) {
    private fun resolveApiKey(userKey: String): String {
        val trimmed = userKey.trim()
        if (trimmed.isNotEmpty()) return trimmed
        val envKey = runCatching { BuildConfig.TMDB_API_KEY }.getOrDefault("")
        return if (envKey.isNotBlank() && envKey != "MY_TMDB_API_KEY") envKey else ""
    }

    fun hasValidKey(userKey: String): Boolean = resolveApiKey(userKey).isNotEmpty()

    suspend fun loadHomeFeed(language: AppLanguage, userApiKey: String): HomeFeed {
        val key = resolveApiKey(userApiKey)
        if (key.isEmpty()) return mockHomeFeed(language)

        return runCatching {
            val locale = language.tmdbLocale
            val trending = api.getTrendingAll(key, locale).results
                .filter { it.mediaType != "person" }
                .map { it.toMediaItem(defaultType = MediaType.MOVIE) }
            val trendingMovies = api.getTrendingMovies(key, locale).results
                .map { it.toMediaItem(defaultType = MediaType.MOVIE) }
            val nowPlaying = api.getNowPlayingMovies(key, locale).results
                .map { it.toMediaItem(defaultType = MediaType.MOVIE) }
            val topRatedMovies = api.getTopRatedMovies(key, locale).results
                .map { it.toMediaItem(defaultType = MediaType.MOVIE) }
            val trendingTv = api.getTrendingTv(key, locale).results
                .map { it.toMediaItem(defaultType = MediaType.TV) }
            val onTheAirTv = api.getOnTheAirTv(key, locale).results
                .map { it.toMediaItem(defaultType = MediaType.TV) }
            val topRatedTv = api.getTopRatedTv(key, locale).results
                .map { it.toMediaItem(defaultType = MediaType.TV) }
            val popularTv = api.getPopularTv(key, locale).results
                .map { it.toMediaItem(defaultType = MediaType.TV) }
            val anime = api.discoverTv(
                apiKey = key,
                language = locale,
                withGenres = "16",
                withOriginCountry = "JP"
            ).results.map { it.toMediaItem(defaultType = MediaType.TV).copy(isAnime = true) }
            val kDrama = api.discoverTv(
                apiKey = key,
                language = locale,
                withGenres = "18",
                withOriginCountry = "KR"
            ).results.map { it.toMediaItem(defaultType = MediaType.TV).copy(isKDrama = true) }

            val top10 = trending.take(10)
            val hero = top10.firstOrNull { !it.backdropUrl.isNullOrBlank() } ?: top10.first()
            HomeFeed(
                hero = hero,
                top10 = top10,
                trendingMovies = trendingMovies.take(12),
                newMovies = nowPlaying.take(12),
                featuredMovies = topRatedMovies.take(12),
                trendingSeries = trendingTv.take(12),
                newSeries = onTheAirTv.take(12),
                featuredSeries = topRatedTv.take(12),
                newReleases = nowPlaying.take(12),
                popularSeries = popularTv.take(12),
                animeAndKDrama = (anime.take(6) + kDrama.take(6)),
                isLiveTmdb = true
            )
        }.getOrElse {
            mockHomeFeed(language)
        }
    }

    suspend fun searchOrDiscover(
        query: String,
        filter: FilterState,
        language: AppLanguage,
        userApiKey: String
    ): Pair<List<MediaItem>, Boolean> {
        val key = resolveApiKey(userApiKey)
        if (key.isEmpty()) {
            return mockSearchOrDiscover(query, filter, language) to false
        }

        return runCatching {
            val locale = language.tmdbLocale
            val results = if (query.isNotBlank()) {
                api.searchMulti(key, query.trim(), locale).results
                    .filter { it.mediaType == "movie" || it.mediaType == "tv" }
                    .map { it.toMediaItem(MediaType.MOVIE) }
            } else {
                val region = filter.region.takeUnless { it == "ALL" }
                val genreParam = when {
                    filter.category == "ANIME" && filter.genreId != null -> "16,${filter.genreId}"
                    filter.category == "ANIME" -> "16"
                    else -> filter.genreId?.toString()
                }
                val regionParam = if (filter.category == "ANIME" && region == null) "JP" else region
                val minVotes = if (filter.sort == SortOption.RATING) 150 else null

                val movies = if (filter.category == "ALL" || filter.category == "MOVIE") {
                    api.discoverMovies(
                        apiKey = key,
                        language = locale,
                        sortBy = filter.sort.tmdbMovieValue,
                        withGenres = genreParam,
                        withOriginCountry = regionParam,
                        year = filter.year,
                        minVotes = minVotes
                    ).results.map { it.toMediaItem(MediaType.MOVIE) }
                } else emptyList()

                val tv = if (filter.category == "ALL" || filter.category == "TV" || filter.category == "ANIME") {
                    api.discoverTv(
                        apiKey = key,
                        language = locale,
                        sortBy = filter.sort.tmdbTvValue,
                        withGenres = genreParam,
                        withOriginCountry = regionParam,
                        year = filter.year,
                        minVotes = minVotes
                    ).results.map { it.toMediaItem(MediaType.TV) }
                } else emptyList()

                when (filter.sort) {
                    SortOption.RATING -> (movies + tv).sortedByDescending { it.rating }
                    SortOption.LATEST -> (movies + tv).sortedByDescending { it.releaseDate }
                    SortOption.POPULARITY -> interleave(movies, tv)
                }
            }
            results to true
        }.getOrElse {
            mockSearchOrDiscover(query, filter, language) to false
        }
    }

    suspend fun loadDetails(
        item: MediaItem,
        language: AppLanguage,
        userApiKey: String
    ): MediaDetails {
        val key = resolveApiKey(userApiKey)
        if (key.isEmpty()) return MockCatalog.buildDetails(item, language)

        return runCatching {
            val locale = language.tmdbLocale
            val dto = if (item.mediaType == MediaType.MOVIE) {
                api.getMovieDetails(item.id, key, locale)
            } else {
                api.getTvDetails(item.id, key, locale)
            }

            // Fall back to English synopsis if Arabic overview is blank
            val overview = if (dto.overview.isNullOrBlank() && language == AppLanguage.AR) {
                runCatching {
                    if (item.mediaType == MediaType.MOVIE) {
                        api.getMovieDetails(item.id, key, "en-US", "credits").overview
                    } else {
                        api.getTvDetails(item.id, key, "en-US", "credits").overview
                    }
                }.getOrNull().orEmpty().ifBlank { item.overview }
            } else {
                dto.overview.orEmpty().ifBlank { item.overview }
            }

            val updatedItem = item.copy(
                title = dto.title ?: dto.name ?: item.title,
                originalTitle = dto.originalTitle ?: dto.originalName ?: item.originalTitle,
                overview = overview,
                rating = dto.voteAverage ?: item.rating,
                voteCount = dto.voteCount ?: item.voteCount,
                releaseDate = dto.releaseDate ?: dto.firstAirDate ?: item.releaseDate,
                year = (dto.releaseDate ?: dto.firstAirDate)?.take(4)?.toIntOrNull() ?: item.year,
                genres = dto.genres.map { it.name }.ifEmpty { item.genres },
                posterUrl = dto.posterPath?.let { "$TMDB_IMAGE_W500$it" } ?: item.posterUrl,
                backdropUrl = dto.backdropPath?.let { "$TMDB_IMAGE_ORIGINAL$it" } ?: item.backdropUrl,
                runtimeMinutes = dto.runtime ?: dto.episodeRunTime?.firstOrNull() ?: item.runtimeMinutes
            )

            val cast = dto.credits?.cast.orEmpty().take(12).map {
                CastMember(
                    id = it.id,
                    name = it.name,
                    character = it.character.orEmpty(),
                    role = it.department ?: "Actor",
                    profileUrl = it.profilePath?.let { path -> "$TMDB_IMAGE_W500$path" }
                )
            }

            val videos = dto.videos?.results.orEmpty()
                .filter { it.site.equals("YouTube", ignoreCase = true) }
                .take(8)
                .map {
                    VideoTrailer(
                        id = it.id,
                        name = it.name,
                        site = it.site,
                        youtubeKey = it.key,
                        type = it.type,
                        thumbnailUrl = "https://img.youtube.com/vi/${it.key}/hqdefault.jpg"
                    )
                }

            val similar = dto.similar?.results.orEmpty().take(12).map {
                it.toMediaItem(item.mediaType)
            }

            val reviews = dto.reviews?.results.orEmpty().take(10).map {
                ReviewComment(
                    id = it.id,
                    author = it.author,
                    content = it.content.take(420),
                    timestampLabel = it.createdAt?.take(10) ?: "2026",
                    likes = (it.id.hashCode().and(0x7F)) + 4,
                    rating = ((it.authorDetails?.rating ?: 8.0) / 2.0).toInt().coerceIn(1, 5)
                )
            }

            val seasons = if (item.mediaType == MediaType.TV) {
                dto.seasons.filter { it.seasonNumber > 0 }.map {
                    SeasonSummary(it.seasonNumber, it.name, it.episodeCount)
                }
            } else emptyList()

            val firstSeasonEpisodes = if (item.mediaType == MediaType.TV && seasons.isNotEmpty()) {
                mapOf(
                    seasons.first().seasonNumber to loadSeasonEpisodes(
                        tvId = item.id,
                        seasonNumber = seasons.first().seasonNumber,
                        language = language,
                        userApiKey = userApiKey
                    )
                )
            } else emptyMap()

            MediaDetails(
                item = updatedItem,
                cast = cast,
                videos = videos,
                similar = similar,
                reviews = reviews.ifEmpty { MockCatalog.buildDetails(updatedItem, language).reviews },
                seasons = seasons,
                episodesBySeason = firstSeasonEpisodes,
                tagline = dto.tagline.orEmpty()
            )
        }.getOrElse {
            MockCatalog.buildDetails(item, language)
        }
    }

    suspend fun loadSeasonEpisodes(
        tvId: Int,
        seasonNumber: Int,
        language: AppLanguage,
        userApiKey: String
    ): List<Episode> {
        val key = resolveApiKey(userApiKey)
        if (key.isEmpty()) {
            val mockItem = MockCatalog.allItems(language).firstOrNull { it.id == tvId }
                ?: MockCatalog.allItems(language).first { it.mediaType == MediaType.TV }
            return MockCatalog.buildDetails(mockItem, language).episodesBySeason[seasonNumber].orEmpty()
        }
        return runCatching {
            api.getTvSeason(tvId, seasonNumber, key, language.tmdbLocale).episodes.map {
                Episode(
                    id = it.id,
                    seasonNumber = it.seasonNumber,
                    episodeNumber = it.episodeNumber,
                    title = it.name,
                    overview = it.overview.orEmpty(),
                    runtimeMinutes = it.runtime ?: 45,
                    stillUrl = it.stillPath?.let { path -> "$TMDB_IMAGE_W500$path" },
                    airDate = it.airDate.orEmpty()
                )
            }
        }.getOrElse { emptyList() }
    }

    suspend fun loadPersonDetails(
        cast: CastMember,
        language: AppLanguage,
        userApiKey: String
    ): PersonDetails {
        val key = resolveApiKey(userApiKey)
        if (key.isEmpty()) return MockCatalog.personDetails(cast, language)

        return runCatching {
            val dto = api.getPersonDetails(cast.id, key, language.tmdbLocale)
            val bio = if (dto.biography.isNullOrBlank() && language == AppLanguage.AR) {
                runCatching { api.getPersonDetails(cast.id, key, "en-US", "").biography }
                    .getOrNull().orEmpty()
            } else {
                dto.biography.orEmpty()
            }
            PersonDetails(
                id = dto.id,
                name = dto.name,
                biography = bio.ifBlank { MockCatalog.personDetails(cast, language).biography },
                knownFor = dto.knownForDepartment ?: cast.role,
                birthday = dto.birthday ?: "-",
                placeOfBirth = dto.placeOfBirth ?: "-",
                profileUrl = dto.profilePath?.let { "$TMDB_IMAGE_W500$it" } ?: cast.profileUrl,
                filmography = dto.combinedCredits?.cast.orEmpty()
                    .distinctBy { it.id }
                    .sortedByDescending { it.voteCount ?: 0 }
                    .take(18)
                    .map { it.toMediaItem(MediaType.MOVIE) }
            )
        }.getOrElse {
            MockCatalog.personDetails(cast, language)
        }
    }

    private fun mockHomeFeed(language: AppLanguage): HomeFeed {
        val items = MockCatalog.allItems(language)
        val movies = items.filter { it.mediaType == MediaType.MOVIE }
        val series = items.filter { it.mediaType == MediaType.TV }
        return HomeFeed(
            hero = items.first(),
            top10 = items.take(10),
            trendingMovies = movies.sortedByDescending { it.voteCount },
            newMovies = movies.sortedByDescending { it.releaseDate },
            featuredMovies = movies.sortedByDescending { it.rating },
            trendingSeries = series.sortedByDescending { it.voteCount },
            newSeries = series.sortedByDescending { it.releaseDate },
            featuredSeries = series.sortedByDescending { it.rating },
            newReleases = items.sortedByDescending { it.releaseDate },
            popularSeries = series,
            animeAndKDrama = items.filter { it.isAnime || it.isKDrama },
            isLiveTmdb = false
        )
    }

    private fun mockSearchOrDiscover(
        query: String,
        filter: FilterState,
        language: AppLanguage
    ): List<MediaItem> {
        var list = MockCatalog.allItems(language)
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            list = list.filter {
                it.title.lowercase().contains(q) ||
                    it.originalTitle.lowercase().contains(q) ||
                    it.genres.any { g -> g.lowercase().contains(q) } ||
                    it.overview.lowercase().contains(q)
            }
        }
        when (filter.category) {
            "MOVIE" -> list = list.filter { it.mediaType == MediaType.MOVIE }
            "TV" -> list = list.filter { it.mediaType == MediaType.TV }
            "ANIME" -> list = list.filter { it.isAnime }
        }
        if (filter.region != "ALL") {
            list = list.filter { it.region == filter.region }
        }
        if (filter.genreId != null) {
            list = list.filter { filter.genreId in it.genreIds }
        }
        if (filter.year != null) {
            list = list.filter { it.year == filter.year }
        }
        return when (filter.sort) {
            SortOption.POPULARITY -> list.sortedByDescending { it.voteCount }
            SortOption.RATING -> list.sortedByDescending { it.rating }
            SortOption.LATEST -> list.sortedByDescending { it.releaseDate }
        }
    }

    private fun TmdbMediaDto.toMediaItem(defaultType: MediaType): MediaItem {
        val type = when (mediaType) {
            "tv" -> MediaType.TV
            "movie" -> MediaType.MOVIE
            else -> defaultType
        }
        val displayTitle = title ?: name ?: originalTitle ?: originalName ?: "Untitled"
        val dateStr = releaseDate ?: firstAirDate ?: "2026"
        val genreMap = MockCatalog.genres.associateBy { it.id }
        val resolvedGenres = genreIds.orEmpty().mapNotNull { genreMap[it]?.nameEn }
        return MediaItem(
            id = id,
            mediaType = type,
            title = displayTitle,
            originalTitle = originalTitle ?: originalName ?: displayTitle,
            overview = overview.orEmpty(),
            rating = voteAverage ?: 7.5,
            voteCount = voteCount ?: 100,
            releaseDate = dateStr,
            year = dateStr.take(4).toIntOrNull() ?: 2026,
            region = originCountry?.firstOrNull() ?: "US",
            genres = resolvedGenres,
            genreIds = genreIds.orEmpty(),
            posterUrl = posterPath?.let { "$TMDB_IMAGE_W500$it" },
            backdropUrl = backdropPath?.let { "$TMDB_IMAGE_ORIGINAL$it" },
            runtimeMinutes = if (type == MediaType.TV) 45 else 118,
            sizeLabel = if (type == MediaType.TV) "720 MB" else "1.4 GB"
        )
    }

    private fun interleave(a: List<MediaItem>, b: List<MediaItem>): List<MediaItem> {
        val out = mutableListOf<MediaItem>()
        val max = maxOf(a.size, b.size)
        for (i in 0 until max) {
            if (i < a.size) out += a[i]
            if (i < b.size) out += b[i]
        }
        return out
    }
}
