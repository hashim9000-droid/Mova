package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.mock.MockCatalog
import com.example.data.model.DownloadProgress
import com.example.i18n.LocalMovaStrings
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaSurfaceElevated
import com.example.ui.theme.MovaWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiveRatingSheet(
    averageRating: Double,
    voteCount: Int,
    initialStars: Int,
    onSubmit: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalMovaStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedStars by remember { mutableIntStateOf(initialStars.coerceIn(0, 5)) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MovaSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = s.giveRating,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MovaWhite
            )
            HorizontalDivider(color = MovaBorder)

            // Rating Summary + 5-star breakdown bars
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = String.format(java.util.Locale.US, "%.1f", averageRating),
                        style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                        color = MovaWhite
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(5) { idx ->
                            Icon(
                                imageVector = if (idx < (averageRating / 2).toInt()) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = null,
                                tint = MovaCrimson,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$voteCount",
                        style = MaterialTheme.typography.bodySmall,
                        color = MovaGreyText
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val ratios = listOf(0.72f, 0.45f, 0.22f, 0.10f, 0.05f)
                    ratios.forEachIndexed { idx, ratio ->
                        val starNum = 5 - idx
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$starNum",
                                style = MaterialTheme.typography.labelSmall,
                                color = MovaWhite,
                                modifier = Modifier.width(12.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(MovaSurfaceElevated)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(ratio)
                                        .fillMaxHeight()
                                        .clip(CircleShape)
                                        .background(MovaCrimson)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MovaBorder)

            // Interactive star picker
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..5) {
                    IconButton(onClick = { selectedStars = i }) {
                        Icon(
                            imageVector = if (i <= selectedStars) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "$i",
                            tint = if (i <= selectedStars) MovaCrimson else MovaGreyText,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MovaOutlinedButton(
                    text = s.cancel,
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )
                MovaPrimaryButton(
                    text = s.submitRating,
                    enabled = selectedStars > 0,
                    onClick = {
                        onSubmit(selectedStars)
                        onDismiss()
                    },
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareBottomSheet(
    title: String,
    shareUrl: String,
    onShared: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalMovaStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MovaSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = s.sendTo,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MovaWhite,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider(color = MovaBorder)
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MovaGreyText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MockCatalog.shareContacts(s.isArabic.let { if (it) com.example.i18n.AppLanguage.AR else com.example.i18n.AppLanguage.EN })
                    .forEach { (display, target) ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onShared("${s.share}: $target")
                                    onDismiss()
                                }
                                .padding(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(MovaCrimsonSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = display,
                                    tint = MovaCrimson,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = display,
                                style = MaterialTheme.typography.labelSmall,
                                color = MovaWhite
                            )
                        }
                    }
            }

            MovaPrimaryButton(
                text = s.copyLink,
                icon = Icons.Rounded.ContentCopy,
                onClick = {
                    clipboard.setText(AnnotatedString(shareUrl))
                    onShared(s.linkCopied)
                    onDismiss()
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun DownloadProgressDialog(
    progress: DownloadProgress,
    onHide: () -> Unit
) {
    val s = LocalMovaStrings.current
    val pct = (progress.progress * 100).toInt()
    AlertDialog(
        onDismissRequest = onHide,
        containerColor = MovaSurface,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Icon(
                imageVector = Icons.Rounded.Download,
                contentDescription = null,
                tint = MovaCrimson,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = s.download,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MovaCrimson,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = s.preparingDownload,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MovaGreyText,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${progress.downloadedMb} / ${progress.totalMb} MB",
                        style = MaterialTheme.typography.labelMedium,
                        color = MovaWhite
                    )
                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MovaCrimson
                    )
                }
                LinearProgressIndicator(
                    progress = { progress.progress },
                    color = MovaCrimson,
                    trackColor = MovaSurfaceElevated,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                )
            }
        },
        confirmButton = {
            MovaOutlinedButton(text = s.hide, onClick = onHide, modifier = Modifier.fillMaxWidth())
        }
    )
}

@Composable
fun DeleteConfirmDialog(
    itemTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalMovaStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MovaSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = s.deleteConfirmTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MovaCrimson
            )
        },
        text = {
            Text(
                text = "${s.deleteConfirmDesc}\n\n\"$itemTitle\"",
                style = MaterialTheme.typography.bodyMedium,
                color = MovaGreyText
            )
        },
        confirmButton = {
            MovaPrimaryButton(text = s.delete, onClick = {
                onConfirm()
                onDismiss()
            })
        },
        dismissButton = {
            MovaOutlinedButton(text = s.cancel, onClick = onDismiss)
        }
    )
}
