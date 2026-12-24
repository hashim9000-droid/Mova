package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.i18n.LocalMovaStrings
import com.example.ui.theme.MovaBorder
import com.example.ui.theme.MovaCrimson
import com.example.ui.theme.MovaCrimsonSoft
import com.example.ui.theme.MovaGreyText
import com.example.ui.theme.MovaSurface
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Official Google AdMob test Banner Ad Unit ID.
 * Replace with your real AdMob Banner unit ID before publishing.
 */
const val DEFAULT_ADMOB_BANNER_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"

object AdMobManager {
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized: StateFlow<Boolean> = _isInitialized.asStateFlow()

    fun markInitialized() {
        _isInitialized.value = true
    }
}

@Composable
fun AdMobBannerCard(
    placementKey: String,
    modifier: Modifier = Modifier,
    adUnitId: String = DEFAULT_ADMOB_BANNER_UNIT_ID
) {
    val s = LocalMovaStrings.current
    val isPreview = LocalInspectionMode.current
    val isSdkReady by AdMobManager.isInitialized.collectAsStateWithLifecycle()
    var adLoaded by remember(placementKey) { mutableStateOf(false) }
    var adFailed by remember(placementKey) { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MovaSurface)
            .border(1.dp, MovaBorder, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("admob_banner_$placementKey"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MovaCrimsonSoft)
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (s.isArabic) "إعلان" else "AD",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    ),
                    color = MovaCrimson
                )
            }
            Text(
                text = if (s.isArabic) "برعاية Google AdMob" else "Sponsored • Google AdMob",
                style = MaterialTheme.typography.labelSmall,
                color = MovaGreyText
            )
        }

        if (isPreview) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MovaCrimsonSoft),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AdMob Banner (320×50)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MovaCrimson
                )
            }
        } else if (!isSdkReady) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (s.isArabic) "جاري تحميل الإعلان..." else "Loading ad...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MovaGreyText
                )
            }
        } else {
            val context = LocalContext.current
            val lifecycleOwner = LocalLifecycleOwner.current
            val adView = remember(placementKey, adUnitId) {
                AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    this.adUnitId = adUnitId
                    adListener = object : AdListener() {
                        override fun onAdLoaded() {
                            adLoaded = true
                            adFailed = false
                        }

                        override fun onAdFailedToLoad(error: LoadAdError) {
                            adLoaded = false
                            adFailed = true
                        }
                    }
                    loadAd(AdRequest.Builder().build())
                }
            }

            DisposableEffect(lifecycleOwner, adView) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> adView.resume()
                        Lifecycle.Event.ON_PAUSE -> adView.pause()
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    adView.destroy()
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),
                contentAlignment = Alignment.Center
            ) {
                if (adFailed) {
                    Text(
                        text = if (s.isArabic) "مساحة إعلانية • Google AdMob" else "Ad space • Google AdMob",
                        style = MaterialTheme.typography.bodySmall,
                        color = MovaGreyText
                    )
                } else {
                    if (!adLoaded) {
                        Text(
                            text = if (s.isArabic) "جاري تحميل الإعلان..." else "Loading ad...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MovaGreyText
                        )
                    }
                    AndroidView(
                        factory = { adView },
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (adLoaded) 1f else 0f)
                    )
                }
            }
        }
    }
}
