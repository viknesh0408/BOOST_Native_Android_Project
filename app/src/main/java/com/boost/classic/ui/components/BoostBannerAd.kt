package com.boost.classic.ui.components

import android.util.Log
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.boost.classic.R
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

/**
 * Compact 320x50dp AdMob banner anchored inside a wooden-theme bar.
 * Keeps real layout bounds during ad loading so AdMob serves/renders reliably,
 * and collapses only if loading explicitly fails.
 */
@Composable
fun BoostBannerAd(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val adUnitId = remember(context) { context.getString(R.string.admob_banner_id) }
    var adFailed by remember { mutableStateOf(false) }

    val adView = remember(context, adUnitId) {
        try {
            AdView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setAdSize(AdSize.BANNER)
                this.adUnitId = adUnitId
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        Log.d("BoostAdMob", "Banner loaded successfully: $adUnitId")
                        adFailed = false
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Log.w("BoostAdMob", "Banner failed (code=${error.code}): ${error.message}")
                        adFailed = true
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        } catch (t: Throwable) {
            Log.e("BoostAdMob", "Failed to create AdView", t)
            adFailed = true
            null
        }
    }

    if (adView == null || adFailed) return

    DisposableEffect(adView) {
        onDispose {
            try {
                adView.destroy()
            } catch (_: Throwable) {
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
