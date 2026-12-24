package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.mock.MockCatalog
import com.example.data.model.FilterState
import com.example.data.model.SortOption
import com.example.i18n.LocalMovaStrings
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaWhite

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    currentFilter: FilterState,
    onApply: (FilterState) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalMovaStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember(currentFilter) { mutableStateOf(currentFilter) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MovaSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = s.sortAndFilter,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MovaCrimson
            )
            HorizontalDivider(color = MovaBorder)

            // Categories
            Text(
                text = s.categories,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MovaWhite
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "ALL" to s.all,
                    "MOVIE" to s.movies,
                    "TV" to s.tvSeries,
                    "ANIME" to s.anime
                ).forEach { (key, label) ->
                    MovaPillChip(
                        label = label,
                        selected = draft.category == key,
                        onClick = { draft = draft.copy(category = key) }
                    )
                }
            }

            // Regions
            Text(
                text = s.regions,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MovaWhite
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MockCatalog.regions.forEach { (code, names) ->
                    MovaPillChip(
                        label = if (s.isArabic) names.second else names.first,
                        selected = draft.region == code,
                        onClick = { draft = draft.copy(region = code) }
                    )
                }
            }

            // Genres
            Text(
                text = s.genres,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MovaWhite
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MovaPillChip(
                    label = s.all,
                    selected = draft.genreId == null,
                    onClick = { draft = draft.copy(genreId = null) }
                )
                MockCatalog.genres.forEach { genre ->
                    MovaPillChip(
                        label = if (s.isArabic) genre.nameAr else genre.nameEn,
                        selected = draft.genreId == genre.id,
                        onClick = { draft = draft.copy(genreId = genre.id) }
                    )
                }
            }

            // Years
            Text(
                text = s.releaseYear,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MovaWhite
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MovaPillChip(
                    label = s.all,
                    selected = draft.year == null,
                    onClick = { draft = draft.copy(year = null) }
                )
                MockCatalog.years.forEach { yr ->
                    MovaPillChip(
                        label = "$yr",
                        selected = draft.year == yr,
                        onClick = { draft = draft.copy(year = yr) }
                    )
                }
            }

            // Sort by
            Text(
                text = s.sortBy,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MovaWhite
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    SortOption.POPULARITY to s.sortPopularity,
                    SortOption.RATING to s.sortRating,
                    SortOption.LATEST to s.sortLatest
                ).forEach { (option, label) ->
                    MovaPillChip(
                        label = label,
                        selected = draft.sort == option,
                        onClick = { draft = draft.copy(sort = option) }
                    )
                }
            }

            HorizontalDivider(color = MovaBorder)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MovaOutlinedButton(
                    text = s.reset,
                    onClick = { draft = FilterState() },
                    accentColor = MovaCrimson,
                    borderColor = MovaCrimsonSoft,
                    modifier = Modifier.weight(1f),
                    testTag = "filter_reset_button"
                )
                MovaPrimaryButton(
                    text = s.apply,
                    onClick = {
                        onApply(draft)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "filter_apply_button"
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
