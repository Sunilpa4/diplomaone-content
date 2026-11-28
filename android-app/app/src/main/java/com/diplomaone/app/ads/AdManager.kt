package com.diplomaone.app.ads

import android.app.Activity
import android.content.Context
import android.preference.PreferenceManager
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.appopen.AppOpenAd
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback

/**
 * Ad policy:
 *  - App Open Ad: shown each time app comes to foreground
 *  - Interstitial: max 1 per 2 HOURS (7,200,000 ms)
 *  - Rewarded (paper unlock): grants 5 HOURS of paper access (18,000,000 ms); same 5-hour window applies
 */
object AdManager {

    // Test ad unit IDs — replace with real ones before release
    private const val APP_OPEN_ID = "ca-app-pub-3940256099942544/9257395921"
    private const val INTERSTITIAL_ID = "ca-app-pub-3940256099942544/1033173712"
    private const val REWARDED_INTERSTITIAL_ID = "ca-app-pub-3940256099942544/5354046379"
    private const val BANNER_ID = "ca-app-pub-3940256099942544/6300978111"

    fun bannerAdUnitId(): String = BANNER_ID

    private const val KEY_LAST_INTERSTITIAL = "last_interstitial_ts"
    private const val KEY_REWARDED_UNTIL = "rewarded_until_ts"

    private const val INTERSTITIAL_COOLDOWN_MS = 2 * 60 * 60 * 1000L // 2 hours
    private const val REWARDED_DURATION_MS = 5 * 60 * 60 * 1000L // 5 hours

    private var appOpenAd: AppOpenAd? = null
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedInterstitialAd? = null
    private var isLoadingRewarded = false

    // ------- Prefs helpers -------
    private fun prefs(ctx: Context) = PreferenceManager.getDefaultSharedPreferences(ctx.applicationContext)

    fun isPaperUnlocked(ctx: Context): Boolean {
        val until = prefs(ctx).getLong(KEY_REWARDED_UNTIL, 0L)
        return System.currentTimeMillis() < until
    }

    fun unlockedUntil(ctx: Context): Long = prefs(ctx).getLong(KEY_REWARDED_UNTIL, 0L)

    fun grantPaperAccess(ctx: Context) {
        val now = System.currentTimeMillis()
        prefs(ctx).edit().putLong(KEY_REWARDED_UNTIL, now + REWARDED_DURATION_MS).apply()
    }

    fun canShowInterstitial(ctx: Context): Boolean {
        val last = prefs(ctx).getLong(KEY_LAST_INTERSTITIAL, 0L)
        return System.currentTimeMillis() - last >= INTERSTITIAL_COOLDOWN_MS
    }

    fun markInterstitialShown(ctx: Context) {
        prefs(ctx).edit().putLong(KEY_LAST_INTERSTITIAL, System.currentTimeMillis()).apply()
    }

    // ------- App Open Ad -------
    fun preloadAppOpen(ctx: Context) {
        AppOpenAd.load(ctx, APP_OPEN_ID, AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) { appOpenAd = ad }
                override fun onAdFailedToLoad(p0: LoadAdError) { appOpenAd = null }
            })
    }

    fun showAppOpenIfAvailable(activity: Activity) {
        val ad = appOpenAd ?: return
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { appOpenAd = null; preloadAppOpen(activity) }
            override fun onAdFailedToShowFullScreenContent(p0: AdError) { appOpenAd = null; preloadAppOpen(activity) }
        }
        ad.show(activity)
    }

    // ------- Interstitial -------
    fun preloadInterstitial(ctx: Context) {
        if (interstitialAd != null) return
        InterstitialAd.load(ctx, INTERSTITIAL_ID, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitialAd = ad }
                override fun onAdFailedToLoad(p0: LoadAdError) { interstitialAd = null }
            })
    }

    fun showInterstitialIfPossible(activity: Activity, onDismiss: () -> Unit) {
        if (!canShowInterstitial(activity)) { onDismiss(); return }
        val ad = interstitialAd
        if (ad == null) { onDismiss(); preloadInterstitial(activity); return }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                markInterstitialShown(activity)
                preloadInterstitial(activity)
                onDismiss()
            }
            override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                interstitialAd = null
                preloadInterstitial(activity)
                onDismiss()
            }
        }
        ad.show(activity)
    }

    // ------- Rewarded Interstitial (paper gate) -------
    fun preloadRewarded(ctx: Context) {
        if (isLoadingRewarded || rewardedAd != null) return
        isLoadingRewarded = true
        RewardedInterstitialAd.load(ctx, REWARDED_INTERSTITIAL_ID, AdRequest.Builder().build(),
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) { rewardedAd = ad; isLoadingRewarded = false }
                override fun onAdFailedToLoad(p0: LoadAdError) { rewardedAd = null; isLoadingRewarded = false }
            })
    }

    fun showRewarded(activity: Activity, onEarned: () -> Unit, onFailed: () -> Unit) {
        val ad = rewardedAd
        if (ad == null) {
            // Ad not ready, try to load and let user retry
            preloadRewarded(activity)
            onFailed()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                preloadRewarded(activity)
            }
            override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                rewardedAd = null
                preloadRewarded(activity)
                onFailed()
            }
        }
        ad.show(activity) { rewardItem ->
            grantPaperAccess(activity)
            onEarned()
        }
    }
}
