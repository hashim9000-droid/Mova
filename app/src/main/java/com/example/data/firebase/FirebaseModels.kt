package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class AdminUserRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val country: String = "United States",
    val countryCode: String = "US",
    val deviceType: String = "android_phone", // android_phone | android_tablet | ios | web
    val appVersion: String = "1.0.0",
    @get:PropertyName("isPremium") @PropertyName("isPremium") val isPremium: Boolean = false,
    val status: String = "active", // active | banned
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val lastActiveAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AdminContentRecord(
    @DocumentId val id: String = "",
    val tmdbId: Long = 0L,
    val type: String = "movie", // movie | tv
    val title: String = "",
    val titleAr: String = "",
    val overview: String = "",
    val overviewAr: String = "",
    val posterUrl: String = "",
    val backdropUrl: String = "",
    val releaseYear: Long = 2026L,
    val rating: Double = 8.0,
    val genres: List<String> = emptyList(),
    val country: String = "US",
    val streamUrl: String = "",
    val trailerUrl: String = "",
    @get:PropertyName("isFeatured") @PropertyName("isFeatured") val isFeatured: Boolean = false,
    val status: String = "published", // published | draft
    val seasonCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "tmdbId" to tmdbId,
        "type" to type,
        "title" to title.trim().take(200),
        "titleAr" to titleAr.trim().take(200),
        "overview" to overview.trim().take(4000),
        "overviewAr" to overviewAr.trim().take(4000),
        "posterUrl" to posterUrl.trim().take(600),
        "backdropUrl" to backdropUrl.trim().take(600),
        "releaseYear" to releaseYear.coerceIn(1900L, 2035L),
        "rating" to rating.coerceIn(0.0, 10.0),
        "genres" to genres.take(12),
        "country" to country.trim().take(80),
        "streamUrl" to streamUrl.trim().take(600),
        "trailerUrl" to trailerUrl.trim().take(600),
        "isFeatured" to isFeatured,
        "status" to if (status == "draft") "draft" else "published",
        "seasonCount" to seasonCount.coerceIn(0L, 100L),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = toCreateMap().filterKeys { it != "createdAt" }
}

@Keep
@IgnoreExtraProperties
data class AdmobRemoteConfig(
    val enabled: Boolean = true,
    val testMode: Boolean = true,
    val androidAppId: String = "ca-app-pub-3940256099942544~3347511713",
    val iosAppId: String = "ca-app-pub-3940256099942544~1458002511",
    val bannerId: String = "ca-app-pub-3940256099942544/6300978111",
    val interstitialId: String = "ca-app-pub-3940256099942544/1033173712",
    val rewardedId: String = "ca-app-pub-3940256099942544/5224354917",
    val appOpenId: String = "ca-app-pub-3940256099942544/9257395921",
    val nativeId: String = "ca-app-pub-3940256099942544/2247696110",
    val homeBanner: Boolean = true,
    val playerInterstitial: Boolean = true,
    val downloadRewarded: Boolean = true,
    val exploreNative: Boolean = false,
    val interstitialFrequencyMinutes: Long = 10L,
    val rewardedUnlockHours: Long = 12L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toMap(): Map<String, Any> = mapOf(
        "enabled" to enabled,
        "testMode" to testMode,
        "androidAppId" to androidAppId.trim().take(128),
        "iosAppId" to iosAppId.trim().take(128),
        "bannerId" to bannerId.trim().take(128),
        "interstitialId" to interstitialId.trim().take(128),
        "rewardedId" to rewardedId.trim().take(128),
        "appOpenId" to appOpenId.trim().take(128),
        "nativeId" to nativeId.trim().take(128),
        "homeBanner" to homeBanner,
        "playerInterstitial" to playerInterstitial,
        "downloadRewarded" to downloadRewarded,
        "exploreNative" to exploreNative,
        "interstitialFrequencyMinutes" to interstitialFrequencyMinutes.coerceIn(1L, 120L),
        "rewardedUnlockHours" to rewardedUnlockHours.coerceIn(1L, 168L),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class TmdbRemoteConfig(
    val apiKey: String = "",
    val defaultLanguage: String = "ar-SA",
    val fallbackLanguage: String = "en-US",
    val autoDetectLanguage: Boolean = true,
    val posterSize: String = "w500",
    val backdropSize: String = "original",
    val includeAdult: Boolean = false,
    val minRating: Double = 6.0,
    val preferredRegions: List<String> = listOf("US", "KR", "JP", "EG", "GB"),
    val autoSyncEnabled: Boolean = true,
    val syncIntervalHours: Long = 12L,
    val cacheTtlMinutes: Long = 60L,
    val showAttribution: Boolean = true,
    @ServerTimestamp val lastSyncedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toMap(includeSyncNow: Boolean = false): Map<String, Any> {
        val base = mutableMapOf<String, Any>(
            "apiKey" to apiKey.trim().take(256),
            "defaultLanguage" to defaultLanguage.trim().take(16),
            "fallbackLanguage" to fallbackLanguage.trim().take(16),
            "autoDetectLanguage" to autoDetectLanguage,
            "posterSize" to posterSize.trim().take(20),
            "backdropSize" to backdropSize.trim().take(20),
            "includeAdult" to includeAdult,
            "minRating" to minRating.coerceIn(0.0, 10.0),
            "preferredRegions" to preferredRegions.take(20),
            "autoSyncEnabled" to autoSyncEnabled,
            "syncIntervalHours" to syncIntervalHours.coerceIn(1L, 168L),
            "cacheTtlMinutes" to cacheTtlMinutes.coerceIn(5L, 1440L),
            "showAttribution" to showAttribution,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (includeSyncNow) {
            base["lastSyncedAt"] = FieldValue.serverTimestamp()
        }
        return base
    }
}

@Keep
@IgnoreExtraProperties
data class LegalDocRecord(
    @DocumentId val id: String = "",
    val titleEn: String = "",
    val titleAr: String = "",
    val contentEn: String = "",
    val contentAr: String = "",
    val version: String = "v1.0",
    @get:PropertyName("isPublished") @PropertyName("isPublished") val isPublished: Boolean = true,
    val notifyUsers: Boolean = false,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toMap(updatedByEmail: String): Map<String, Any> = mapOf(
        "titleEn" to titleEn.trim().take(200),
        "titleAr" to titleAr.trim().take(200),
        "contentEn" to contentEn.take(50000),
        "contentAr" to contentAr.take(50000),
        "version" to version.trim().take(24),
        "isPublished" to isPublished,
        "notifyUsers" to notifyUsers,
        "updatedBy" to updatedByEmail.take(160),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class PresenceRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val online: Boolean = true,
    val deviceType: String = "android_phone",
    val country: String = "US",
    val activity: String = "browsing", // watching | browsing
    @ServerTimestamp val lastSeen: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ActivityLogRecord(
    @DocumentId val id: String = "",
    val action: String = "",
    val category: String = "system",
    val actor: String = "",
    val detail: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)
