package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.MediaItem
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaSurface
import com.example.ui.theme.MovaSurfaceElevated
import com.example.ui.theme.MovaWhite

@Composable
fun MovaArtwork(
    url: String?,
    localRes: Int?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val fallbackRes = localRes ?: R.drawable.img_poster_cyber_1798111300543
    val model: Any = if (!url.isNullOrBlank()) url else fallbackRes
    val previewPainter = if (LocalInspectionMode.current) painterResource(fallbackRes) else null
    val fallbackPainter = painterResource(fallbackRes)

    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = fallbackPainter,
        contentScale = contentScale,
        modifier = modifier
    )
}

@Composable
fun MediaPosterCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    rank: Int? = null,
    showTitle: Boolean = true,
    cardWidth: Dp? = 136.dp
) {
    val widthMod = if (cardWidth != null) modifier.width(cardWidth) else modifier.fillMaxWidth()

    Column(
        modifier = widthMod
            .testTag("media_card_${item.id}")
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(16.dp))
                .background(MovaSurface)
                .border(1.dp, MovaBorder, RoundedCornerShape(16.dp))
        ) {
            MovaArtwork(
                url = item.posterUrl,
                localRes = item.localPosterRes,
                contentDescription = item.title,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle dark gradient at top/bottom corners for badge legibility
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0x44000000),
                            0.35f to Color.Transparent,
                            0.72f to Color.Transparent,
                            1f to Color(0xB8000000)
                        )
                    )
            )

            // Top-start Crimson Rating Badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MovaCrimson)
                    .padding(horizontal = 7.dp, vertical = 3.dp)
            ) {
                Text(
                    text = item.ratingFormatted,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = MovaWhite
                )
            }

            // Optional Rank Number for Top 10 carousel
            if (rank != null) {
                Text(
                    text = "$rank",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 44.sp,
                        lineHeight = 44.sp
                    ),
                    color = MovaWhite.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        if (showTitle) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MovaWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ShimmerPosterCard(
    modifier: Modifier = Modifier,
    cardWidth: Dp? = 136.dp
) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    val brush = Brush.linearGradient(
        colors = listOf(MovaSurface, MovaSurfaceElevated, MovaSurface),
        start = Offset(shift - 200f, 0f),
        end = Offset(shift, 300f)
    )
    val widthMod = if (cardWidth != null) modifier.width(cardWidth) else modifier.fillMaxWidth()

    Column(
        modifier = widthMod,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(16.dp))
                .background(brush)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(brush)
        )
    }
}
