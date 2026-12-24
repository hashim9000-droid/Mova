package com.example.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.firebase.AdminDemoData
import com.example.data.mock.MockCatalog
import com.example.ui.components.MovaOutlinedButton
import com.example.ui.components.MovaPillChip
import com.example.ui.components.MovaPrimaryButton
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGold
import com.example.ui.theme.MovaGreen
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaObsidian
import com.example.ui.theme.MovaWhite

@Composable
fun AdminAdmobTab(
    vm: AdminViewModel,
    state: AdminUiState,
    isArabic: Boolean
) {
    val context = LocalContext.current
    var draft by remember(state.admobConfig) { mutableStateOf(state.admobConfig) }
    var freqSlider by remember(draft.interstitialFrequencyMinutes) {
        mutableFloatStateOf(draft.interstitialFrequencyMinutes.toFloat())
    }
    var rewardSlider by remember(draft.rewardedUnlockHours) {
        mutableFloatStateOf(draft.rewardedUnlockHours.toFloat())
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AdminCard(title = if (isArabic) "التحكم العام بإعلانات AdMob" else "AdMob Master Controls") {
                ToggleRow(
                    label = if (isArabic) "تفعيل الإعلانات في التطبيق" else "Enable Ads Globally",
                    checked = draft.enabled,
                    onCheckedChange = { draft = draft.copy(enabled = it) }
                )
                ToggleRow(
                    label = if (isArabic) "وضع الاختبار (Test Mode)" else "Test Mode (Official Test IDs)",
                    checked = draft.testMode,
                    onCheckedChange = { draft = draft.copy(testMode = it) }
                )
                if (draft.testMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MovaGold.copy(alpha = 0.14f))
                            .border(1.dp, MovaGold, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = MovaGold, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isArabic) "وضع الاختبار نشط. أوقفه واستبدل المعرفات قبل النشر."
                            else "Test Mode is active. Switch off and use live IDs before publishing.",
                            color = MovaGold,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            AdminCard(title = if (isArabic) "معرّفات الوحدات الإعلانية" else "Ad Unit IDs") {
                AdUnitRow("Android App ID", draft.androidAppId, { draft = draft.copy(androidAppId = it) }) {
                    copyText(context, "Android App ID", draft.androidAppId)
                    vm.showBanner("Copied")
                }
                AdUnitRow("iOS App ID", draft.iosAppId, { draft = draft.copy(iosAppId = it) }) {
                    copyText(context, "iOS App ID", draft.iosAppId)
                    vm.showBanner("Copied")
                }
                AdUnitRow("Banner Unit ID", draft.bannerId, { draft = draft.copy(bannerId = it) }) {
                    copyText(context, "Banner ID", draft.bannerId)
                    vm.showBanner("Copied")
                }
                AdUnitRow("Interstitial Unit ID", draft.interstitialId, { draft = draft.copy(interstitialId = it) }) {
                    copyText(context, "Interstitial ID", draft.interstitialId)
                    vm.showBanner("Copied")
                }
                AdUnitRow("Rewarded Unit ID", draft.rewardedId, { draft = draft.copy(rewardedId = it) }) {
                    copyText(context, "Rewarded ID", draft.rewardedId)
                    vm.showBanner("Copied")
                }
                AdUnitRow("App Open Unit ID", draft.appOpenId, { draft = draft.copy(appOpenId = it) }) {
                    copyText(context, "App Open ID", draft.appOpenId)
                    vm.showBanner("Copied")
                }
                AdUnitRow("Native Unit ID", draft.nativeId, { draft = draft.copy(nativeId = it) }) {
                    copyText(context, "Native ID", draft.nativeId)
                    vm.showBanner("Copied")
                }
            }
        }

        item {
            AdminCard(title = if (isArabic) "أماكن الظهور وحدود التكرار" else "Placements & Frequency Capping") {
                ToggleRow(if (isArabic) "بانر الصفحة الرئيسية" else "Home Screen Banners", draft.homeBanner) {
                    draft = draft.copy(homeBanner = it)
                }
                ToggleRow(if (isArabic) "إعلان بيني عند التشغيل" else "Player Interstitial", draft.playerInterstitial) {
                    draft = draft.copy(playerInterstitial = it)
                }
                ToggleRow(if (isArabic) "إعلان مكافأة للتحميل" else "Download Rewarded", draft.downloadRewarded) {
                    draft = draft.copy(downloadRewarded = it)
                }
                ToggleRow(if (isArabic) "إعلان أصلي في الاستكشاف" else "Explore Native Ad", draft.exploreNative) {
                    draft = draft.copy(exploreNative = it)
                }

                Text(
                    "${if (isArabic) "الفاصل بين الإعلانات البينية" else "Interstitial Frequency"}: ${freqSlider.toInt()} min",
                    color = MovaWhite,
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = freqSlider,
                    onValueChange = { freqSlider = it },
                    valueRange = 1f..60f,
                    colors = SliderDefaults.colors(thumbColor = MovaCrimson, activeTrackColor = MovaCrimson)
                )

                Text(
                    "${if (isArabic) "مدة الفتح بالمكافأة" else "Rewarded Unlock"}: ${rewardSlider.toInt()} hrs",
                    color = MovaWhite,
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = rewardSlider,
                    onValueChange = { rewardSlider = it },
                    valueRange = 1f..72f,
                    colors = SliderDefaults.colors(thumbColor = MovaCrimson, activeTrackColor = MovaCrimson)
                )
            }
        }

        item {
            MovaPrimaryButton(
                text = if (isArabic) "حفظ وتطبيق مباشر" else "Save & Push Live",
                icon = Icons.Rounded.CloudUpload,
                onClick = {
                    vm.saveAdmobConfig(
                        draft.copy(
                            interstitialFrequencyMinutes = freqSlider.toLong(),
                            rewardedUnlockHours = rewardSlider.toLong()
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "admin_save_admob_button"
            )
        }
    }
}

@Composable
private fun AdUnitRow(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    onCopy: () -> Unit
) {
    val isValid = value.isBlank() || value.startsWith("ca-app-pub-")
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = MovaGreyText, style = MaterialTheme.typography.labelSmall)
            if (!isValid) {
                Text("Invalid format", color = MovaCrimson, style = MaterialTheme.typography.labelSmall)
            }
        }
        AdminInputField(
            value = value,
            onValueChange = onChange,
            placeholder = "ca-app-pub-...",
            trailingIcon = {
                IconButton(onClick = onCopy) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy $label", tint = MovaGreyText)
                }
            }
        )
    }
}

@Composable
fun AdminTmdbTab(
    vm: AdminViewModel,
    state: AdminUiState,
    isArabic: Boolean
) {
    var draft by remember(state.tmdbConfig) { mutableStateOf(state.tmdbConfig) }
    var showKey by remember { mutableStateOf(false) }
    var minRating by remember(draft.minRating) { mutableFloatStateOf(draft.minRating.toFloat()) }
    var batchType by remember { mutableStateOf("both") }
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var customYearText by remember { mutableStateOf("") }
    var selectedGenreId by remember { mutableStateOf<Int?>(null) }
    var batchLimit by remember { mutableIntStateOf(10) }
    var batchStatus by remember { mutableStateOf("published") }
    val regions = listOf("US", "KR", "JP", "EG", "GB", "FR", "ES", "IQ", "SA")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            AdminCard(title = if (isArabic) "مفتاح TMDB API v3" else "TMDB API v3 Connection") {
                AdminInputField(
                    value = draft.apiKey,
                    onValueChange = { draft = draft.copy(apiKey = it) },
                    placeholder = "Paste TMDB API Key v3",
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(
                                if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Toggle visibility",
                                tint = MovaGreyText
                            )
                        }
                    }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MovaOutlinedButton(
                        text = if (isArabic) "اختبار الاتصال" else "Test Connection",
                        icon = Icons.Rounded.NetworkCheck,
                        onClick = { vm.testTmdbConnection(draft.apiKey) },
                        modifier = Modifier.weight(1f),
                        testTag = "admin_tmdb_test_button"
                    )
                    MovaPrimaryButton(
                        text = if (isArabic) "مزامنة الآن" else "Sync Now",
                        icon = Icons.Rounded.Sync,
                        onClick = {
                            vm.saveTmdbConfig(draft.copy(minRating = minRating.toDouble()), triggerSync = true)
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "admin_tmdb_sync_button"
                    )
                }

                if (state.isSyncingTmdb) {
                    LinearProgressIndicator(
                        progress = { state.tmdbSyncProgress },
                        color = MovaCrimson,
                        trackColor = MovaObsidian,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                state.tmdbTestResult?.let { res ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (res.success) MovaGreen.copy(alpha = 0.14f) else MovaCrimsonSoft)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (res.success) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = if (res.success) MovaGreen else MovaCrimson
                        )
                        Text(
                            "${res.message} (${res.latencyMs}ms)",
                            color = if (res.success) MovaGreen else MovaCrimson,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            val customYearParsed = customYearText.trim().toIntOrNull()
            val customYearInvalid = customYearText.isNotBlank() && (customYearParsed == null || customYearParsed !in 1900..2035)
            val resolvedYear = if (customYearText.isNotBlank()) customYearParsed else selectedYear

            AdminCard(title = if (isArabic) "إضافة أفلام ومسلسلات دفعة واحدة" else "Batch Import Movies & Series") {
                Text(
                    text = if (isArabic) "استورد مجموعة أعمال مباشرة من TMDB حسب السنة والنوع وأضفها إلى التطبيق دفعة واحدة مع دمج الاسم والوصف بالعربية والإنجليزية ومنع التكرار."
                    else "Discover titles from TMDB by release year and genre, merge EN/AR metadata, skip duplicates, and add them to the app in one batch.",
                    color = MovaGreyText,
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    if (isArabic) "نوع المحتوى" else "Content Type",
                    color = MovaGreyText,
                    style = MaterialTheme.typography.labelSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "both" to (if (isArabic) "الكل (أفلام ومسلسلات)" else "Both"),
                        "movie" to (if (isArabic) "أفلام فقط" else "Movies"),
                        "tv" to (if (isArabic) "مسلسلات فقط" else "Series")
                    ).forEach { (code, label) ->
                        MovaPillChip(
                            label = label,
                            selected = batchType == code,
                            onClick = { batchType = code }
                        )
                    }
                }

                Text(
                    if (isArabic) "سنة الإصدار" else "Release Year",
                    color = MovaGreyText,
                    style = MaterialTheme.typography.labelSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MovaPillChip(
                        label = if (isArabic) "الكل" else "All",
                        selected = selectedYear == null && customYearText.isBlank(),
                        onClick = {
                            selectedYear = null
                            customYearText = ""
                        }
                    )
                    MockCatalog.years.forEach { yr ->
                        MovaPillChip(
                            label = yr.toString(),
                            selected = selectedYear == yr && customYearText.isBlank(),
                            onClick = {
                                selectedYear = yr
                                customYearText = ""
                            }
                        )
                    }
                }
                AdminInputField(
                    value = customYearText,
                    onValueChange = { input ->
                        customYearText = input.filter(Char::isDigit).take(4)
                        if (customYearText.isNotBlank()) selectedYear = null
                    },
                    placeholder = if (isArabic) "أو أدخل سنة محددة (مثال: 2019)" else "Or enter a specific year (e.g., 2019)"
                )
                if (customYearInvalid) {
                    Text(
                        text = if (isArabic) "يرجى إدخال سنة صحيحة بين 1900 و 2035" else "Please enter a valid year between 1900 and 2035",
                        color = MovaCrimson,
                        style = MaterialTheme.typography.labelSmall
                    )
                }

                Text(
                    if (isArabic) "التصنيف / النوع" else "Genre",
                    color = MovaGreyText,
                    style = MaterialTheme.typography.labelSmall
                )
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MovaPillChip(
                        label = if (isArabic) "كل التصنيفات" else "All Genres",
                        selected = selectedGenreId == null,
                        onClick = { selectedGenreId = null }
                    )
                    MockCatalog.genres.forEach { genre ->
                        MovaPillChip(
                            label = if (isArabic) genre.nameAr else genre.nameEn,
                            selected = selectedGenreId == genre.id,
                            onClick = { selectedGenreId = genre.id }
                        )
                    }
                }

                Text(
                    if (isArabic) "عدد الأعمال في الدفعة" else "Batch Size",
                    color = MovaGreyText,
                    style = MaterialTheme.typography.labelSmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(5, 10, 15, 20).forEach { count ->
                        MovaPillChip(
                            label = count.toString(),
                            selected = batchLimit == count,
                            onClick = { batchLimit = count }
                        )
                    }
                }

                Text(
                    if (isArabic) "حالة النشر" else "Publish Status",
                    color = MovaGreyText,
                    style = MaterialTheme.typography.labelSmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MovaPillChip(
                        label = if (isArabic) "منشور مباشرة" else "Published",
                        selected = batchStatus == "published",
                        onClick = { batchStatus = "published" }
                    )
                    MovaPillChip(
                        label = if (isArabic) "مسودة" else "Draft",
                        selected = batchStatus == "draft",
                        onClick = { batchStatus = "draft" }
                    )
                }

                MovaPrimaryButton(
                    text = if (state.isBatchImporting) {
                        if (isArabic) "جاري الاستيراد..." else "Importing..."
                    } else {
                        if (isArabic) "استيراد الدفعة الآن" else "Import Batch Now"
                    },
                    icon = Icons.Rounded.Download,
                    enabled = !state.isBatchImporting && !customYearInvalid,
                    onClick = {
                        vm.batchImportFromTmdb(
                            apiKeyOverride = draft.apiKey,
                            mediaType = batchType,
                            year = resolvedYear,
                            genreId = selectedGenreId,
                            limit = batchLimit,
                            status = batchStatus,
                            isArabic = isArabic
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "admin_tmdb_batch_import_button"
                )

                if (state.isBatchImporting) {
                    LinearProgressIndicator(
                        progress = { state.batchImportProgress },
                        color = MovaCrimson,
                        trackColor = MovaObsidian,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                state.batchImportSummary?.let { summary ->
                    val ok = state.batchImportSuccess == true
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (ok) MovaGreen.copy(alpha = 0.14f) else MovaCrimsonSoft)
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = if (ok) MovaGreen else MovaCrimson
                        )
                        Text(
                            text = summary,
                            color = if (ok) MovaGreen else MovaCrimson,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        item {
            AdminCard(title = if (isArabic) "اللغة والجودة والمناطق" else "Language, Images & Filtering") {
                Text(if (isArabic) "اللغة الافتراضية" else "Default Language", color = MovaGreyText, style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ar-SA", "en-US").forEach { lang ->
                        MovaPillChip(label = lang, selected = draft.defaultLanguage == lang, onClick = { draft = draft.copy(defaultLanguage = lang) })
                    }
                }

                Text(if (isArabic) "دقة البوستر" else "Poster Size", color = MovaGreyText, style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("w342", "w500", "original").forEach { size ->
                        MovaPillChip(label = size, selected = draft.posterSize == size, onClick = { draft = draft.copy(posterSize = size) })
                    }
                }

                Text(if (isArabic) "المناطق المفضلة" else "Preferred Regions", color = MovaGreyText, style = MaterialTheme.typography.labelSmall)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    regions.forEach { code ->
                        val active = code in draft.preferredRegions
                        MovaPillChip(label = code, selected = active, onClick = {
                            val next = if (active) draft.preferredRegions - code else draft.preferredRegions + code
                            draft = draft.copy(preferredRegions = next)
                        })
                    }
                }

                Text(
                    "${if (isArabic) "أقل تقييم مقبول" else "Minimum Rating"}: ${String.format(java.util.Locale.US, "%.1f", minRating)}",
                    color = MovaWhite,
                    style = MaterialTheme.typography.bodySmall
                )
                Slider(
                    value = minRating,
                    onValueChange = { minRating = it },
                    valueRange = 0f..9.5f,
                    colors = SliderDefaults.colors(thumbColor = MovaCrimson, activeTrackColor = MovaCrimson)
                )

                ToggleRow(if (isArabic) "اكتشاف اللغة تلقائياً" else "Auto-detect device language", draft.autoDetectLanguage) {
                    draft = draft.copy(autoDetectLanguage = it)
                }
                ToggleRow(if (isArabic) "تضمين محتوى البالغين" else "Include Adult Content", draft.includeAdult) {
                    draft = draft.copy(includeAdult = it)
                }
                ToggleRow(if (isArabic) "المزامنة التلقائية" else "Auto Sync Enabled", draft.autoSyncEnabled) {
                    draft = draft.copy(autoSyncEnabled = it)
                }
                ToggleRow(if (isArabic) "إظهار شارة TMDB" else "Show TMDB Attribution", draft.showAttribution) {
                    draft = draft.copy(showAttribution = it)
                }
            }
        }

        item {
            MovaPrimaryButton(
                text = if (isArabic) "حفظ إعدادات TMDB" else "Save TMDB Settings",
                icon = Icons.Rounded.CloudUpload,
                onClick = { vm.saveTmdbConfig(draft.copy(minRating = minRating.toDouble()), triggerSync = false) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun AdminLegalTab(
    vm: AdminViewModel,
    state: AdminUiState,
    isArabic: Boolean
) {
    var docId by remember { mutableStateOf("privacy_policy") }
    var langTab by remember { mutableStateOf(if (isArabic) "ar" else "en") }
    var previewMode by remember { mutableStateOf(false) }

    val activeDoc = state.legalDocs[docId]
        ?: if (docId == "privacy_policy") AdminDemoData.defaultPrivacyPolicy else AdminDemoData.defaultTerms

    var contentEn by remember(docId, activeDoc.version) { mutableStateOf(activeDoc.contentEn) }
    var contentAr by remember(docId, activeDoc.version) { mutableStateOf(activeDoc.contentAr) }
    var version by remember(docId, activeDoc.version) { mutableStateOf(activeDoc.version) }
    var isPublished by remember(docId, activeDoc.version) { mutableStateOf(activeDoc.isPublished) }
    var notifyUsers by remember(docId, activeDoc.version) { mutableStateOf(activeDoc.notifyUsers) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MovaPillChip(
                    label = if (isArabic) "سياسة الخصوصية" else "Privacy Policy",
                    selected = docId == "privacy_policy",
                    onClick = { docId = "privacy_policy" }
                )
                MovaPillChip(
                    label = if (isArabic) "شروط الاستخدام" else "Terms of Service",
                    selected = docId == "terms_of_service",
                    onClick = { docId = "terms_of_service" }
                )
            }
        }

        item {
            AdminCard(
                title = if (docId == "privacy_policy") "Privacy Policy" else "Terms of Service",
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MovaPillChip(label = "EN", selected = langTab == "en", onClick = { langTab = "en" })
                        MovaPillChip(label = "AR", selected = langTab == "ar", onClick = { langTab = "ar" })
                    }
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AdminInputField(
                        value = version,
                        onValueChange = { version = it },
                        placeholder = "v1.2",
                        modifier = Modifier.weight(1f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(start = 10.dp)) {
                        MovaPillChip(label = if (isArabic) "محرر" else "Edit", selected = !previewMode, onClick = { previewMode = false })
                        MovaPillChip(label = if (isArabic) "معاينة" else "Preview", selected = previewMode, onClick = { previewMode = true })
                    }
                }

                val currentText = if (langTab == "ar") contentAr else contentEn
                if (previewMode) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MovaObsidian)
                            .padding(14.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            currentText.lines().forEach { line ->
                                when {
                                    line.startsWith("# ") -> Text(
                                        line.removePrefix("# "),
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MovaCrimson
                                    )
                                    line.startsWith("## ") -> Text(
                                        line.removePrefix("## "),
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = MovaWhite
                                    )
                                    else -> Text(line, style = MaterialTheme.typography.bodySmall, color = MovaGreyText)
                                }
                            }
                        }
                    }
                } else {
                    AdminInputField(
                        value = currentText,
                        onValueChange = { updated ->
                            if (langTab == "ar") contentAr = updated else contentEn = updated
                        },
                        placeholder = if (langTab == "ar") "اكتب النص بصيغة Markdown..." else "Write Markdown content...",
                        singleLine = false,
                        modifier = Modifier.heightIn(min = 180.dp)
                    )
                }

                ToggleRow(if (isArabic) "نشر للمستخدمين" else "Published (Live)", isPublished) { isPublished = it }
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { notifyUsers = !notifyUsers },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = notifyUsers,
                        onCheckedChange = { notifyUsers = it },
                        colors = CheckboxDefaults.colors(checkedColor = MovaCrimson)
                    )
                    Text(
                        if (isArabic) "إشعار المستخدمين بالتحديث" else "Notify users on publish",
                        color = MovaWhite,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        item {
            MovaPrimaryButton(
                text = if (isArabic) "حفظ ونشر مباشر" else "Save & Publish Live",
                icon = Icons.Rounded.CloudUpload,
                onClick = {
                    vm.saveLegalDoc(
                        docId,
                        activeDoc.copy(
                            id = docId,
                            contentEn = contentEn,
                            contentAr = contentAr,
                            version = version,
                            isPublished = isPublished,
                            notifyUsers = notifyUsers
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "admin_save_legal_button"
            )
        }
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MovaObsidian)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = MovaWhite, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MovaWhite,
                checkedTrackColor = MovaCrimson,
                uncheckedTrackColor = MovaObsidian
            )
        )
    }
}
