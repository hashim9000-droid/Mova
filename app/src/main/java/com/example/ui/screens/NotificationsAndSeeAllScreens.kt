package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.MediaItem
import com.example.data.model.NotificationItem
import com.example.i18n.LocalMovaStrings
import com.example.ui.components.MediaPosterCard
import com.example.ui.components.MovaArtwork
import com.example.ui.components.MovaTopAppBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaObsidian
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaWhite

@Composable
fun NotificationsScreen(
    notifications: List<NotificationItem>,
    onBack: () -> Unit,
    onMarkAllRead: () -> Unit,
    onNotificationClick: (NotificationItem) -> Unit
) {
    val s = LocalMovaStrings.current
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding()
    ) {
        MovaTopAppBar(
            title = s.notifications,
            onBack = onBack,
            trailing = {
                IconButton(onClick = onMarkAllRead) {
                    Icon(
                        imageVector = Icons.Rounded.DoneAll,
                        contentDescription = s.markAllRead,
                        tint = MovaCrimson
                    )
                }
            }
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(notifications, key = { it.id }) { notif ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MovaSurface)
                        .border(1.dp, MovaBorder, RoundedCornerShape(16.dp))
                        .clickable { onNotificationClick(notif) }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MovaArtwork(
                        url = notif.posterUrl,
                        localRes = notif.localPosterRes,
                        contentDescription = notif.title,
                        modifier = Modifier
                            .width(72.dp)
                            .height(100.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = notif.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MovaWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (notif.isUnread) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(MovaCrimson)
                                )
                            }
                        }
                        Text(
                            text = notif.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MovaGreyText,
                            maxLines = 2
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusBadge(
                                label = if (notif.isNewRelease) s.newReleaseTag else s.updatedTag,
                                containerColor = MovaCrimsonSoft,
                                contentColor = MovaCrimson
                            )
                            Text(
                                text = notif.dateLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MovaGreyText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeeAllScreen(
    title: String,
    items: List<MediaItem>,
    onBack: () -> Unit,
    onMediaClick: (MediaItem) -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding()
    ) {
        MovaTopAppBar(title = title, onBack = onBack)

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 132.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items, key = { it.key }) { item ->
                MediaPosterCard(
                    item = item,
                    onClick = { onMediaClick(item) },
                    cardWidth = null
                )
            }
        }
    }
}
