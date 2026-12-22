package com.boost.classic.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.boost.classic.R
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

/**
 * Compact 320x50dp AdMob banner anchored inside a wooden-theme bar.
 * Shown only on menu/lobby screens so active gameplay stays uncluttered.
 */
@Composable
fun BoostBannerAd(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val adUnitId = remember(context) { context.getString(R.string.admob_banner_id) }

    val adView = remember(context, adUnitId) {
        AdView(context).apply {
            setAdSize(AdSize.BANNER)
            this.adUnitId = adUnitId
            try {
                loadAd(AdRequest.Builder().build())
            } catch (_: Exception) {
                // Fail silently if Play Services / network is unavailable
            }
        }
    }

    DisposableEffect(adView) {
        onDispose {
            try {
                adView.destroy()
            } catch (_: Exception) {
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF2B180E))
            .navigationBarsPadding()
            .border(width = 1.dp, color = Color(0xFF5D3419))
            .height(52.dp),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { adView }
        )
    }
}
