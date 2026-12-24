package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.i18n.AppLanguage
import com.example.i18n.LocalMovaStrings
import com.example.i18n.MovaStrings

private val MovaDarkColorScheme = darkColorScheme(
    primary = MovaCrimson,
    onPrimary = MovaWhite,
    primaryContainer = MovaCrimsonSoft,
    onPrimaryContainer = MovaCrimson,
    secondary = MovaSurfaceElevated,
    onSecondary = MovaWhite,
    secondaryContainer = MovaSurface,
    onSecondaryContainer = MovaWhite,
    tertiary = MovaGold,
    onTertiary = MovaObsidian,
    background = MovaObsidian,
    onBackground = MovaWhite,
    surface = MovaSurface,
    onSurface = MovaWhite,
    surfaceVariant = MovaSurfaceElevated,
    onSurfaceVariant = MovaGreyText,
    outline = MovaBorderStrong,
    outlineVariant = MovaBorder,
    error = MovaCrimson,
    onError = MovaWhite
)

private val MovaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MovaTheme(
    language: AppLanguage = AppLanguage.EN,
    content: @Composable () -> Unit
) {
    val isArabic = language == AppLanguage.AR
    val layoutDirection = if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr
    val strings = if (isArabic) MovaStrings.Arabic else MovaStrings.English
    val typography = buildMovaTypography(isArabic = isArabic)

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalMovaStrings provides strings
    ) {
        MaterialTheme(
            colorScheme = MovaDarkColorScheme,
            typography = typography,
            shapes = MovaShapes,
            content = content
        )
    }
}
