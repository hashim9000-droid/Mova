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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.MovaScreen
import com.example.data.model.UserProfile
import com.example.i18n.AppLanguage
import com.example.i18n.LocalMovaStrings
import com.example.ui.components.MovaLogo
import com.example.ui.components.MovaOutlinedButton
import com.example.ui.components.StatusBadge
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonDark
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGold
import com.example.ui.theme.MovaGreen
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaObsidian
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaWhite

@Composable
fun ProfileScreen(
    profile: UserProfile,
    languageMode: String,
    activeLanguage: AppLanguage,
    onNavigate: (MovaScreen) -> Unit,
    onSetLanguageMode: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalMovaStrings.current
    var showLanguageModal by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MovaObsidian)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MovaLogo(iconSize = 24.dp, showWordmark = false)
                Text(
                    text = s.navProfile,
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MovaWhite
                )
            }
        }

        // User Avatar & Identity
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(MovaCrimsonSoft)
                        .border(2.dp, MovaCrimson, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = profile.name,
                        tint = MovaCrimson,
                        modifier = Modifier.size(44.dp)
                    )
                }
                Text(
                    text = profile.name,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MovaWhite
                )
                Text(
                    text = profile.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MovaGreyText
                )
                if (profile.isPremium) {
                    StatusBadge(
                        label = "${s.premiumMember} • ${profile.premiumPlan}",
                        containerColor = MovaGold.copy(alpha = 0.2f),
                        contentColor = MovaGold
                    )
                }
            }
        }

        // Join Premium Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(MovaSurface, MovaCrimsonDark.copy(alpha = 0.45f))
                        )
                    )
                    .border(1.5.dp, MovaCrimson, RoundedCornerShape(24.dp))
                    .clickable { onNavigate(MovaScreen.Premium) }
                    .padding(18.dp)
                    .testTag("join_premium_banner")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(MovaCrimson),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = MovaWhite,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (profile.isPremium) s.premiumMember else s.joinPremiumTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MovaCrimson
                        )
                        Text(
                            text = s.joinPremiumDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MovaWhite.copy(alpha = 0.85f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MovaCrimson
                    )
                }
            }
        }

        // Settings Group
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(MovaSurface)
                    .border(1.dp, MovaBorder, RoundedCornerShape(20.dp))
            ) {
                SettingsRow(
                    icon = Icons.Rounded.Language,
                    title = s.language,
                    subtitle = when (languageMode) {
                        "ar" -> "العربية (RTL)"
                        "en" -> "English (LTR)"
                        else -> "${s.autoDetect} • ${activeLanguage.code.uppercase()}"
                    },
                    onClick = { showLanguageModal = true },
                    testTag = "settings_language_row"
                )
                HorizontalDivider(color = MovaBorder, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRow(
                    icon = Icons.Rounded.Edit,
                    title = s.editProfile,
                    onClick = { onNavigate(MovaScreen.EditProfile) }
                )
                HorizontalDivider(color = MovaBorder, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRow(
                    icon = Icons.Rounded.FavoriteBorder,
                    title = s.interests,
                    onClick = { onNavigate(MovaScreen.Interests) }
                )
                HorizontalDivider(color = MovaBorder, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRow(
                    icon = Icons.Rounded.Notifications,
                    title = s.notificationSettings,
                    onClick = { onNavigate(MovaScreen.NotificationSettings) }
                )
                HorizontalDivider(color = MovaBorder, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRow(
                    icon = Icons.Rounded.Download,
                    title = s.downloadSettings,
                    onClick = { onNavigate(MovaScreen.DownloadSettings) }
                )
                HorizontalDivider(color = MovaBorder, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRow(
                    icon = Icons.Rounded.Security,
                    title = s.security,
                    onClick = { onNavigate(MovaScreen.SecuritySettings) }
                )
                HorizontalDivider(color = MovaBorder, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRow(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    title = s.helpCenter,
                    onClick = { onNavigate(MovaScreen.HelpCenter) }
                )
                HorizontalDivider(color = MovaBorder, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRow(
                    icon = Icons.Rounded.PrivacyTip,
                    title = s.privacyPolicy,
                    onClick = { onNavigate(MovaScreen.PrivacyPolicy) }
                )
                HorizontalDivider(color = MovaBorder, modifier = Modifier.padding(horizontal = 16.dp))
                SettingsRow(
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    title = if (profile.isSignedIn) s.signOut else s.signIn,
                    titleColor = MovaCrimson,
                    iconTint = MovaCrimson,
                    onClick = { onNavigate(MovaScreen.Auth) }
                )
            }
        }
    }

    if (showLanguageModal) {
        AlertDialog(
            onDismissRequest = { showLanguageModal = false },
            containerColor = MovaSurface,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = s.language,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MovaWhite
                )
            },
            text = {
                Column {
                    listOf(
                        "auto" to s.autoDetect,
                        "en" to "English (US) • LTR",
                        "ar" to "العربية (السعودية) • RTL"
                    ).forEach { (mode, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onSetLanguageMode(mode)
                                    showLanguageModal = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = languageMode == mode,
                                onClick = {
                                    onSetLanguageMode(mode)
                                    showLanguageModal = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = MovaCrimson)
                            )
                            Text(text = label, color = MovaWhite, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                MovaOutlinedButton(text = s.close, onClick = { showLanguageModal = false })
            }
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    titleColor: Color = MovaWhite,
    subtitleColor: Color = MovaGreyText,
    iconTint: Color = MovaWhite,
    onClick: () -> Unit,
    testTag: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = titleColor,
            modifier = Modifier.weight(1f)
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium,
                color = subtitleColor
            )
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MovaGreyText,
            modifier = Modifier.size(20.dp)
        )
    }
}
