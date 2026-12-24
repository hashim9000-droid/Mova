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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.mock.MockCatalog
import com.example.data.model.FilterState
import com.example.data.model.MediaItem
import com.example.data.model.SortOption
import com.example.i18n.AppLanguage
import com.example.i18n.LocalMovaStrings
import com.example.ui.components.FilterBottomSheet
import com.example.ui.components.MediaPosterCard
import com.example.ui.components.MovaEmptyState
import com.example.ui.components.MovaPillChip
import com.example.ui.components.ShimmerPosterCard
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaObsidian
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaWhite

@Composable
fun ExploreScreen(
    query: String,
    filterState: FilterState,
    results: List<MediaItem>,
    isLoading: Boolean,
    activeLanguage: AppLanguage,
    onQueryChange: (String) -> Unit,
    onFilterChange: (FilterState) -> Unit,
    onResetFilters: () -> Unit,
    onMediaClick: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalMovaStrings.current
    var showFilterSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding()
    ) {
        // Search Row + Filter Icon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = {
                    Text(
                        text = s.searchPlaceholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MovaGreyText,
                        maxLines = 1
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = s.navExplore,
                        tint = MovaGreyText
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = s.reset,
                                tint = MovaGreyText
                            )
                        }
                    }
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
                    .testTag("explore_search_input")
            )

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (filterState.activeCount > 0) MovaCrimson else MovaCrimsonSoft)
                    .border(1.dp, MovaCrimson.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .clickable { showFilterSheet = true }
                    .testTag("explore_filter_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = s.sortAndFilter,
                    tint = if (filterState.activeCount > 0) MovaWhite else MovaCrimson
                )
                if (filterState.activeCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(MovaWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${filterState.activeCount}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MovaCrimson
                        )
                    }
                }
            }
        }

        // Top Searches Chips when query is blank and no filters active
        if (query.isBlank() && filterState.activeCount == 0) {
            Text(
                text = s.topSearches,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MovaWhite,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MockCatalog.topSearches(activeLanguage)) { term ->
                    MovaPillChip(
                        label = term,
                        selected = false,
                        onClick = { onQueryChange(term) }
                    )
                }
            }
        }

        // Active Removable Filter Pills
        if (filterState.activeCount > 0) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (filterState.category != "ALL") {
                    item {
                        val label = when (filterState.category) {
                            "MOVIE" -> s.movies
                            "TV" -> s.tvSeries
                            "ANIME" -> s.anime
                            else -> filterState.category
                        }
                        MovaPillChip(
                            label = label,
                            selected = true,
                            trailingIcon = Icons.Rounded.Close,
                            onClick = { onFilterChange(filterState.copy(category = "ALL")) }
                        )
                    }
                }
                if (filterState.region != "ALL") {
                    item {
                        val regionPair = MockCatalog.regions.firstOrNull { it.first == filterState.region }?.second
                        val label = if (s.isArabic) regionPair?.second ?: filterState.region else regionPair?.first ?: filterState.region
                        MovaPillChip(
                            label = label,
                            selected = true,
                            trailingIcon = Icons.Rounded.Close,
                            onClick = { onFilterChange(filterState.copy(region = "ALL")) }
                        )
                    }
                }
                if (filterState.genreId != null) {
                    item {
                        val g = MockCatalog.genres.firstOrNull { it.id == filterState.genreId }
                        val label = if (s.isArabic) g?.nameAr ?: "" else g?.nameEn ?: ""
                        MovaPillChip(
                            label = label,
                            selected = true,
                            trailingIcon = Icons.Rounded.Close,
                            onClick = { onFilterChange(filterState.copy(genreId = null)) }
                        )
                    }
                }
                if (filterState.year != null) {
                    item {
                        MovaPillChip(
                            label = "${filterState.year}",
                            selected = true,
                            trailingIcon = Icons.Rounded.Close,
                            onClick = { onFilterChange(filterState.copy(year = null)) }
                        )
                    }
                }
                if (filterState.sort != SortOption.POPULARITY) {
                    item {
                        val label = when (filterState.sort) {
                            SortOption.RATING -> s.sortRating
                            SortOption.LATEST -> s.sortLatest
                            SortOption.POPULARITY -> s.sortPopularity
                        }
                        MovaPillChip(
                            label = label,
                            selected = true,
                            trailingIcon = Icons.Rounded.Close,
                            onClick = { onFilterChange(filterState.copy(sort = SortOption.POPULARITY)) }
                        )
                    }
                }
            }
        }

        if (!isLoading && results.isNotEmpty()) {
            Text(
                text = s.resultsCount(results.size),
                style = MaterialTheme.typography.bodySmall,
                color = MovaGreyText,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        // Results Grid or 404 Not Found
        when {
            isLoading -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 132.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(9) { ShimmerPosterCard(cardWidth = null) }
                }
            }

            results.isEmpty() -> {
                Spacer(modifier = Modifier.height(24.dp))
                MovaEmptyState(
                    icon = Icons.Rounded.SearchOff,
                    title = s.notFoundTitle,
                    description = s.notFoundDesc,
                    actionLabel = s.clearFilters,
                    onAction = onResetFilters
                )
            }

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 132.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(results, key = { it.key }) { item ->
                        MediaPosterCard(
                            item = item,
                            onClick = { onMediaClick(item) },
                            cardWidth = null
                        )
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        FilterBottomSheet(
            currentFilter = filterState,
            onApply = onFilterChange,
            onDismiss = { showFilterSheet = false }
        )
    }
}
