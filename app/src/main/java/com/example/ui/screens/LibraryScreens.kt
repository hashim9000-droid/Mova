package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DownloadItem
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.i18n.LocalMovaStrings
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.MediaPosterCard
import com.example.ui.components.MovaArtwork
import com.example.ui.components.MovaEmptyState
import com.example.ui.components.MovaLogo
import com.example.ui.components.MovaPillChip
import com.example.ui.components.StatusBadge
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaObsidian
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaWhite

@Composable
fun MyListScreen(
    items: List<MediaItem>,
    onMediaClick: (MediaItem) -> Unit,
    onRemoveClick: (MediaItem) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalMovaStrings.current
    var category by remember { mutableStateOf("ALL") }
    var pendingDelete by remember { mutableStateOf<MediaItem?>(null) }

    val filtered = remember(items, category) {
        when (category) {
            "MOVIE" -> items.filter { it.mediaType == MediaType.MOVIE }
            "TV" -> items.filter { it.mediaType == MediaType.TV }
            else -> items
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MovaLogo(iconSize = 24.dp, showWordmark = false)
            Text(
                text = s.navMyList,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MovaWhite
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { MovaPillChip(s.all, category == "ALL", { category = "ALL" }) }
            item { MovaPillChip(s.movies, category == "MOVIE", { category = "MOVIE" }) }
            item { MovaPillChip(s.tvSeries, category == "TV", { category = "TV" }) }
        }

        if (filtered.isEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            MovaEmptyState(
                icon = Icons.Rounded.BookmarkBorder,
                title = s.myListEmptyTitle,
                description = s.myListEmptyDesc,
                actionLabel = s.exploreNow,
                onAction = onExploreClick
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { it.key }) { item ->
                    Box {
                        MediaPosterCard(
                            item = item,
                            onClick = { onMediaClick(item) },
                            cardWidth = null
                        )
                        IconButton(
                            onClick = { pendingDelete = item },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0x99000000)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = s.delete,
                                    tint = MovaWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { item ->
        DeleteConfirmDialog(
            itemTitle = item.title,
            onConfirm = { onRemoveClick(item) },
            onDismiss = { pendingDelete = null }
        )
    }
}

@Composable
fun DownloadsScreen(
    downloads: List<DownloadItem>,
    onPlay: (DownloadItem) -> Unit,
    onDelete: (DownloadItem) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalMovaStrings.current
    var category by remember { mutableStateOf("ALL") }
    var pendingDelete by remember { mutableStateOf<DownloadItem?>(null) }

    val filtered = remember(downloads, category) {
        when (category) {
            "MOVIE" -> downloads.filter { it.media.mediaType == MediaType.MOVIE }
            "TV" -> downloads.filter { it.media.mediaType == MediaType.TV }
            else -> downloads
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MovaLogo(iconSize = 24.dp, showWordmark = false)
            Text(
                text = s.navDownloads,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MovaWhite
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { MovaPillChip(s.all, category == "ALL", { category = "ALL" }) }
            item { MovaPillChip(s.movies, category == "MOVIE", { category = "MOVIE" }) }
            item { MovaPillChip(s.tvSeries, category == "TV", { category = "TV" }) }
        }

        if (filtered.isEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            MovaEmptyState(
                icon = Icons.Rounded.Download,
                title = s.downloadsEmptyTitle,
                description = s.downloadsEmptyDesc,
                actionLabel = s.exploreNow,
                onAction = onExploreClick
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filtered, key = { "${it.media.key}_${it.episodeTitle.orEmpty()}" }) { dl ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MovaSurface)
                            .border(1.dp, MovaBorder, RoundedCornerShape(16.dp))
                            .clickable { onPlay(dl) }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(118.dp)
                                .height(74.dp)
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            MovaArtwork(
                                url = dl.media.backdropUrl ?: dl.media.posterUrl,
                                localRes = dl.media.localBackdropRes ?: dl.media.localPosterRes,
                                contentDescription = dl.media.title,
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
                                    tint = MovaWhite,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = dl.media.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MovaWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${dl.media.runtimeMinutes}m • ${dl.quality}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MovaGreyText
                            )
                            StatusBadge(
                                label = "${dl.sizeMb} MB",
                                containerColor = MovaCrimsonSoft,
                                contentColor = MovaCrimson
                            )
                        }

                        IconButton(onClick = { pendingDelete = dl }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = s.delete,
                                tint = MovaCrimson
                            )
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { dl ->
        DeleteConfirmDialog(
            itemTitle = dl.media.title,
            onConfirm = { onDelete(dl) },
            onDismiss = { pendingDelete = null }
        )
    }
}
