package com.example.ui.player

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SubtitlesOff
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.model.Episode
import com.example.i18n.LocalMovaStrings
import com.example.ui.PlayerRequest
import com.example.ui.components.MovaArtwork
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaObsidian
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaSurfaceElevated
import com.example.ui.theme.MovaWhite
import kotlinx.coroutines.delay

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VideoPlayerOverlay(
    request: PlayerRequest,
    onClose: () -> Unit,
    onSelectEpisode: (Episode) -> Unit
) {
    val s = LocalMovaStrings.current
    val context = LocalContext.current
    val validYoutubeKey = remember(request.youtubeKey) {
        request.youtubeKey?.trim()?.takeIf { SAFE_YOUTUBE_KEY_REGEX.matches(it) }
    }
    val hasYoutube = validYoutubeKey != null
    var useYoutubeMode by remember(validYoutubeKey) { mutableStateOf(hasYoutube) }
    var isPlaying by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var subtitlesOn by remember { mutableStateOf(true) }
    var audioMuted by remember { mutableStateOf(false) }
    var showEpisodesDrawer by remember { mutableStateOf(false) }
    val speeds = listOf("0.75x", "1.0x", "1.25x", "1.5x", "2.0x")
    var speedIndex by remember { mutableIntStateOf(1) }

    val durationSec = (request.media.runtimeMinutes * 60).coerceAtLeast(180)
    var positionSec by remember(request.title) { mutableFloatStateOf(12f) }

    BackHandler {
        if (showEpisodesDrawer) showEpisodesDrawer = false else onClose()
    }

    LaunchedEffect(isPlaying, useYoutubeMode, request.title) {
        while (isPlaying && !useYoutubeMode) {
            delay(1000)
            val multiplier = when (speedIndex) {
                0 -> 0.75f
                2 -> 1.25f
                3 -> 1.5f
                4 -> 2f
                else -> 1f
            }
            positionSec = (positionSec + multiplier).coerceAtMost(durationSec.toFloat())
            if (positionSec >= durationSec) isPlaying = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (useYoutubeMode && validYoutubeKey != null) {
            val ytKey = validYoutubeKey
            val html = remember(ytKey) {
                """
                <!DOCTYPE html>
                <html>
                  <body style="margin:0;padding:0;background:#000;overflow:hidden;">
                    <iframe width="100%" height="100%"
                      style="position:absolute;top:0;left:0;width:100%;height:100%;border:0;"
                      src="https://www.youtube.com/embed/$ytKey?autoplay=1&rel=0&modestbranding=1&playsinline=1"
                      allow="autoplay; encrypted-media; picture-in-picture"
                      allowfullscreen>
                    </iframe>
                  </body>
                </html>
                """.trimIndent()
            }
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.allowFileAccess = false
                        settings.allowContentAccess = false
                        settings.mediaPlaybackRequiresUserGesture = false
                        webChromeClient = WebChromeClient()
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val uri = request?.url ?: return true
                                return !isAllowedYoutubeUri(uri)
                            }
                        }
                        loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
                    }
                },
                update = { view ->
                    if (view.tag != ytKey) {
                        view.tag = ytKey
                        view.loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
                    }
                },
                onRelease = { view ->
                    view.stopLoading()
                    view.destroy()
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 80.dp, bottom = 72.dp)
            )
        } else {
            // Custom Dark Cinema Player Canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { showControls = !showControls }
            ) {
                MovaArtwork(
                    url = request.media.backdropUrl ?: request.media.posterUrl,
                    localRes = request.media.localBackdropRes ?: request.media.localPosterRes,
                    contentDescription = request.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color(0xCC000000),
                                0.45f to Color(0x66000000),
                                1f to Color(0xE6000000)
                            )
                        )
                )
                if (subtitlesOn && !isLocked) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 148.dp, start = 24.dp, end = 24.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0x99000000))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (s.isArabic) "«كل إشارة في الظلام تخفي الحقيقة.»" else "\"Every signal in the dark hides the truth.\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MovaWhite
                        )
                    }
                }
            }
        }

        // Top Bar (always visible in YouTube mode or when controls visible)
        AnimatedVisibility(
            visible = useYoutubeMode || (showControls && !isLocked),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("player_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = s.back,
                            tint = MovaWhite
                        )
                    }
                    Text(
                        text = request.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MovaWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasYoutube) {
                        Surface(
                            shape = CircleShape,
                            color = MovaSurface.copy(alpha = 0.9f),
                            modifier = Modifier.clickable { useYoutubeMode = !useYoutubeMode }
                        ) {
                            Text(
                                text = if (useYoutubeMode) s.customPlayerMode else s.trailerPreviewMode,
                                style = MaterialTheme.typography.labelSmall,
                                color = MovaCrimson,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                        IconButton(onClick = {
                            val key = validYoutubeKey ?: return@IconButton
                            runCatching {
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.youtube.com/watch?v=$key")
                                )
                                context.startActivity(intent)
                            }
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = s.openOnYoutube,
                                tint = MovaWhite
                            )
                        }
                    }
                }
            }
        }

        // Center Controls for Custom Cinema Player
        AnimatedVisibility(
            visible = !useYoutubeMode && showControls && !isLocked,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(28.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { positionSec = (positionSec - 10f).coerceAtLeast(0f) },
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0x66000000))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay10,
                        contentDescription = "-10s",
                        tint = MovaWhite,
                        modifier = Modifier.size(32.dp)
                    )
                }

                IconButton(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MovaCrimson)
                        .testTag("player_play_pause_button")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = s.play,
                        tint = MovaWhite,
                        modifier = Modifier.size(42.dp)
                    )
                }

                IconButton(
                    onClick = { positionSec = (positionSec + 10f).coerceAtMost(durationSec.toFloat()) },
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0x66000000))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Forward10,
                        contentDescription = "+10s",
                        tint = MovaWhite,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
        }

        // Bottom Controls Bar
        AnimatedVisibility(
            visible = !useYoutubeMode && showControls && !isLocked,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatTime(positionSec.toInt()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MovaWhite
                    )
                    Slider(
                        value = positionSec,
                        onValueChange = { positionSec = it },
                        valueRange = 0f..durationSec.toFloat(),
                        colors = SliderDefaults.colors(
                            thumbColor = MovaCrimson,
                            activeTrackColor = MovaCrimson,
                            inactiveTrackColor = Color(0x55FFFFFF)
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = formatTime(durationSec),
                        style = MaterialTheme.typography.labelSmall,
                        color = MovaGreyText
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PlayerActionChip(
                        icon = Icons.Rounded.Speed,
                        label = speeds[speedIndex],
                        onClick = { speedIndex = (speedIndex + 1) % speeds.size }
                    )
                    PlayerActionChip(
                        icon = Icons.Rounded.Lock,
                        label = s.lockControls,
                        onClick = { isLocked = true }
                    )
                    PlayerActionChip(
                        icon = if (subtitlesOn) Icons.Rounded.ClosedCaption else Icons.Rounded.SubtitlesOff,
                        label = s.subtitles,
                        onClick = { subtitlesOn = !subtitlesOn }
                    )
                    PlayerActionChip(
                        icon = if (audioMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                        label = s.audio,
                        onClick = { audioMuted = !audioMuted }
                    )
                    if (request.episodes.isNotEmpty()) {
                        PlayerActionChip(
                            icon = Icons.Rounded.List,
                            label = s.episodesDrawer,
                            onClick = { showEpisodesDrawer = true }
                        )
                    }
                }
            }
        }

        // Lock Overlay Chip
        if (isLocked && !useYoutubeMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 28.dp)
                    .clip(CircleShape)
                    .background(MovaSurface.copy(alpha = 0.92f))
                    .border(1.dp, MovaCrimson, CircleShape)
                    .clickable { isLocked = false }
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LockOpen,
                        contentDescription = s.unlockControls,
                        tint = MovaCrimson
                    )
                    Text(
                        text = s.unlockControls,
                        style = MaterialTheme.typography.labelLarge,
                        color = MovaWhite
                    )
                }
            }
        }

        // Collapsible Episodes Drawer
        AnimatedVisibility(
            visible = showEpisodesDrawer,
            enter = slideInHorizontally { it },
            exit = slideOutHorizontally { it },
            modifier = Modifier.align(Alignment.CenterEnd)
        ) {
            Column(
                modifier = Modifier
                    .width(290.dp)
                    .fillMaxHeight()
                    .background(MovaObsidian.copy(alpha = 0.96f))
                    .border(1.dp, MovaBorder)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = s.episodes,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MovaWhite
                    )
                    Text(
                        text = s.close,
                        style = MaterialTheme.typography.labelLarge,
                        color = MovaCrimson,
                        modifier = Modifier.clickable { showEpisodesDrawer = false }
                    )
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(request.episodes, key = { it.id }) { ep ->
                        val active = ep.episodeNumber == request.activeEpisodeNumber
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) MovaCrimsonSoft else MovaSurface)
                                .border(1.dp, if (active) MovaCrimson else MovaBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    onSelectEpisode(ep)
                                    showEpisodesDrawer = false
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = if (active) MovaCrimson else MovaWhite
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ep.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) MovaCrimson else MovaWhite,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${ep.runtimeMinutes}m",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MovaGreyText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = MovaWhite,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MovaWhite
        )
    }
}

private fun formatTime(totalSeconds: Int): String {
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return if (h > 0) String.format(java.util.Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(java.util.Locale.US, "%02d:%02d", m, s)
}

private val SAFE_YOUTUBE_KEY_REGEX = Regex("^[A-Za-z0-9_-]{6,20}$")
private val ALLOWED_YOUTUBE_HOSTS = setOf("youtube.com", "www.youtube.com", "m.youtube.com", "youtu.be", "www.youtube-nocookie.com")

private fun isAllowedYoutubeUri(uri: Uri): Boolean {
    return uri.scheme.equals("https", ignoreCase = true) &&
        uri.host?.lowercase() in ALLOWED_YOUTUBE_HOSTS
}
