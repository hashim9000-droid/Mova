package com.example.ui.admin

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.firebase.AdminContentRecord
import com.example.data.firebase.AdminDemoData
import com.example.ui.components.MovaOutlinedButton
import com.example.ui.components.MovaPillChip
import com.example.ui.components.MovaPrimaryButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.MovaBlue
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGold
import com.example.ui.theme.MovaGreen
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaObsidian
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaWhite

@Composable
fun AdminContentTab(
    vm: AdminViewModel,
    state: AdminUiState,
    isArabic: Boolean
) {
    var search by remember { mutableStateOf("") }
    var typeFilter by remember { mutableStateOf("ALL") } // ALL | movie | tv
    var statusFilter by remember { mutableStateOf("ALL") } // ALL | published | draft
    var selectedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var editingItem by remember { mutableStateOf<AdminContentRecord?>(null) }
    var isNewItem by remember { mutableStateOf(false) }
    var confirmBulkDelete by remember { mutableStateOf(false) }

    val filtered = remember(state.contents, search, typeFilter, statusFilter) {
        state.contents.filter { item ->
            val matchesSearch = search.isBlank() ||
                item.title.contains(search, true) ||
                item.titleAr.contains(search, true)
            val matchesType = typeFilter == "ALL" || item.type == typeFilter
            val matchesStatus = statusFilter == "ALL" || item.status == statusFilter
            matchesSearch && matchesType && matchesStatus
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AdminInputField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = if (isArabic) "ابحث في المحتوى..." else "Search movies & series...",
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MovaGreyText) },
                    modifier = Modifier.weight(1f)
                )
                MovaPrimaryButton(
                    text = if (isArabic) "إضافة" else "Add",
                    icon = Icons.Rounded.Add,
                    onClick = {
                        isNewItem = true
                        editingItem = AdminContentRecord()
                    },
                    testTag = "admin_add_content_button"
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("ALL" to (if (isArabic) "الكل" else "All"), "movie" to (if (isArabic) "أفلام" else "Movies"), "tv" to (if (isArabic) "مسلسلات" else "TV")).forEach { (k, label) ->
                    MovaPillChip(label = label, selected = typeFilter == k, onClick = { typeFilter = k })
                }
                listOf("published" to (if (isArabic) "منشور" else "Published"), "draft" to (if (isArabic) "مسودة" else "Draft")).forEach { (k, label) ->
                    MovaPillChip(
                        label = label,
                        selected = statusFilter == k,
                        onClick = { statusFilter = if (statusFilter == k) "ALL" else k }
                    )
                }
            }
        }

        if (selectedIds.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MovaCrimsonSoft)
                        .border(1.dp, MovaCrimson, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "${selectedIds.size} selected",
                        color = MovaWhite,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        if (isArabic) "نشر" else "Publish",
                        color = MovaGreen,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.clickable {
                            vm.bulkUpdateContentStatus(selectedIds, "published")
                            selectedIds = emptySet()
                        }.padding(8.dp)
                    )
                    Text(
                        if (isArabic) "مسودة" else "Draft",
                        color = MovaGold,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.clickable {
                            vm.bulkUpdateContentStatus(selectedIds, "draft")
                            selectedIds = emptySet()
                        }.padding(8.dp)
                    )
                    IconButton(onClick = { confirmBulkDelete = true }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = MovaCrimson)
                    }
                }
            }
        }

        items(filtered, key = { it.id }) { item ->
            val checked = item.id in selectedIds
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MovaSurface)
                    .border(1.dp, if (checked) MovaCrimson else MovaBorder, RoundedCornerShape(16.dp))
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = {
                        selectedIds = if (it) selectedIds + item.id else selectedIds - item.id
                    },
                    colors = CheckboxDefaults.colors(checkedColor = MovaCrimson)
                )
                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 68.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MovaObsidian),
                    contentAlignment = Alignment.Center
                ) {
                    if (item.posterUrl.isNotBlank()) {
                        AsyncImage(
                            model = item.posterUrl,
                            contentDescription = item.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Text(item.type.uppercase(), color = MovaCrimson, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (isArabic && item.titleAr.isNotBlank()) item.titleAr else item.title,
                        color = MovaWhite,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusBadge(
                            label = item.status.uppercase(),
                            containerColor = if (item.status == "published") MovaGreen.copy(alpha = 0.18f) else MovaGold.copy(alpha = 0.18f),
                            contentColor = if (item.status == "published") MovaGreen else MovaGold
                        )
                        Text("★ ${item.rating}", color = MovaGold, style = MaterialTheme.typography.labelSmall)
                        Text("${item.releaseYear}", color = MovaGreyText, style = MaterialTheme.typography.labelSmall)
                        if (item.isFeatured) {
                            Icon(Icons.Rounded.Star, contentDescription = "Featured", tint = MovaCrimson, modifier = Modifier.size(14.dp))
                        }
                    }
                }
                IconButton(onClick = {
                    isNewItem = false
                    editingItem = item
                }) {
                    Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = MovaWhite)
                }
            }
        }
    }

    editingItem?.let { draftInit ->
        ContentEditorDialog(
            initial = draftInit,
            isNew = isNewItem,
            isArabic = isArabic,
            vm = vm,
            tmdbResults = state.tmdbImportResults,
            isSearchingTmdb = state.isSearchingTmdb,
            onDismiss = {
                editingItem = null
                vm.clearTmdbImportResults()
            },
            onSave = { updated ->
                vm.saveContent(updated, isNewItem)
                editingItem = null
                vm.clearTmdbImportResults()
            }
        )
    }

    if (confirmBulkDelete) {
        AlertDialog(
            onDismissRequest = { confirmBulkDelete = false },
            containerColor = MovaSurface,
            title = { Text(if (isArabic) "تأكيد الحذف" else "Confirm Delete", color = MovaWhite) },
            text = { Text("Delete ${selectedIds.size} selected item(s)?", color = MovaGreyText) },
            confirmButton = {
                MovaPrimaryButton(
                    text = if (isArabic) "حذف" else "Delete",
                    onClick = {
                        vm.deleteContent(selectedIds)
                        selectedIds = emptySet()
                        confirmBulkDelete = false
                    }
                )
            },
            dismissButton = {
                MovaOutlinedButton(text = if (isArabic) "إلغاء" else "Cancel", onClick = { confirmBulkDelete = false })
            }
        )
    }
}

@Composable
private fun ContentEditorDialog(
    initial: AdminContentRecord,
    isNew: Boolean,
    isArabic: Boolean,
    vm: AdminViewModel,
    tmdbResults: List<com.example.data.remote.TmdbMediaDto>,
    isSearchingTmdb: Boolean,
    onDismiss: () -> Unit,
    onSave: (AdminContentRecord) -> Unit
) {
    var title by remember(initial) { mutableStateOf(initial.title) }
    var titleAr by remember(initial) { mutableStateOf(initial.titleAr) }
    var overview by remember(initial) { mutableStateOf(initial.overview) }
    var overviewAr by remember(initial) { mutableStateOf(initial.overviewAr) }
    var posterUrl by remember(initial) { mutableStateOf(initial.posterUrl) }
    var backdropUrl by remember(initial) { mutableStateOf(initial.backdropUrl) }
    var streamUrl by remember(initial) { mutableStateOf(initial.streamUrl) }
    var trailerUrl by remember(initial) { mutableStateOf(initial.trailerUrl) }
    var type by remember(initial) { mutableStateOf(initial.type) }
    var status by remember(initial) { mutableStateOf(initial.status) }
    var yearStr by remember(initial) { mutableStateOf(initial.releaseYear.toString()) }
    var ratingStr by remember(initial) { mutableStateOf(initial.rating.toString()) }
    var seasonsStr by remember(initial) { mutableStateOf(initial.seasonCount.toString()) }
    var isFeatured by remember(initial) { mutableStateOf(initial.isFeatured) }
    var tmdbQuery by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MovaSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = if (isNew) (if (isArabic) "إضافة محتوى جديد" else "Add Content") else (if (isArabic) "تعديل المحتوى" else "Edit Content"),
                color = MovaCrimson,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Quick Import from TMDB
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    AdminInputField(
                        value = tmdbQuery,
                        onValueChange = { tmdbQuery = it },
                        placeholder = if (isArabic) "استيراد سريع من TMDB..." else "Quick Import from TMDB...",
                        modifier = Modifier.weight(1f)
                    )
                    MovaOutlinedButton(
                        text = if (isArabic) "بحث" else "Find",
                        onClick = { vm.searchTmdbForImport(tmdbQuery) }
                    )
                }
                if (isSearchingTmdb) {
                    CircularProgressIndicator(color = MovaCrimson, modifier = Modifier.size(20.dp))
                }
                if (tmdbResults.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        tmdbResults.take(4).forEach { dto ->
                            val dtoTitle = dto.title ?: dto.name ?: "Untitled"
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MovaObsidian)
                                    .clickable {
                                        title = dtoTitle
                                        overview = dto.overview.orEmpty()
                                        type = if (dto.mediaType == "tv") "tv" else "movie"
                                        posterUrl = vm.dtoToPosterUrl(dto.posterPath)
                                        backdropUrl = vm.dtoToBackdropUrl(dto.backdropPath)
                                        ratingStr = String.format(java.util.Locale.US, "%.1f", dto.voteAverage ?: 8.0)
                                        yearStr = (dto.releaseDate ?: dto.firstAirDate)?.take(4) ?: "2026"
                                        vm.clearTmdbImportResults()
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(dtoTitle, color = MovaWhite, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Text(dto.mediaType.orEmpty().uppercase(), color = MovaCrimson, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MovaPillChip(label = "Movie", selected = type == "movie", onClick = { type = "movie" })
                    MovaPillChip(label = "TV Series", selected = type == "tv", onClick = { type = "tv" })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MovaPillChip(label = "Published", selected = status == "published", onClick = { status = "published" })
                    MovaPillChip(label = "Draft", selected = status == "draft", onClick = { status = "draft" })
                }

                AdminInputField(title, { title = it }, placeholder = "Title (EN)")
                AdminInputField(titleAr, { titleAr = it }, placeholder = "العنوان (AR)")
                AdminInputField(overview, { overview = it }, placeholder = "Overview (EN)", singleLine = false)
                AdminInputField(overviewAr, { overviewAr = it }, placeholder = "الوصف (AR)", singleLine = false)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminInputField(yearStr, { yearStr = it }, placeholder = "Year", modifier = Modifier.weight(1f))
                    AdminInputField(ratingStr, { ratingStr = it }, placeholder = "Rating", modifier = Modifier.weight(1f))
                    if (type == "tv") {
                        AdminInputField(seasonsStr, { seasonsStr = it }, placeholder = "Seasons", modifier = Modifier.weight(1f))
                    }
                }
                AdminInputField(posterUrl, { posterUrl = it }, placeholder = "Poster URL")
                AdminInputField(backdropUrl, { backdropUrl = it }, placeholder = "Backdrop URL")
                AdminInputField(streamUrl, { streamUrl = it }, placeholder = "Stream URL")
                AdminInputField(trailerUrl, { trailerUrl = it }, placeholder = "Trailer URL")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isArabic) "عرض مميز في الرئيسية" else "Featured on Hero Banner", color = MovaWhite, modifier = Modifier.weight(1f))
                    Switch(
                        checked = isFeatured,
                        onCheckedChange = { isFeatured = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = MovaCrimson, checkedThumbColor = MovaWhite)
                    )
                }
            }
        },
        confirmButton = {
            var urlError by remember { mutableStateOf<String?>(null) }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                urlError?.let {
                    Text(it, color = MovaCrimson, style = MaterialTheme.typography.labelSmall)
                }
                MovaPrimaryButton(
                    text = if (isArabic) "حفظ" else "Save",
                    onClick = {
                        val urls = listOf(posterUrl, backdropUrl, streamUrl, trailerUrl)
                        val invalid = urls.any { it.isNotBlank() && !it.trim().startsWith("https://", ignoreCase = true) }
                        if (invalid) {
                            urlError = if (isArabic) "يجب أن تبدأ جميع الروابط بـ https://" else "All URLs must start with https://"
                            return@MovaPrimaryButton
                        }
                        urlError = null
                        if (title.isNotBlank()) {
                            onSave(
                                initial.copy(
                                    type = type,
                                    title = title,
                                    titleAr = titleAr,
                                    overview = overview,
                                    overviewAr = overviewAr,
                                    posterUrl = posterUrl.trim(),
                                    backdropUrl = backdropUrl.trim(),
                                    streamUrl = streamUrl.trim(),
                                    trailerUrl = trailerUrl.trim(),
                                    releaseYear = yearStr.toLongOrNull() ?: 2026L,
                                    rating = ratingStr.toDoubleOrNull() ?: 8.0,
                                    seasonCount = seasonsStr.toLongOrNull() ?: 0L,
                                    isFeatured = isFeatured,
                                    status = status
                                )
                            )
                        }
                    }
                )
            }
        },
        dismissButton = {
            MovaOutlinedButton(text = if (isArabic) "إلغاء" else "Cancel", onClick = onDismiss)
        }
    )
}

@Composable
fun AdminUsersTab(
    vm: AdminViewModel,
    state: AdminUiState,
    isArabic: Boolean
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(state.users, search) {
        state.users.filter {
            search.isBlank() ||
                it.displayName.contains(search, true) ||
                it.email.contains(search, true) ||
                it.country.contains(search, true)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AdminInputField(
                value = search,
                onValueChange = { search = it },
                placeholder = if (isArabic) "ابحث عن مستخدم..." else "Search users by name, email, or country...",
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MovaGreyText) }
            )
        }

        items(filtered, key = { it.userId.ifBlank { it.email } }) { user ->
            val isBanned = user.status == "banned"
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MovaSurface)
                    .border(1.dp, if (isBanned) MovaCrimson else MovaBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.displayName, color = MovaWhite, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Text("${user.email} • ${user.countryCode} • ${user.deviceType}", color = MovaGreyText, style = MaterialTheme.typography.labelSmall)
                    }
                    if (user.isPremium) {
                        StatusBadge("PRO", MovaGold.copy(alpha = 0.2f), MovaGold)
                    }
                    StatusBadge(
                        label = user.status.uppercase(),
                        containerColor = if (isBanned) MovaCrimsonSoft else MovaGreen.copy(alpha = 0.16f),
                        contentColor = if (isBanned) MovaCrimson else MovaGreen
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MovaOutlinedButton(
                        text = if (user.isPremium) (if (isArabic) "إزالة بريميوم" else "Remove Pro") else (if (isArabic) "ترقية بريميوم" else "Grant Pro"),
                        icon = Icons.Rounded.WorkspacePremium,
                        accentColor = MovaGold,
                        borderColor = MovaGold,
                        onClick = { vm.updateUserModeration(user, !user.isPremium, user.status) },
                        modifier = Modifier.weight(1f)
                    )
                    MovaOutlinedButton(
                        text = if (isBanned) (if (isArabic) "إلغاء الحظر" else "Unban") else (if (isArabic) "حظر" else "Ban"),
                        icon = if (isBanned) Icons.Rounded.CheckCircle else Icons.Rounded.Block,
                        accentColor = if (isBanned) MovaGreen else MovaCrimson,
                        borderColor = if (isBanned) MovaGreen else MovaCrimson,
                        onClick = { vm.updateUserModeration(user, user.isPremium, if (isBanned) "active" else "banned") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun AdminSecurityTab(
    isArabic: Boolean,
    onCopied: () -> Unit
) {
    val context = LocalContext.current
    val projectId = remember(context) { runCatching { context.getString(R.string.project_id) }.getOrDefault("gen-lang-client-0487817698") }
    val dbId = remember(context) { runCatching { context.getString(R.string.firestore_database_id) }.getOrDefault("ai-studio-android-mova-d917c5f7-b7a4-47d1-931a-69d787cc2706") }
    var showRules by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AdminCard(title = if (isArabic) "إعدادات Firebase المشتركة" else "Shared Firebase Project") {
                Text("Project ID: $projectId", color = MovaWhite, style = MaterialTheme.typography.bodySmall)
                Text("Database ID: $dbId", color = MovaGreyText, style = MaterialTheme.typography.labelSmall)
                Text(
                    text = if (isArabic) {
                        "تسجيل دخول المسؤول محمي بـ Google Sign-In وقواعد Zero-Trust على الخادم."
                    } else {
                        "Admin access is enforced server-side via Google Sign-In and Zero-Trust Firestore security rules."
                    },
                    color = MovaGreen,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        item {
            AdminCard(
                title = "firestore.rules",
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(onClick = {
                            copyText(context, "firestore.rules", AdminDemoData.firestoreRulesText)
                            onCopied()
                        }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy Rules", tint = MovaCrimson)
                        }
                        IconButton(onClick = { showRules = !showRules }) {
                            Icon(
                                if (showRules) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Toggle Rules",
                                tint = MovaWhite
                            )
                        }
                    }
                }
            ) {
                if (showRules) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MovaObsidian)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = AdminDemoData.firestoreRulesText,
                            color = MovaBlue,
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AdminInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = MovaGreyText, style = MaterialTheme.typography.bodySmall) },
        singleLine = singleLine,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MovaObsidian,
            unfocusedContainerColor = MovaObsidian,
            focusedBorderColor = MovaCrimson,
            unfocusedBorderColor = MovaBorder,
            focusedTextColor = MovaWhite,
            unfocusedTextColor = MovaWhite,
            cursorColor = MovaCrimson
        ),
        modifier = modifier.fillMaxWidth()
    )
}

fun copyText(context: Context, label: String, value: String) {
    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    cb?.setPrimaryClip(ClipData.newPlainText(label, value))
}
