package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.MediaItem
import com.example.data.model.PersonDetails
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
fun ActorScreen(
    person: PersonDetails,
    isLoading: Boolean,
    onBack: () -> Unit,
    onMediaClick: (MediaItem) -> Unit
) {
    val s = LocalMovaStrings.current
    var bioExpanded by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding()
    ) {
        MovaTopAppBar(title = person.name, onBack = onBack)
        if (isLoading) {
            LinearProgressIndicator(
                color = MovaCrimson,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(MovaSurface)
                        .border(1.dp, MovaBorder, RoundedCornerShape(20.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!person.profileUrl.isNullOrBlank()) {
                        MovaArtwork(
                            url = person.profileUrl,
                            localRes = person.localRes,
                            contentDescription = person.name,
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(88.dp)
                                .clip(CircleShape)
                                .background(MovaCrimsonSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = person.name,
                                tint = MovaCrimson,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = person.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MovaWhite
                        )
                        StatusBadge(
                            label = person.knownFor,
                            containerColor = MovaCrimsonSoft,
                            contentColor = MovaCrimson
                        )
                        Text(
                            text = "${person.birthday} • ${person.placeOfBirth}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MovaGreyText
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                        .clickable { bioExpanded = !bioExpanded },
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = s.biography,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MovaWhite
                    )
                    Text(
                        text = person.biography,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MovaGreyText,
                        maxLines = if (bioExpanded) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (bioExpanded) s.viewLess else s.viewMore,
                        style = MaterialTheme.typography.labelLarge,
                        color = MovaCrimson
                    )
                }
            }

            item {
                Text(
                    text = s.filmography,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MovaWhite
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    person.filmography.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { item ->
                                MediaPosterCard(
                                    item = item,
                                    onClick = { onMediaClick(item) },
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
    }
}
