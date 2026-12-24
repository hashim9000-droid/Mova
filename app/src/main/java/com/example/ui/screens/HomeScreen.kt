package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.firebase.AdmobRemoteConfig
import com.example.data.model.MediaItem
import com.example.data.repository.HomeFeed
import com.example.i18n.AppLanguage
import com.example.i18n.LocalMovaStrings
import com.example.ui.components.AdMobBannerCard
import com.example.ui.components.DEFAULT_ADMOB_BANNER_UNIT_ID
import com.example.ui.components.MediaPosterCard
import com.example.ui.components.MovaArtwork
import com.example.ui.components.MovaLogo
import com.example.ui.components.MovaOutlinedButton
import com.example.ui.components.MovaPrimaryButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShimmerPosterCard
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGreen
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaObsidian
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaWhite

@Composable
fun HomeScreen(
    feed: HomeFeed?,
    isLoading: Boolean,
    isLiveTmdb: Boolean,
    isPremium: Boolean = false,
    admobConfig: AdmobRemoteConfig = AdmobRemoteConfig(),
    activeLanguage: AppLanguage,
    myListKeys: Set<String>,
    unreadNotifications: Int,
    onHeroPlay: (MediaItem) -> Unit,
    onToggleMyList: (MediaItem) -> Unit,
    onMediaClick: (MediaItem) -> Unit,
    onSeeAll: (String, List<MediaItem>) -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onToggleLanguage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalMovaStrings.current
    val showHomeAds = !isPremium && feed != null && admobConfig.enabled && admobConfig.homeBanner
    val resolvedBannerUnitId = if (admobConfig.testMode || admobConfig.bannerId.isBlank()) {
        DEFAULT_ADMOB_BANNER_UNIT_ID
    } else {
        admobConfig.bannerId
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MovaObsidian),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Hero Banner
        item {
            if (isLoading && feed == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(460.dp)
                        .background(MovaSurface)
                )
            } else if (feed != null) {
                HeroBanner(
                    hero = feed.hero,
                    isSaved = feed.hero.key in myListKeys,
                    isLiveTmdb = isLiveTmdb,
                    activeLanguage = activeLanguage,
                    unreadNotifications = unreadNotifications,
                    onPlay = { onHeroPlay(feed.hero) },
                    onToggleMyList = { onToggleMyList(feed.hero) },
                    onOpenDetails = { onMediaClick(feed.hero) },
                    onSearchClick = onSearchClick,
                    onNotificationsClick = onNotificationsClick,
                    onToggleLanguage = onToggleLanguage
                )
            }
        }

        // Demo catalog hint banner if no TMDB key set
        if (feed != null && !isLiveTmdb) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MovaSurface)
                        .border(1.dp, MovaBorder, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MovaCrimson)
                    )
                    Text(
                        text = s.demoBannerHint,
                        style = MaterialTheme.typography.bodySmall,
                        color = MovaGreyText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Top 10 This Week
        item {
            SectionHeader(
                title = s.top10Title,
                actionLabel = s.seeAll,
                onAction = { feed?.let { onSeeAll(s.top10Title, it.top10) } }
            )
            Spacer(modifier = Modifier.height(12.dp))
            if (isLoading && feed == null) {
                ShimmerRow()
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(feed?.top10.orEmpty(), key = { _, item -> "top_${item.key}" }) { index, item ->
                        MediaPosterCard(
                            item = item,
                            rank = index + 1,
                            onClick = { onMediaClick(item) },
                            cardWidth = 148.dp
                        )
                    }
                }
            }
            if (showHomeAds) {
                Spacer(modifier = Modifier.height(16.dp))
                AdMobBannerCard(placementKey = "home_top10", adUnitId = resolvedBannerUnitId)
            }
        }

        // Trending Movies
        item {
            HomeCarouselSection(
                title = s.trendingMoviesTitle,
                actionLabel = s.seeAll,
                items = feed?.trendingMovies.orEmpty(),
                keyPrefix = "tr_mov",
                isLoading = isLoading && feed == null,
                showAd = showHomeAds,
                placementKey = "home_trending_movies",
                adUnitId = resolvedBannerUnitId,
                onMediaClick = onMediaClick,
                onSeeAll = { feed?.let { onSeeAll(s.trendingMoviesTitle, it.trendingMovies) } }
            )
        }

        // New Movies
        item {
            HomeCarouselSection(
                title = s.newMoviesTitle,
                actionLabel = s.seeAll,
                items = feed?.newMovies.orEmpty(),
                keyPrefix = "new_mov",
                isLoading = isLoading && feed == null,
                showAd = showHomeAds,
                placementKey = "home_new_movies",
                adUnitId = resolvedBannerUnitId,
                onMediaClick = onMediaClick,
                onSeeAll = { feed?.let { onSeeAll(s.newMoviesTitle, it.newMovies) } }
            )
        }

        // Featured Movies
        item {
            HomeCarouselSection(
                title = s.featuredMoviesTitle,
                actionLabel = s.seeAll,
                items = feed?.featuredMovies.orEmpty(),
                keyPrefix = "feat_mov",
                isLoading = isLoading && feed == null,
                showAd = showHomeAds,
                placementKey = "home_featured_movies",
                adUnitId = resolvedBannerUnitId,
                onMediaClick = onMediaClick,
                onSeeAll = { feed?.let { onSeeAll(s.featuredMoviesTitle, it.featuredMovies) } }
            )
        }

        // Trending Series
        item {
            HomeCarouselSection(
                title = s.trendingSeriesTitle,
                actionLabel = s.seeAll,
                items = feed?.trendingSeries.orEmpty(),
                keyPrefix = "tr_tv",
                isLoading = isLoading && feed == null,
                showAd = showHomeAds,
                placementKey = "home_trending_series",
                adUnitId = resolvedBannerUnitId,
                onMediaClick = onMediaClick,
                onSeeAll = { feed?.let { onSeeAll(s.trendingSeriesTitle, it.trendingSeries) } }
            )
        }

        // New Series
        item {
            HomeCarouselSection(
                title = s.newSeriesTitle,
                actionLabel = s.seeAll,
                items = feed?.newSeries.orEmpty(),
                keyPrefix = "new_tv",
                isLoading = isLoading && feed == null,
                showAd = showHomeAds,
                placementKey = "home_new_series",
                adUnitId = resolvedBannerUnitId,
                onMediaClick = onMediaClick,
                onSeeAll = { feed?.let { onSeeAll(s.newSeriesTitle, it.newSeries) } }
            )
        }

        // Featured Series
        item {
            HomeCarouselSection(
                title = s.featuredSeriesTitle,
                actionLabel = s.seeAll,
                items = feed?.featuredSeries.orEmpty(),
                keyPrefix = "feat_tv",
                isLoading = isLoading && feed == null,
                showAd = showHomeAds,
                placementKey = "home_featured_series",
                adUnitId = resolvedBannerUnitId,
                onMediaClick = onMediaClick,
                onSeeAll = { feed?.let { onSeeAll(s.featuredSeriesTitle, it.featuredSeries) } }
            )
        }

        // Trending Anime & K-Drama
        item {
            HomeCarouselSection(
                title = s.animeKDramaTitle,
                actionLabel = s.seeAll,
                items = feed?.animeAndKDrama.orEmpty(),
                keyPrefix = "ak",
                isLoading = isLoading && feed == null,
                showAd = showHomeAds,
                placementKey = "home_anime_kdrama",
                adUnitId = resolvedBannerUnitId,
                onMediaClick = onMediaClick,
                onSeeAll = { feed?.let { onSeeAll(s.animeKDramaTitle, it.animeAndKDrama) } }
            )
        }
    }
}

@Composable
private fun HomeCarouselSection(
    title: String,
    actionLabel: String,
    items: List<MediaItem>,
    keyPrefix: String,
    isLoading: Boolean,
    showAd: Boolean,
    placementKey: String,
    adUnitId: String,
    onMediaClick: (MediaItem) -> Unit,
    onSeeAll: () -> Unit
) {
    SectionHeader(
        title = title,
        actionLabel = actionLabel,
        onAction = onSeeAll
    )
    Spacer(modifier = Modifier.height(12.dp))
    if (isLoading) {
        ShimmerRow()
    } else {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { "${keyPrefix}_${it.key}" }) { item ->
                MediaPosterCard(
                    item = item,
                    onClick = { onMediaClick(item) }
                )
            }
        }
    }
    if (showAd) {
        Spacer(modifier = Modifier.height(16.dp))
        AdMobBannerCard(placementKey = placementKey, adUnitId = adUnitId)
    }
}

@Composable
private fun HeroBanner(
    hero: MediaItem,
    isSaved: Boolean,
    isLiveTmdb: Boolean,
    activeLanguage: AppLanguage,
    unreadNotifications: Int,
    onPlay: () -> Unit,
    onToggleMyList: () -> Unit,
    onOpenDetails: () -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onToggleLanguage: () -> Unit
) {
    val s = LocalMovaStrings.current

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val bannerHeight = if (maxWidth >= 600.dp) 520.dp else 470.dp

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(bannerHeight)
                .clickable(onClick = onOpenDetails)
        ) {
            MovaArtwork(
                url = hero.backdropUrl ?: hero.posterUrl,
                localRes = hero.localBackdropRes ?: hero.localPosterRes,
                contentDescription = hero.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Top & bottom atmospheric obsidian gradients
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xCC0E1015),
                            0.28f to Color.Transparent,
                            0.55f to Color(0x66181A20),
                            1.0f to MovaObsidian
                        )
                    )
            )

            // Floating Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MovaLogo(iconSize = 28.dp, showWordmark = true)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    // Quick EN/AR toggle badge
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x66000000))
                            .border(1.dp, Color(0x33FFFFFF), CircleShape)
                            .clickable(onClick = onToggleLanguage)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("lang_toggle_chip")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = s.language,
                                tint = MovaWhite,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = activeLanguage.code.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MovaWhite
                            )
                        }
                    }

                    IconButton(
                        onClick = onSearchClick,
                        modifier = Modifier.testTag("home_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = s.navExplore,
                            tint = MovaWhite
                        )
                    }

                    Box {
                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = s.notifications,
                                tint = MovaWhite
                            )
                        }
                        if (unreadNotifications > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 10.dp, end = 10.dp)
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(MovaCrimson)
                                    .border(1.dp, MovaObsidian, CircleShape)
                            )
                        }
                    }
                }
            }

            // Hero Content Overlay
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (isLiveTmdb) MovaGreen.copy(alpha = 0.2f) else MovaCrimsonSoft)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isLiveTmdb) s.liveTmdbBadge else s.demoModeBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLiveTmdb) MovaGreen else MovaCrimson
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MovaCrimson)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "★ ${hero.ratingFormatted}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MovaWhite
                        )
                    }
                    Text(
                        text = "${hero.year}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MovaWhite.copy(alpha = 0.85f)
                    )
                }

                Text(
                    text = hero.title,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 32.sp,
                        lineHeight = 38.sp
                    ),
                    color = MovaWhite,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = hero.genres.joinToString(", ").ifEmpty { hero.releaseDate },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MovaWhite.copy(alpha = 0.8f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MovaPrimaryButton(
                        text = s.play,
                        icon = Icons.Rounded.PlayArrow,
                        onClick = onPlay,
                        testTag = "hero_play_button"
                    )
                    MovaOutlinedButton(
                        text = if (isSaved) s.inMyList else s.myList,
                        icon = if (isSaved) Icons.Rounded.Check else Icons.Rounded.Add,
                        accentColor = MovaWhite,
                        borderColor = MovaWhite,
                        onClick = onToggleMyList,
                        testTag = "hero_mylist_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun ShimmerRow() {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(5) {
            ShimmerPosterCard()
        }
    }
}
