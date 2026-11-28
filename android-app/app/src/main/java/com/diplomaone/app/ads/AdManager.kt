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
 *  - Interstitial: max 1 per 2 HOURS (7,200,000 ms) — wall-clock cooldown
 *  - Rewarded Interstitial (paper unlock): grants 5 HOURS of paper access
 *  - Banner: disabled for now (not used)
 *  - Native: unit ID reserved; will be placed in session lists later
 *
 * All IDs are PRODUCTION AdMob IDs for com.diplomaone.app.
 */
object AdManager {

    // PRODUCTION ad unit IDs
    private const val APP_OPEN_ID = "ca-app-pub-9622139822966375/7421086093"
    private const val INTERSTITIAL_ID = "ca-app-pub-9622139822966375/9794153905"
    private const val REWARDED_INTERSTITIAL_ID = "ca-app-pub-9622139822966375/9411010524"
    private const val REWARDED_ID = "ca-app-pub-9622139822966375/2929362655"
    private const val NATIVE_ID = "ca-app-pub-9622139822966375/7199780155"

    // Banner disabled for now; reserved for later use
    private const val BANNER_ID = "ca-app-pub-3940256099942544/6300978111" // placeholder test ID; replace with real when enabling

    fun bannerAdUnitId(): String = BANNER_ID
    fun nativeAdUnitId(): String = NATIVE_ID
    fun rewardedAdUnitId(): String = REWARDED_ID

    private const val KEY_LAST_INTERSTITIAL = "last_interstitial_ts"
    private const val KEY_REWARDED_UNTIL = "rewarded_until_ts"

    private const val INTERSTITIAL_COOLDOWN_MS = 2 * 60 * 60 * 1000L // 2 hours
    private const val REWARDED_DURATION_MS = 5 * 60 * 60 * 1000L // 5 hours

    private var appOpenAd: AppOpenAd? = null
    private var interstitialAd: InterstitialAd? = null
    private var rewardedInterstitialAd: RewardedInterstitialAd? = null
    private var isLoadingRewarded = false
    private var isLoadingAppOpen = false
    private var isLoadingInterstitial = false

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

    fun remainingUnlockMinutes(ctx: Context): Long {
        val until = prefs(ctx).getLong(KEY_REWARDED_UNTIL, 0L)
        val remain = until - System.currentTimeMillis()
        return if (remain > 0) remain / 60_000 else 0
    }

    fun canShowInterstitial(ctx: Context): Boolean {
        val last = prefs(ctx).getLong(KEY_LAST_INTERSTITIAL, 0L)
        return System.currentTimeMillis() - last >= INTERSTITIAL_COOLDOWN_MS
    }

    fun markInterstitialShown(ctx: Context) {
        prefs(ctx).edit().putLong(KEY_LAST_INTERSTITIAL, System.currentTimeMillis()).apply()
    }

    fun timeUntilNextInterstitialMs(ctx: Context): Long {
        val last = prefs(ctx).getLong(KEY_LAST_INTERSTITIAL, 0L)
        val elapsed = System.currentTimeMillis() - last
        return (INTERSTITIAL_COOLDOWN_MS - elapsed).coerceAtLeast(0L)
    }

    // ------- App Open Ad -------
    fun preloadAppOpen(ctx: Context) {
        if (isLoadingAppOpen || appOpenAd != null) return
        isLoadingAppOpen = true
        AppOpenAd.load(ctx, APP_OPEN_ID, AdRequest.Builder().build(),
            object : AppOpenAd.AppOpenAdLoadCallback() {
                override fun onAdLoaded(ad: AppOpenAd) { appOpenAd = ad; isLoadingAppOpen = false }
                override fun onAdFailedToLoad(p0: LoadAdError) { appOpenAd = null; isLoadingAppOpen = false }
            })
    }

    fun showAppOpenIfAvailable(activity: Activity) {
        val ad = appOpenAd ?: run { preloadAppOpen(activity); return }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { appOpenAd = null; preloadAppOpen(activity) }
            override fun onAdFailedToShowFullScreenContent(p0: AdError) { appOpenAd = null; preloadAppOpen(activity) }
        }
        ad.show(activity)
    }

    // ------- Interstitial -------
    fun preloadInterstitial(ctx: Context) {
        if (isLoadingInterstitial || interstitialAd != null) return
        isLoadingInterstitial = true
        InterstitialAd.load(ctx, INTERSTITIAL_ID, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitialAd = ad; isLoadingInterstitial = false }
                override fun onAdFailedToLoad(p0: LoadAdError) { interstitialAd = null; isLoadingInterstitial = false }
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
        if (isLoadingRewarded || rewardedInterstitialAd != null) return
        isLoadingRewarded = true
        RewardedInterstitialAd.load(ctx, REWARDED_INTERSTITIAL_ID, AdRequest.Builder().build(),
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) { rewardedInterstitialAd = ad; isLoadingRewarded = false }
                override fun onAdFailedToLoad(p0: LoadAdError) { rewardedInterstitialAd = null; isLoadingRewarded = false }
            })
    }

    fun showRewarded(activity: Activity, onEarned: () -> Unit, onFailed: () -> Unit) {
        val ad = rewardedInterstitialAd
        if (ad == null) {
            preloadRewarded(activity)
            onFailed()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedInterstitialAd = null
                preloadRewarded(activity)
            }
            override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                rewardedInterstitialAd = null
                preloadRewarded(activity)
                onFailed()
            }
        }
        ad.show(activity) { _ ->
            grantPaperAccess(activity)
            onEarned()
        }
    }
}
