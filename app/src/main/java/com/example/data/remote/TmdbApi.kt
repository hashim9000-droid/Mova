package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

const val TMDB_BASE_URL = "https://api.themoviedb.org/3/"
const val TMDB_IMAGE_W500 = "https://image.tmdb.org/t/p/w500"
const val TMDB_IMAGE_ORIGINAL = "https://image.tmdb.org/t/p/original"

data class TmdbPageResponse(
    val page: Int = 1,
    val results: List<TmdbMediaDto> = emptyList()
)

data class TmdbMediaDto(
    val id: Int,
    @Json(name = "media_type") val mediaType: String? = null,
    val title: String? = null,
    val name: String? = null,
    @Json(name = "original_title") val originalTitle: String? = null,
    @Json(name = "original_name") val originalName: String? = null,
    val overview: String? = null,
    @Json(name = "vote_average") val voteAverage: Double? = null,
    @Json(name = "vote_count") val voteCount: Int? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "first_air_date") val firstAirDate: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "backdrop_path") val backdropPath: String? = null,
    @Json(name = "genre_ids") val genreIds: List<Int>? = null,
    @Json(name = "origin_country") val originCountry: List<String>? = null
)

data class TmdbGenreDto(val id: Int, val name: String)

data class TmdbCastDto(
    val id: Int,
    val name: String,
    val character: String? = null,
    @Json(name = "known_for_department") val department: String? = null,
    @Json(name = "profile_path") val profilePath: String? = null
)

data class TmdbCreditsDto(val cast: List<TmdbCastDto> = emptyList())

data class TmdbVideoDto(
    val id: String,
    val name: String,
    val site: String,
    val key: String,
    val type: String
)

data class TmdbVideosDto(val results: List<TmdbVideoDto> = emptyList())

data class TmdbAuthorDetailsDto(val rating: Double? = null)

data class TmdbReviewDto(
    val id: String,
    val author: String,
    val content: String,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "author_details") val authorDetails: TmdbAuthorDetailsDto? = null
)

data class TmdbReviewsDto(val results: List<TmdbReviewDto> = emptyList())

data class TmdbSeasonSummaryDto(
    @Json(name = "season_number") val seasonNumber: Int,
    val name: String,
    @Json(name = "episode_count") val episodeCount: Int = 0
)

data class TmdbDetailsDto(
    val id: Int,
    val title: String? = null,
    val name: String? = null,
    @Json(name = "original_title") val originalTitle: String? = null,
    @Json(name = "original_name") val originalName: String? = null,
    val overview: String? = null,
    val tagline: String? = null,
    @Json(name = "vote_average") val voteAverage: Double? = null,
    @Json(name = "vote_count") val voteCount: Int? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "first_air_date") val firstAirDate: String? = null,
    @Json(name = "poster_path") val posterPath: String? = null,
    @Json(name = "backdrop_path") val backdropPath: String? = null,
    val runtime: Int? = null,
    @Json(name = "episode_run_time") val episodeRunTime: List<Int>? = null,
    val genres: List<TmdbGenreDto> = emptyList(),
    @Json(name = "origin_country") val originCountry: List<String>? = null,
    val seasons: List<TmdbSeasonSummaryDto> = emptyList(),
    val credits: TmdbCreditsDto? = null,
    val videos: TmdbVideosDto? = null,
    val similar: TmdbPageResponse? = null,
    val reviews: TmdbReviewsDto? = null
)

data class TmdbEpisodeDto(
    val id: Int,
    @Json(name = "season_number") val seasonNumber: Int,
    @Json(name = "episode_number") val episodeNumber: Int,
    val name: String,
    val overview: String? = null,
    val runtime: Int? = null,
    @Json(name = "still_path") val stillPath: String? = null,
    @Json(name = "air_date") val airDate: String? = null
)

data class TmdbSeasonResponse(
    val episodes: List<TmdbEpisodeDto> = emptyList()
)

data class TmdbCombinedCreditsDto(
    val cast: List<TmdbMediaDto> = emptyList()
)

data class TmdbPersonDto(
    val id: Int,
    val name: String,
    val biography: String? = null,
    @Json(name = "known_for_department") val knownForDepartment: String? = null,
    val birthday: String? = null,
    @Json(name = "place_of_birth") val placeOfBirth: String? = null,
    @Json(name = "profile_path") val profilePath: String? = null,
    @Json(name = "combined_credits") val combinedCredits: TmdbCombinedCreditsDto? = null
)

interface TmdbApiService {
    @GET("trending/all/week")
    suspend fun getTrendingAll(
        @Query("api_key") apiKey: String,
        @Query("language") language: String
    ): TmdbPageResponse

    @GET("movie/now_playing")
    suspend fun getNowPlayingMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String
    ): TmdbPageResponse

    @GET("tv/on_the_air")
    suspend fun getOnTheAirTv(
        @Query("api_key") apiKey: String,
        @Query("language") language: String
    ): TmdbPageResponse

    @GET("trending/movie/week")
    suspend fun getTrendingMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String
    ): TmdbPageResponse

    @GET("movie/top_rated")
    suspend fun getTopRatedMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String
    ): TmdbPageResponse

    @GET("trending/tv/week")
    suspend fun getTrendingTv(
        @Query("api_key") apiKey: String,
        @Query("language") language: String
    ): TmdbPageResponse

    @GET("tv/top_rated")
    suspend fun getTopRatedTv(
        @Query("api_key") apiKey: String,
        @Query("language") language: String
    ): TmdbPageResponse

    @GET("tv/popular")
    suspend fun getPopularTv(
        @Query("api_key") apiKey: String,
        @Query("language") language: String
    ): TmdbPageResponse

    @GET("search/multi")
    suspend fun searchMulti(
        @Query("api_key") apiKey: String,
        @Query("query") query: String,
        @Query("language") language: String,
        @Query("include_adult") includeAdult: Boolean = false
    ): TmdbPageResponse

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("api_key") apiKey: String,
        @Query("language") language: String,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("with_genres") withGenres: String? = null,
        @Query("with_origin_country") withOriginCountry: String? = null,
        @Query("primary_release_year") year: Int? = null,
        @Query("vote_count.gte") minVotes: Int? = null
    ): TmdbPageResponse

    @GET("discover/tv")
    suspend fun discoverTv(
        @Query("api_key") apiKey: String,
        @Query("language") language: String,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("with_genres") withGenres: String? = null,
        @Query("with_origin_country") withOriginCountry: String? = null,
        @Query("first_air_date_year") year: Int? = null,
        @Query("vote_count.gte") minVotes: Int? = null
    ): TmdbPageResponse

    @GET("movie/{id}")
    suspend fun getMovieDetails(
        @Path("id") id: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String,
        @Query("append_to_response") append: String = "credits,videos,similar,reviews"
    ): TmdbDetailsDto

    @GET("tv/{id}")
    suspend fun getTvDetails(
        @Path("id") id: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String,
        @Query("append_to_response") append: String = "credits,videos,similar,reviews"
    ): TmdbDetailsDto

    @GET("tv/{id}/season/{season_number}")
    suspend fun getTvSeason(
        @Path("id") id: Int,
        @Path("season_number") seasonNumber: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String
    ): TmdbSeasonResponse

    @GET("person/{id}")
    suspend fun getPersonDetails(
        @Path("id") id: Int,
        @Query("api_key") apiKey: String,
        @Query("language") language: String,
        @Query("append_to_response") append: String = "combined_credits"
    ): TmdbPersonDto
}

object TmdbClient {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    val api: TmdbApiService by lazy {
        Retrofit.Builder()
            .baseUrl(TMDB_BASE_URL)
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(TmdbApiService::class.java)
    }

    fun buildMoshi(): Moshi = moshi
}
