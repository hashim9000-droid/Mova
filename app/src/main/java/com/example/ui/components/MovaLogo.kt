package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalMovaStrings
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonDark
import com.example.ui.theme.MovaCrimsonHover
import com.example.ui.theme.MovaWhite

@Composable
fun MovaLogo(
    modifier: Modifier = Modifier,
    iconSize: Dp = 28.dp,
    showWordmark: Boolean = true
) {
    val s = LocalMovaStrings.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(modifier = Modifier.size(iconSize)) {
            val w = size.width
            val h = size.height
            val mPath = Path().apply {
                moveTo(w * 0.08f, h * 0.86f)
                lineTo(w * 0.24f, h * 0.14f)
                lineTo(w * 0.50f, h * 0.56f)
                lineTo(w * 0.72f, h * 0.14f)
                lineTo(w * 0.56f, h * 0.86f)
                lineTo(w * 0.44f, h * 0.86f)
                lineTo(w * 0.53f, h * 0.44f)
                lineTo(w * 0.36f, h * 0.76f)
                lineTo(w * 0.24f, h * 0.44f)
                lineTo(w * 0.18f, h * 0.86f)
                close()
            }
            val playPath = Path().apply {
                moveTo(w * 0.64f, h * 0.22f)
                lineTo(w * 0.96f, h * 0.52f)
                lineTo(w * 0.62f, h * 0.86f)
                close()
            }
            val brush = Brush.linearGradient(listOf(MovaCrimson, MovaCrimsonHover, MovaCrimsonDark))
            drawPath(mPath, brush = brush)
            drawPath(playPath, color = MovaCrimson)
        }
        if (showWordmark) {
            Text(
                text = s.appName,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                ),
                color = MovaWhite
            )
        }
    }
}
