package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CastMember
import com.example.data.model.Episode
import com.example.data.model.MediaDetails
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.ReviewComment
import com.example.data.model.VideoTrailer
import com.example.i18n.LocalMovaStrings
import com.example.ui.components.GiveRatingSheet
import com.example.ui.components.MediaPosterCard
import com.example.ui.components.MovaArtwork
import com.example.ui.components.MovaOutlinedButton
import com.example.ui.components.MovaPrimaryButton
import com.example.ui.components.ShareBottomSheet
import com.example.ui.components.StatusBadge
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaObsidian
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaSurfaceElevated
import com.example.ui.theme.MovaWhite

@Composable
fun DetailsScreen(
    details: MediaDetails,
    isLoading: Boolean,
    isSaved: Boolean,
    isDownloaded: Boolean,
    selectedSeason: Int,
    isSeasonLoading: Boolean,
    userRating: Int,
    extraComments: List<ReviewComment>,
    likedCommentIds: Set<String>,
    onBack: () -> Unit,
    onToggleMyList: (MediaItem) -> Unit,
    onPlay: (MediaItem, VideoTrailer?, Episode?) -> Unit,
    onDownload: (MediaItem, String?) -> Unit,
    onSelectSeason: (Int) -> Unit,
    onSubmitRating: (String, Int) -> Unit,
    onAddComment: (String, String) -> Unit,
    onToggleLikeComment: (String) -> Unit,
    onCastClick: (CastMember) -> Unit,
    onMediaClick: (MediaItem) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val s = LocalMovaStrings.current
    val item = details.item
    var synopsisExpanded by remember { mutableStateOf(false) }
    var activeTab by remember { mutableIntStateOf(0) }
    var showRatingSheet by remember { mutableStateOf(false) }
    var showShareSheet by remember { mutableStateOf(false) }
    var showSeasonMenu by remember { mutableStateOf(false) }
    var commentDraft by remember { mutableStateOf("") }

    BackHandler(onBack = onBack)

    val allComments = remember(extraComments, details.reviews, likedCommentIds) {
        (extraComments + details.reviews).map { comment ->
            val liked = comment.id in likedCommentIds
            comment.copy(isLiked = liked, likes = if (liked) comment.likes + 1 else comment.likes)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaObsidian),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        // Backdrop Banner with floating controls
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
            ) {
                MovaArtwork(
                    url = item.backdropUrl ?: item.posterUrl,
                    localRes = item.localBackdropRes ?: item.localPosterRes,
                    contentDescription = item.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color(0x99000000),
                                0.5f to Color.Transparent,
                                1f to MovaObsidian
                            )
                        )
                )

                // Top floating bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x66000000))
                            .testTag("details_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = s.back,
                            tint = MovaWhite
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = { onToggleMyList(item) },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x66000000))
                                .testTag("details_bookmark_button")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = s.myList,
                                tint = if (isSaved) MovaCrimson else MovaWhite
                            )
                        }
                        IconButton(
                            onClick = { showShareSheet = true },
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color(0x66000000))
                                .testTag("details_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = s.share,
                                tint = MovaWhite
                            )
                        }
                    }
                }
            }
        }

        // Loading indicator when fetching live TMDB details
        if (isLoading) {
            item {
                LinearProgressIndicator(
                    color = MovaCrimson,
                    trackColor = MovaSurface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                )
            }
        }

        // Main Info Section
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp
                    ),
                    color = MovaWhite
                )

                // Rating & Metadata Badges Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Clickable red rating badge opening Give Rating modal
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MovaCrimson,
                        modifier = Modifier
                            .clickable { showRatingSheet = true }
                            .testTag("details_rating_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = s.giveRating,
                                tint = MovaWhite,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = item.ratingFormatted,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MovaWhite
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = MovaWhite,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Text(
                        text = "${item.year}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MovaWhite
                    )
                    StatusBadge(
                        label = details.ageRating,
                        containerColor = MovaSurfaceElevated,
                        contentColor = MovaCrimson
                    )
                    StatusBadge(
                        label = item.region,
                        containerColor = MovaSurfaceElevated,
                        contentColor = MovaWhite
                    )
                    if (userRating > 0) {
                        StatusBadge(
                            label = "★ $userRating/5",
                            containerColor = MovaCrimsonSoft,
                            contentColor = MovaCrimson
                        )
                    }
                }

                // Play & Download Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MovaPrimaryButton(
                        text = s.play,
                        icon = Icons.Rounded.PlayArrow,
                        onClick = { onPlay(item, null, null) },
                        modifier = Modifier.weight(1f),
                        testTag = "details_play_button"
                    )
                    MovaOutlinedButton(
                        text = if (isDownloaded) s.downloaded else s.download,
                        icon = Icons.Rounded.Download,
                        accentColor = MovaCrimson,
                        borderColor = MovaCrimson,
                        onClick = { onDownload(item, null) },
                        modifier = Modifier.weight(1f),
                        testTag = "details_download_button"
                    )
                }

                // Genres line
                if (item.genres.isNotEmpty()) {
                    Text(
                        text = "${s.genres}: ${item.genres.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MovaWhite.copy(alpha = 0.85f)
                    )
                }

                // Expandable Synopsis
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                        .clickable { synopsisExpanded = !synopsisExpanded }
                ) {
                    Text(
                        text = item.overview,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MovaGreyText,
                        maxLines = if (synopsisExpanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (synopsisExpanded) s.viewLess else s.viewMore,
                        style = MaterialTheme.typography.labelLarge,
                        color = MovaCrimson
                    )
                }
            }
        }

        // Cast & Crew Carousel
        if (details.cast.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = s.castAndCrew,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MovaWhite,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(details.cast, key = { "cast_${it.id}" }) { cast ->
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(MovaSurface)
                                .border(1.dp, MovaBorder, RoundedCornerShape(14.dp))
                                .clickable { onCastClick(cast) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (!cast.profileUrl.isNullOrBlank()) {
                                MovaArtwork(
                                    url = cast.profileUrl,
                                    localRes = cast.localRes,
                                    contentDescription = cast.name,
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(MovaCrimsonSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = cast.name,
                                        tint = MovaCrimson
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = cast.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MovaWhite,
                                    maxLines = 1
                                )
                                Text(
                                    text = cast.character.ifBlank { cast.role },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MovaGreyText,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // TV Series Seasons & Episodes Carousel
        if (item.mediaType == MediaType.TV && details.seasons.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(24.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.episodes,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MovaWhite
                    )
                    Box {
                        Surface(
                            shape = CircleShape,
                            color = MovaSurface,
                            border = BorderStroke(1.dp, MovaBorder),
                            modifier = Modifier.clickable { showSeasonMenu = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = details.seasons.firstOrNull { it.seasonNumber == selectedSeason }?.name
                                        ?: "${s.season} $selectedSeason",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MovaCrimson
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = MovaCrimson,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = showSeasonMenu,
                            onDismissRequest = { showSeasonMenu = false },
                            modifier = Modifier.background(MovaSurfaceElevated)
                        ) {
                            details.seasons.forEach { season ->
                                DropdownMenuItem(
                                    text = { Text("${season.name} (${season.episodeCount})", color = MovaWhite) },
                                    onClick = {
                                        showSeasonMenu = false
                                        onSelectSeason(season.seasonNumber)
                                    }
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                val episodes = details.episodesBySeason[selectedSeason].orEmpty()
                if (isSeasonLoading) {
                    LinearProgressIndicator(
                        color = MovaCrimson,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(episodes, key = { "ep_${it.id}" }) { ep ->
                            Column(
                                modifier = Modifier
                                    .width(176.dp)
                                    .clickable { onPlay(item, null, ep) },
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(16f / 9f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(MovaSurface)
                                ) {
                                    MovaArtwork(
                                        url = ep.stillUrl ?: item.backdropUrl,
                                        localRes = ep.localStillRes ?: item.localBackdropRes,
                                        contentDescription = ep.title,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0x55000000)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayCircleFilled,
                                            contentDescription = s.play,
                                            tint = MovaWhite.copy(alpha = 0.9f),
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = ep.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MovaWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${ep.runtimeMinutes}m • S${ep.seasonNumber} E${ep.episodeNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MovaGreyText
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3 Tabbed Sections: Trailers / More Like This / Comments
        item {
            Spacer(modifier = Modifier.height(22.dp))
            val tabs = listOf(s.tabTrailers, s.tabMoreLikeThis, "${s.tabComments} (${allComments.size})")
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = MovaObsidian,
                contentColor = MovaCrimson,
                divider = { HorizontalDivider(color = MovaBorder) },
                indicator = { positions ->
                    if (activeTab < positions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(positions[activeTab]),
                            color = MovaCrimson,
                            height = 3.dp
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        text = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = if (activeTab == idx) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (activeTab == idx) MovaCrimson else MovaGreyText,
                                maxLines = 1
                            )
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        when (activeTab) {
            0 -> {
                if (details.videos.isEmpty()) {
                    item {
                        Text(
                            text = s.noTrailers,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MovaGreyText,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                } else {
                    items(details.videos, key = { "vid_${it.id}" }) { video ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MovaSurface)
                                .border(1.dp, MovaBorder, RoundedCornerShape(14.dp))
                                .clickable { onPlay(item, video, null) }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(126.dp)
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            ) {
                                MovaArtwork(
                                    url = video.thumbnailUrl,
                                    localRes = video.localThumbRes ?: item.localBackdropRes,
                                    contentDescription = video.name,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0x66000000)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayCircleFilled,
                                        contentDescription = s.watchTrailer,
                                        tint = MovaWhite,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = video.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MovaWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                StatusBadge(
                                    label = video.type,
                                    containerColor = MovaCrimsonSoft,
                                    contentColor = MovaCrimson
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                item {
                    val rows = details.similar.chunked(2)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        rows.forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { sim ->
                                    MediaPosterCard(
                                        item = sim,
                                        onClick = { onMediaClick(sim) },
                                        cardWidth = null,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            2 -> {
                // Add Comment Input
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = commentDraft,
                            onValueChange = { commentDraft = it },
                            placeholder = {
                                Text(s.addCommentHint, color = MovaGreyText)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MovaSurface,
                                unfocusedContainerColor = MovaSurface,
                                focusedBorderColor = MovaCrimson,
                                unfocusedBorderColor = MovaBorder,
                                focusedTextColor = MovaWhite,
                                unfocusedTextColor = MovaWhite,
                                cursorColor = MovaCrimson
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("comment_input")
                        )
                        IconButton(
                            onClick = {
                                if (commentDraft.isNotBlank()) {
                                    onAddComment(item.key, commentDraft)
                                    commentDraft = ""
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(MovaCrimson)
                                .testTag("comment_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = s.postComment,
                                tint = MovaWhite
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(allComments, key = { "cmt_${it.id}" }) { comment ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MovaSurface)
                            .border(1.dp, MovaBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MovaCrimsonSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = comment.author.take(1).uppercase(),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MovaCrimson
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = comment.author,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MovaWhite
                                )
                                Text(
                                    text = comment.timestampLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MovaGreyText
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onToggleLikeComment(comment.id) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = if (comment.isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = null,
                                    tint = if (comment.isLiked) MovaCrimson else MovaGreyText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = s.likesCount(comment.likes),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (comment.isLiked) MovaCrimson else MovaGreyText
                                )
                            }
                        }
                        Text(
                            text = comment.content,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MovaWhite.copy(alpha = 0.9f)
                        )
                    }
                }
            }
        }
    }

    if (showRatingSheet) {
        GiveRatingSheet(
            averageRating = item.rating,
            voteCount = item.voteCount,
            initialStars = userRating,
            onSubmit = { stars -> onSubmitRating(item.key, stars) },
            onDismiss = { showRatingSheet = false }
        )
    }

    if (showShareSheet) {
        ShareBottomSheet(
            title = item.title,
            shareUrl = "https://www.themoviedb.org/${if (item.mediaType == MediaType.MOVIE) "movie" else "tv"}/${item.id}",
            onShared = onShowMessage,
            onDismiss = { showShareSheet = false }
        )
    }
}
