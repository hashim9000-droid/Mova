package com.example.ui.admin

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOutFromFirebase
import com.example.i18n.AppLanguage
import com.example.ui.components.MovaLogo
import com.example.ui.components.MovaOutlinedButton
import com.example.ui.components.MovaPrimaryButton
import com.example.ui.theme.MovaBlue
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonDark
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGold
import com.example.ui.theme.MovaGreen
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaObsidian
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaSurfaceElevated
import com.example.ui.theme.MovaWhite

@Composable
fun MovaAdminScreen(
    vm: AdminViewModel,
    activeLanguage: AppLanguage,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()
    val isArabic = activeLanguage.code == "ar"

    BackHandler(onBack = onBack)

    LaunchedEffect(Unit) {
        vm.refreshAuthState()
    }

    val hasAccess = state.isVerifiedAdmin || state.isDemoMode
    if (!hasAccess) {
        AdminLoginScreen(
            isArabic = isArabic,
            isCheckingAuth = state.isCheckingAuth,
            authError = state.authError,
            onSignInGoogle = {
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = { vm.refreshAuthState() },
                    onAuthError = { vm.onAuthError(it) },
                    scope = scope
                )
            },
            onEnterDemo = vm::enterDemoMode,
            onToggleLanguage = onToggleLanguage,
            onBack = onBack
        )
        return
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding()
    ) {
        val isWide = maxWidth >= 700.dp

        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky Admin Header
            AdminTopBar(
                state = state,
                isArabic = isArabic,
                onBack = onBack,
                onToggleLanguage = onToggleLanguage,
                onSignOut = {
                    if (state.isDemoMode && !state.isVerifiedAdmin) {
                        vm.exitDemoMode()
                    } else {
                        signOutFromFirebase(credentialManager, scope) { vm.onSignedOut() }
                    }
                }
            )

            HorizontalDivider(color = MovaBorder)

            Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (isWide) {
                    AdminSidebar(
                        selectedTab = state.selectedTab,
                        isArabic = isArabic,
                        onSelectTab = vm::selectTab
                    )
                }

                Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    if (!isWide) {
                        AdminCompactTabStrip(
                            selectedTab = state.selectedTab,
                            isArabic = isArabic,
                            onSelectTab = vm::selectTab
                        )
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        when (state.selectedTab) {
                            AdminTab.DASHBOARD -> AdminDashboardTab(
                                state = state,
                                isArabic = isArabic,
                                onQuickAction = vm::selectTab
                            )
                            AdminTab.CONTENT -> AdminContentTab(
                                vm = vm,
                                state = state,
                                isArabic = isArabic
                            )
                            AdminTab.ADMOB -> AdminAdmobTab(
                                vm = vm,
                                state = state,
                                isArabic = isArabic
                            )
                            AdminTab.TMDB -> AdminTmdbTab(
                                vm = vm,
                                state = state,
                                isArabic = isArabic
                            )
                            AdminTab.LEGAL -> AdminLegalTab(
                                vm = vm,
                                state = state,
                                isArabic = isArabic
                            )
                            AdminTab.USERS -> AdminUsersTab(
                                vm = vm,
                                state = state,
                                isArabic = isArabic
                            )
                            AdminTab.SECURITY -> AdminSecurityTab(
                                isArabic = isArabic,
                                onCopied = { vm.showBanner(if (isArabic) "تم النسخ" else "Copied to clipboard") }
                            )
                        }

                        androidx.compose.animation.AnimatedVisibility(
                            visible = state.statusBanner != null,
                            enter = fadeIn(),
                            exit = fadeOut(),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(16.dp)
                        ) {
                            state.statusBanner?.let { msg ->
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(MovaSurfaceElevated)
                                        .border(1.dp, MovaCrimson, CircleShape)
                                        .padding(horizontal = 20.dp, vertical = 10.dp)
                                ) {
                                    Text(msg, color = MovaWhite, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminLoginScreen(
    isArabic: Boolean,
    isCheckingAuth: Boolean,
    authError: String?,
    onSignInGoogle: () -> Unit,
    onEnterDemo: () -> Unit,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(MovaCrimsonDark.copy(alpha = 0.35f), MovaObsidian, MovaObsidian)
                )
            )
            .statusBarsPadding()
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("admin_login_back")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MovaWhite)
            }
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MovaSurface)
                    .border(1.dp, MovaBorder, CircleShape)
                    .clickable(onClick = onToggleLanguage)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Language, contentDescription = null, tint = MovaWhite, modifier = Modifier.size(16.dp))
                Text(if (isArabic) "EN" else "AR", color = MovaWhite, style = MaterialTheme.typography.labelMedium)
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .verticalScroll(rememberScrollState())
                .clip(RoundedCornerShape(28.dp))
                .background(MovaSurface.copy(alpha = 0.92f))
                .border(1.dp, MovaBorder, RoundedCornerShape(28.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MovaLogo(iconSize = 48.dp, showWordmark = false)
            Text(
                text = if (isArabic) "لوحة تحكم موفا" else "Mova Admin Console",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MovaWhite,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (isArabic) {
                    "إدارة المحتوى وإعلانات AdMob وإعدادات TMDB والسياسات بمزامنة فورية عبر Firebase."
                } else {
                    "Manage catalog, AdMob units, TMDB sync, and legal docs in real time via Firebase Firestore."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MovaGreyText,
                textAlign = TextAlign.Center
            )

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MovaGreen.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PulsingLiveDot(color = MovaGreen)
                Text(
                    text = if (isArabic) "Firebase متصل ومجهز" else "Firebase Ready • Firestore",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MovaGreen
                )
            }

            if (!authError.isNullOrBlank()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MovaCrimsonSoft)
                        .border(1.dp, MovaCrimson, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = MovaCrimson)
                    Text(authError, color = MovaWhite, style = MaterialTheme.typography.bodySmall)
                }
            }

            if (isCheckingAuth) {
                CircularProgressIndicator(color = MovaCrimson, modifier = Modifier.size(32.dp))
            } else {
                MovaPrimaryButton(
                    text = if (isArabic) "تسجيل الدخول بحساب Google" else "Sign in with Google",
                    icon = Icons.Rounded.AdminPanelSettings,
                    onClick = onSignInGoogle,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "admin_google_signin_button"
                )
                MovaOutlinedButton(
                    text = if (isArabic) "معاينة في الوضع التجريبي" else "Preview in Demo Mode",
                    icon = Icons.Rounded.Visibility,
                    onClick = onEnterDemo,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "admin_demo_mode_button"
                )
            }
        }
    }
}

@Composable
private fun AdminTopBar(
    state: AdminUiState,
    isArabic: Boolean,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onSignOut: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MovaSurface)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = MovaWhite)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (isArabic) "إدارة موفا" else "Mova Admin",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MovaWhite,
                maxLines = 1
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (state.isFirebaseConnected) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = if (state.isFirebaseConnected) MovaGreen else MovaGold,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = when {
                        state.isFirebaseConnected -> if (isArabic) "متصل • متزامن" else "Connected • Synced"
                        state.isDemoMode -> if (isArabic) "الوضع التجريبي" else "Demo Mode"
                        else -> if (isArabic) "غير متصل" else "Offline"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (state.isFirebaseConnected) MovaGreen else MovaGold
                )
            }
        }

        IconButton(onClick = onToggleLanguage, modifier = Modifier.testTag("admin_lang_toggle")) {
            Icon(Icons.Rounded.Language, contentDescription = "Language", tint = MovaWhite)
        }
        IconButton(onClick = onSignOut, modifier = Modifier.testTag("admin_signout_button")) {
            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = "Sign Out", tint = MovaCrimson)
        }
    }
}

private fun AdminTab.icon(): ImageVector = when (this) {
    AdminTab.DASHBOARD -> Icons.Rounded.Dashboard
    AdminTab.CONTENT -> Icons.Rounded.Movie
    AdminTab.ADMOB -> Icons.Rounded.Campaign
    AdminTab.TMDB -> Icons.Rounded.Sync
    AdminTab.LEGAL -> Icons.Rounded.Description
    AdminTab.USERS -> Icons.Rounded.Group
    AdminTab.SECURITY -> Icons.Rounded.Security
}

@Composable
private fun AdminCompactTabStrip(
    selectedTab: AdminTab,
    isArabic: Boolean,
    onSelectTab: (AdminTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MovaSurface)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AdminTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (selected) MovaCrimson else MovaObsidian)
                    .border(1.dp, if (selected) MovaCrimson else MovaBorder, CircleShape)
                    .clickable { onSelectTab(tab) }
                    .padding(horizontal = 14.dp, vertical = 10.dp)
                    .testTag("admin_tab_${tab.name.lowercase()}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(tab.icon(), contentDescription = null, tint = MovaWhite, modifier = Modifier.size(16.dp))
                Text(
                    text = if (isArabic) tab.labelAr else tab.labelEn,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MovaWhite
                )
            }
        }
    }
}

@Composable
private fun AdminSidebar(
    selectedTab: AdminTab,
    isArabic: Boolean,
    onSelectTab: (AdminTab) -> Unit
) {
    Column(
        modifier = Modifier
            .width(210.dp)
            .fillMaxHeight()
            .background(MovaSurface)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AdminTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) MovaCrimsonSoft else Color.Transparent)
                    .border(1.dp, if (selected) MovaCrimson else Color.Transparent, RoundedCornerShape(14.dp))
                    .clickable { onSelectTab(tab) }
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    tab.icon(),
                    contentDescription = null,
                    tint = if (selected) MovaCrimson else MovaGreyText,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isArabic) tab.labelAr else tab.labelEn,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) MovaWhite else MovaGreyText
                )
            }
        }
    }
}

@Composable
private fun AdminDashboardTab(
    state: AdminUiState,
    isArabic: Boolean,
    onQuickAction: (AdminTab) -> Unit
) {
    var selectedDeviceKey by remember { mutableStateOf<String?>(null) }
    var sortCountryDesc by remember { mutableStateOf(true) }

    val moviesCount = state.contents.count { it.type == "movie" }
    val tvCount = state.contents.count { it.type == "tv" }
    val featuredCount = state.contents.count { it.isFeatured }
    val browsingCount = (state.liveOnlineCount - state.watchingNowCount).coerceAtLeast(0)

    val sortedCountries = remember(state.countryStats, sortCountryDesc) {
        if (sortCountryDesc) state.countryStats.sortedByDescending { it.userCount }
        else state.countryStats.sortedBy { it.userCount }
    }

    val deviceSlices = remember(isArabic) {
        listOf(
            DonutSlice("android_phone", if (isArabic) "هاتف أندرويد" else "Android Phone", 8420, MovaCrimson),
            DonutSlice("ios", "iOS", 4120, MovaBlue),
            DonutSlice("android_tablet", if (isArabic) "تابلت" else "Tablet", 2430, MovaGreen),
            DonutSlice("web", if (isArabic) "ويب" else "Web", 1800, MovaGold)
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // KPI Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(
                        title = if (isArabic) "متصلون الآن" else "Online Now",
                        value = "${state.liveOnlineCount}",
                        subtitle = if (isArabic) "${state.watchingNowCount} يشاهد • $browsingCount يتصفح"
                        else "${state.watchingNowCount} watching • $browsingCount browsing",
                        accent = MovaGreen,
                        showPulse = true,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = if (isArabic) "إجمالي المستخدمين" else "Total Users",
                        value = "${state.totalUsersCount}",
                        subtitle = "+${state.userGrowthPercent}%",
                        accent = MovaCrimson,
                        sparkline = state.userGrowthSparkline,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    KpiCard(
                        title = if (isArabic) "النشطون شهرياً" else "Monthly Active",
                        value = "${state.mauCount}",
                        subtitle = if (isArabic) "تفاعل ${state.engagementPercent}%" else "${state.engagementPercent}% engagement",
                        accent = MovaBlue,
                        modifier = Modifier.weight(1f)
                    )
                    KpiCard(
                        title = if (isArabic) "مكتبة المحتوى" else "Content Library",
                        value = "${state.contents.size}",
                        subtitle = if (isArabic) "$moviesCount فيلم • $tvCount مسلسل • $featuredCount مميز"
                        else "$moviesCount movies • $tvCount TV • $featuredCount feat",
                        accent = MovaGold,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Actions
        item {
            AdminCard(title = if (isArabic) "إجراءات سريعة" else "Quick Actions") {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionChip(if (isArabic) "إضافة عمل" else "Add Movie", Icons.Rounded.Add) { onQuickAction(AdminTab.CONTENT) }
                    QuickActionChip(if (isArabic) "مزامنة TMDB" else "Sync TMDB", Icons.Rounded.Sync) { onQuickAction(AdminTab.TMDB) }
                    QuickActionChip(if (isArabic) "تحديث AdMob" else "Update AdMob", Icons.Rounded.Campaign) { onQuickAction(AdminTab.ADMOB) }
                    QuickActionChip(if (isArabic) "تعديل السياسات" else "Edit Privacy", Icons.Rounded.Description) { onQuickAction(AdminTab.LEGAL) }
                }
            }
        }

        // Device Donut Chart
        item {
            AdminCard(title = if (isArabic) "توزيع الأجهزة" else "Device Breakdown") {
                DeviceDonutChart(
                    slices = deviceSlices,
                    selectedKey = selectedDeviceKey,
                    onSelect = { selectedDeviceKey = it }
                )
            }
        }

        // Country Breakdown
        item {
            AdminCard(
                title = if (isArabic) "المستخدمون حسب الدولة" else "Users by Country",
                trailing = {
                    Text(
                        text = if (sortCountryDesc) (if (isArabic) "الأعلى ↓" else "High ↓") else (if (isArabic) "الأقل ↑" else "Low ↑"),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MovaCrimson,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MovaCrimsonSoft)
                            .clickable { sortCountryDesc = !sortCountryDesc }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            ) {
                CountryBarChart(stats = sortedCountries, isArabic = isArabic)
            }
        }

        // Recent Activity Feed
        item {
            AdminCard(title = if (isArabic) "آخر النشاطات" else "Recent Activity") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.activityLogs.take(6).forEach { log ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MovaObsidian)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MovaCrimson)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(log.action, color = MovaWhite, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold))
                                Text(log.detail, color = MovaGreyText, style = MaterialTheme.typography.labelSmall)
                            }
                            Text(
                                log.category.uppercase(),
                                color = MovaGreyText,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminCard(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MovaSurface)
            .border(1.dp, MovaBorder, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MovaWhite
            )
            trailing?.invoke()
        }
        content()
    }
}

@Composable
private fun KpiCard(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    showPulse: Boolean = false,
    sparkline: List<Float>? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MovaSurface)
            .border(1.dp, MovaBorder, RoundedCornerShape(20.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (showPulse) PulsingLiveDot(color = accent)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MovaGreyText, maxLines = 1)
        }
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = MovaWhite
        )
        Text(subtitle, style = MaterialTheme.typography.labelSmall, color = accent, maxLines = 2)
        if (!sparkline.isNullOrEmpty()) {
            SparklineChart(
                points = sparkline,
                lineColor = accent,
                modifier = Modifier.fillMaxWidth().height(34.dp)
            )
        }
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(MovaCrimsonSoft)
            .border(1.dp, MovaCrimson, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MovaCrimson, modifier = Modifier.size(16.dp))
        Text(label, color = MovaWhite, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
    }
}
