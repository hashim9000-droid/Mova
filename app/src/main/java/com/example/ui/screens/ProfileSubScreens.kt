package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.rememberCoroutineScope
import androidx.credentials.CredentialManager
import com.example.data.firebase.LegalDocRecord
import com.example.data.firebase.onGoogleSignInClicked
import com.example.data.firebase.signOutFromFirebase
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.example.data.mock.MockCatalog
import com.example.data.model.AppSettings
import com.example.data.model.UserProfile
import com.example.i18n.AppLanguage
import com.example.i18n.LocalMovaStrings
import com.example.ui.components.MovaLogo
import com.example.ui.components.MovaOutlinedButton
import com.example.ui.components.MovaPillChip
import com.example.ui.components.MovaPrimaryButton
import com.example.ui.components.MovaTopAppBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonDark
import com.example.ui.theme.MovaCrimsonHover
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaObsidian
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaWhite

@Composable
fun PremiumFlowScreen(
    onBack: () -> Unit,
    onSubscribed: (String, String) -> Unit
) {
    val s = LocalMovaStrings.current
    var step by remember { mutableIntStateOf(0) } // 0=plans, 1=payment, 2=card, 3=summary
    var isYearly by remember { mutableStateOf(true) }
    var paymentMethod by remember { mutableStateOf("Visa •••• 4242") }
    var cardNumber by remember { mutableStateOf("4532 8910 2234 4242") }
    var cardHolder by remember { mutableStateOf("Alex Mercer") }
    var expiry by remember { mutableStateOf("09/29") }
    var cvv by remember { mutableStateOf("842") }
    var showSuccess by remember { mutableStateOf(false) }

    BackHandler {
        if (step > 0) step-- else onBack()
    }

    val amount = if (isYearly) "$99.99" else "$9.99"
    val tax = if (isYearly) "$2.00" else "$0.50"
    val total = if (isYearly) "$101.99" else "$10.49"
    val planName = if (isYearly) s.yearlyPlan else s.monthlyPlan

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding()
    ) {
        MovaTopAppBar(
            title = when (step) {
                0 -> s.subscribePremium
                1 -> s.paymentMethod
                2 -> s.addNewCard
                else -> s.reviewSummary
            },
            onBack = { if (step > 0) step-- else onBack() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (step) {
                0 -> {
                    Text(
                        text = s.choosePlanDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MovaGreyText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    PlanCard(
                        price = "$9.99",
                        period = s.perMonth,
                        title = s.monthlyPlan,
                        badge = null,
                        selected = !isYearly,
                        onClick = { isYearly = false }
                    )
                    PlanCard(
                        price = "$99.99",
                        period = s.perYear,
                        title = s.yearlyPlan,
                        badge = s.bestValue,
                        selected = isYearly,
                        onClick = { isYearly = true }
                    )

                    MovaPrimaryButton(
                        text = s.continueBtn,
                        onClick = { step = 1 },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                1 -> {
                    listOf("PayPal", "Google Pay", "Apple Pay", "Visa •••• 4242").forEach { method ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(MovaSurface)
                                .border(1.dp, if (paymentMethod == method) MovaCrimson else MovaBorder, RoundedCornerShape(16.dp))
                                .clickable { paymentMethod = method }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = MovaCrimson)
                            Spacer(modifier = Modifier.size(12.dp))
                            Text(method, color = MovaWhite, modifier = Modifier.weight(1f))
                            RadioButton(
                                selected = paymentMethod == method,
                                onClick = { paymentMethod = method },
                                colors = RadioButtonDefaults.colors(selectedColor = MovaCrimson)
                            )
                        }
                    }

                    MovaOutlinedButton(
                        text = s.addNewCard,
                        accentColor = MovaCrimson,
                        borderColor = MovaCrimson,
                        onClick = { step = 2 },
                        modifier = Modifier.fillMaxWidth()
                    )
                    MovaPrimaryButton(
                        text = s.continueBtn,
                        onClick = { step = 3 },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                2 -> {
                    // Live Crimson Credit Card Preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(190.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                Brush.linearGradient(listOf(MovaCrimson, MovaCrimsonHover, MovaCrimsonDark))
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Mova", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold), color = MovaWhite)
                                Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = MovaWhite)
                            }
                            Text(
                                text = cardNumber.ifBlank { "•••• •••• •••• ••••" },
                                style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 2.sp),
                                color = MovaWhite
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(cardHolder.uppercase(), style = MaterialTheme.typography.labelLarge, color = MovaWhite)
                                Text(expiry, style = MaterialTheme.typography.labelLarge, color = MovaWhite)
                            }
                        }
                    }

                    MovaField(s.cardHolder, cardHolder) { cardHolder = it }
                    MovaField(s.cardNumber, cardNumber) { cardNumber = it }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MovaField(s.expiryDate, expiry, Modifier.weight(1f)) { expiry = it }
                        MovaField(s.cvv, cvv, Modifier.weight(1f)) { cvv = it }
                    }
                    MovaPrimaryButton(
                        text = s.continueBtn,
                        onClick = {
                            val last4 = cardNumber.filter { it.isDigit() }.takeLast(4).ifBlank { "4242" }
                            paymentMethod = "Card •••• $last4"
                            step = 3
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(MovaSurface)
                            .border(1.dp, MovaBorder, RoundedCornerShape(20.dp))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SummaryLine(s.amount, amount)
                        SummaryLine(s.tax, tax)
                        HorizontalDivider(color = MovaBorder)
                        SummaryLine(s.total, total, bold = true)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MovaSurface)
                            .border(1.dp, MovaBorder, RoundedCornerShape(16.dp))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(s.paymentMethod, color = MovaGreyText)
                        Text(paymentMethod, color = MovaWhite, fontWeight = FontWeight.Bold)
                    }
                    MovaPrimaryButton(
                        text = s.confirmPayment,
                        onClick = {
                            val last4 = paymentMethod.filter { it.isDigit() }.takeLast(4).ifBlank { "4242" }
                            onSubscribed(planName, last4)
                            showSuccess = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (showSuccess) {
        AlertDialog(
            onDismissRequest = {
                showSuccess = false
                onBack()
            },
            containerColor = MovaSurface,
            shape = RoundedCornerShape(28.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MovaCrimsonSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = MovaCrimson, modifier = Modifier.size(34.dp))
                }
            },
            title = {
                Text(s.paymentSuccessTitle, color = MovaCrimson, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            },
            text = {
                Text(s.paymentSuccessDesc, color = MovaGreyText, textAlign = TextAlign.Center)
            },
            confirmButton = {
                MovaPrimaryButton(
                    text = s.ok,
                    onClick = {
                        showSuccess = false
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        )
    }
}

@Composable
private fun PlanCard(
    price: String,
    period: String,
    title: String,
    badge: String?,
    selected: Boolean,
    onClick: () -> Unit
) {
    val s = LocalMovaStrings.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MovaSurface)
            .border(if (selected) 2.dp else 1.dp, if (selected) MovaCrimson else MovaBorder, RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(price, style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold), color = MovaWhite)
                Text(period, style = MaterialTheme.typography.bodyMedium, color = MovaGreyText)
            }
            if (badge != null) {
                StatusBadge(badge, MovaCrimson, MovaWhite)
            } else {
                StatusBadge(title, MovaCrimsonSoft, MovaCrimson)
            }
        }
        HorizontalDivider(color = MovaBorder)
        listOf(s.featureAdFree, s.feature4k, s.featureOffline).forEach { feat ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MovaCrimson, modifier = Modifier.size(18.dp))
                Text(feat, style = MaterialTheme.typography.bodySmall, color = MovaWhite)
            }
        }
    }
}

@Composable
private fun SummaryLine(label: String, value: String, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = if (bold) MovaWhite else MovaGreyText, fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal)
        Text(value, color = if (bold) MovaCrimson else MovaWhite, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AuthScreen(
    profile: UserProfile,
    onSignedIn: (UserProfile) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalMovaStrings.current
    val context = LocalContext.current
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val scope = rememberCoroutineScope()
    val firebaseUser = Firebase.auth.currentUser
    var authError by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MovaTopAppBar(title = "", onBack = onBack)
        MovaLogo(iconSize = 52.dp, showWordmark = true)
        Text(
            text = if (firebaseUser != null) (if (s.isArabic) "الحساب متصل بـ Firebase" else "Connected Account") else s.welcomeTitle,
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = MovaWhite,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (firebaseUser != null) {
                firebaseUser.email.orEmpty().ifBlank { firebaseUser.displayName.orEmpty() }
            } else {
                if (s.isArabic) "سجّل الدخول بحساب Google لمزامنة إعدادات TMDB وAdMob والسياسات مباشرة عبر Firebase."
                else "Sign in with Google to sync live TMDB, AdMob, and policy updates from Firebase."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MovaGreyText,
            textAlign = TextAlign.Center
        )

        authError?.let { err ->
            Text(
                text = err,
                style = MaterialTheme.typography.bodySmall,
                color = MovaCrimson,
                textAlign = TextAlign.Center
            )
        }

        if (firebaseUser == null) {
            MovaPrimaryButton(
                text = s.continueWithGoogle,
                enabled = !isBusy,
                onClick = {
                    authError = null
                    isBusy = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isBusy = false
                            val user = Firebase.auth.currentUser
                            onSignedIn(
                                profile.copy(
                                    name = user?.displayName?.takeIf { it.isNotBlank() } ?: profile.name,
                                    email = user?.email?.takeIf { it.isNotBlank() } ?: profile.email,
                                    isSignedIn = true
                                )
                            )
                            onBack()
                        },
                        onAuthError = { msg ->
                            isBusy = false
                            authError = msg
                        },
                        onAuthCancelled = {
                            isBusy = false
                        },
                        scope = scope
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "auth_google_signin_button"
            )
        } else {
            MovaOutlinedButton(
                text = s.signOut,
                accentColor = MovaCrimson,
                borderColor = MovaCrimson,
                onClick = {
                    isBusy = true
                    signOutFromFirebase(credentialManager, scope) {
                        isBusy = false
                        onSignedIn(profile.copy(isSignedIn = false))
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "auth_signout_button"
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterestsScreen(
    selected: Set<String>,
    onSave: (Set<String>) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalMovaStrings.current
    var draft by remember(selected) { mutableStateOf(selected) }
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding()
    ) {
        MovaTopAppBar(title = s.chooseInterests, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(s.chooseInterestsDesc, color = MovaGreyText)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MockCatalog.genres.forEach { genre ->
                    val label = if (s.isArabic) genre.nameAr else genre.nameEn
                    MovaPillChip(
                        label = label,
                        selected = genre.nameEn in draft,
                        onClick = {
                            draft = if (genre.nameEn in draft) draft - genre.nameEn else draft + genre.nameEn
                        }
                    )
                }
            }
        }
        MovaPrimaryButton(
            text = s.save,
            onClick = {
                onSave(draft)
                onBack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

@Composable
fun EditProfileScreen(
    profile: UserProfile,
    onSave: (UserProfile) -> Unit,
    onBack: () -> Unit
) {
    val s = LocalMovaStrings.current
    var name by remember(profile) { mutableStateOf(profile.name) }
    var email by remember(profile) { mutableStateOf(profile.email) }
    var phone by remember(profile) { mutableStateOf(profile.phone) }
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding()
    ) {
        MovaTopAppBar(title = s.editProfile, onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MovaField(s.fullName, name) { name = it }
            MovaField(s.email, email) { email = it }
            MovaField("+1 555 ...", phone) { phone = it }
        }
        MovaPrimaryButton(
            text = s.save,
            onClick = {
                onSave(profile.copy(name = name, email = email, phone = phone))
                onBack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )
    }
}

@Composable
fun SettingsToggleScreen(
    title: String,
    items: List<Triple<String, Boolean, (Boolean) -> Unit>>,
    onBack: () -> Unit,
    footer: (@Composable () -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding()
    ) {
        MovaTopAppBar(title = title, onBack = onBack)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items.forEach { (label, checked, onChanged) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MovaSurface)
                        .border(1.dp, MovaBorder, RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label, color = MovaWhite, modifier = Modifier.weight(1f))
                    Switch(
                        checked = checked,
                        onCheckedChange = onChanged,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MovaWhite,
                            checkedTrackColor = MovaCrimson,
                            uncheckedTrackColor = MovaObsidian
                        )
                    )
                }
            }
            footer?.invoke()
        }
    }
}

@Composable
fun HelpCenterScreen(
    activeLanguage: AppLanguage,
    onBack: () -> Unit
) {
    val s = LocalMovaStrings.current
    var search by remember { mutableStateOf("") }
    var expandedIndex by remember { mutableIntStateOf(0) }
    val faqs = remember(activeLanguage, search) {
        MockCatalog.faqs(activeLanguage).filter {
            search.isBlank() || it.first.contains(search, true) || it.second.contains(search, true)
        }
    }
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding()
    ) {
        MovaTopAppBar(title = s.helpCenter, onBack = onBack)
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text(s.searchFaq, color = MovaGreyText) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MovaGreyText) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MovaSurface,
                unfocusedContainerColor = MovaSurface,
                focusedBorderColor = MovaCrimson,
                unfocusedBorderColor = MovaBorder,
                focusedTextColor = MovaWhite,
                unfocusedTextColor = MovaWhite
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(faqs.indices.toList()) { idx ->
                val (q, a) = faqs[idx]
                val open = expandedIndex == idx
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MovaSurface)
                        .border(1.dp, if (open) MovaCrimson else MovaBorder, RoundedCornerShape(16.dp))
                        .animateContentSize()
                        .clickable { expandedIndex = if (open) -1 else idx }
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(q, color = MovaWhite, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        Icon(
                            if (open) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = MovaCrimson
                        )
                    }
                    if (open) {
                        HorizontalDivider(color = MovaBorder)
                        Text(a, color = MovaGreyText, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun PrivacyPolicyScreen(
    liveDoc: LegalDocRecord? = null,
    onBack: () -> Unit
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
            title = if (liveDoc != null) "${s.privacyPolicy} (${liveDoc.version})" else s.privacyPolicy,
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val remoteBody = if (s.isArabic) liveDoc?.contentAr else liveDoc?.contentEn
            if (!remoteBody.isNullOrBlank()) {
                remoteBody.lines().forEach { line ->
                    when {
                        line.startsWith("# ") -> Text(
                            line.removePrefix("# "),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MovaCrimson
                        )
                        line.startsWith("## ") -> Text(
                            line.removePrefix("## "),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MovaWhite
                        )
                        else -> Text(line, style = MaterialTheme.typography.bodyMedium, color = MovaGreyText)
                    }
                }
            } else {
                val heading = if (s.isArabic) "١. البيانات المخزنة محلياً" else "1. Local Device Storage"
                val body1 = if (s.isArabic) {
                    "يتم حفظ قائمتك، تنزيلاتك، تفضيلات اللغة، مفتاح TMDB API، التقييمات، والتعليقات محلياً على جهازك فقط."
                } else {
                    "Your My List, Downloads, language override, TMDB API key, custom ratings, and comments are stored strictly locally on your device using Android DataStore."
                }
                val heading2 = if (s.isArabic) "٢. اتصال TMDB API" else "2. TMDB API Connection"
                val body2 = if (s.isArabic) {
                    "عند إدخال مفتاح TMDB الخاص بك، يتصل التطبيق مباشرة بخوادم TMDB الرسمية لجلب بيانات الأفلام والمسلسلات والصور."
                } else {
                    "When you supply a personal TMDB v3 API key, Mova connects directly to api.themoviedb.org to fetch movie metadata, trailers, cast, and images."
                }
                Text(heading, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MovaWhite)
                Text(body1, style = MaterialTheme.typography.bodyMedium, color = MovaGreyText)
                Text(heading2, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MovaWhite)
                Text(body2, style = MaterialTheme.typography.bodyMedium, color = MovaGreyText)
            }
        }
    }
}

@Composable
private fun MovaField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = MovaGreyText) },
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MovaSurface,
            unfocusedContainerColor = MovaSurface,
            focusedBorderColor = MovaCrimson,
            unfocusedBorderColor = MovaBorder,
            focusedTextColor = MovaWhite,
            unfocusedTextColor = MovaWhite,
            cursorColor = MovaCrimson
        ),
        modifier = modifier.fillMaxWidth()
    )
}
