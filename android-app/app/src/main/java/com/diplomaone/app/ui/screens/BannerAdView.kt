package com.diplomaone.app.ui.screens

import android.view.View
import android.widget.FrameLayout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.diplomaone.app.ads.AdManager
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

@Composable
fun BannerAdBar(modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier.fillMaxWidth().height(56.dp),
        factory = { ctx ->
            FrameLayout(ctx).apply {
                val adView = AdView(ctx).apply {
                    adSize = AdSize.BANNER
                    adUnitId = AdManager.bannerAdUnitId()
                    loadAd(AdRequest.Builder().build())
                }
                addView(adView, FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.WRAP_CONTENT,
                    android.view.Gravity.CENTER
                ))
            }
        },
        update = { container ->
            val adView = (container.getChildAt(0) as? AdView) ?: return@AndroidView
            if (adView.adUnitId != AdManager.bannerAdUnitId()) {
                adView.adUnitId = AdManager.bannerAdUnitId()
                adView.loadAd(AdRequest.Builder().build())
            }
        }
    )
}
