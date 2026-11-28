# DiplomaOne Android App

Native Android app (Kotlin + Jetpack Compose, Material 3) for browsing DiplomaOne solved papers. Content is fetched online-only from the same CDN as the website.

## Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Navigation**: Navigation Compose
- **Network**: OkHttp + JSoup
- **Paper rendering**: WebView (with MathJax & Noto Sans Gujarati loaded from CDN)
- **Ads**: Google AdMob (App Open, Interstitial, Rewarded Interstitial, Banner)
- **minSdk**: 24, **targetSdk**: 34, **package**: `com.diplomaone.app`

## Project structure
```
app/src/main/java/com/diplomaone/app/
├── DiplomaOneApp.kt          # Application class (MobileAds init)
├── MainActivity.kt           # Entry point, NavHost, interstitial/rewarded routing
├── ads/AdManager.kt          # All ad logic: preload/show, 2h interstitial cooldown, 5h rewarded unlock
├── data/Repository.kt        # Catalog data (5 branches, 47 subjects) + paper HTML fetch
├── navigation/NavRoutes.kt   # Route definitions
├── ui/theme/Theme.kt         # Material 3 theme (DiplomaOne brand colors)
└── ui/screens/
    ├── BranchesScreen.kt     # 5 rectangular branch cards
    ├── SemestersScreen.kt    # Semester list
    ├── SubjectsScreen.kt     # Subject list
    ├── SessionsScreen.kt     # Exam session list (with FREE/PAID badges)
    ├── PaperScreen.kt        # WebView-based paper reader (ad-gated + Print/PDF)
    └── BannerAdView.kt       # Bottom Banner ad composable
```

## Building the APK
The sandbox does not include an Android SDK, so this project must be opened and built on your machine:

1. Install **Android Studio Hedgehog or later** (must support AGP 8.2 + Kotlin 1.9.22).
2. Use **File → Open** and select the `android-app/` folder.
3. Let Gradle sync download dependencies (first sync may take a few minutes).
4. Connect an Android device or start an emulator (API 24+).
5. Click the **Run ▶** button, or use **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

If Android Studio asks to create a Gradle wrapper, let it — the project uses standard Gradle Kotlin DSL and a wrapper will be generated automatically.

## Ad configuration (IMPORTANT before publishing)

All ad unit IDs currently use Google test IDs and will show test ads. Before releasing to the Play Store you **must**:

1. Create an AdMob app for `com.diplomaone.app` and note the **App ID** (format `ca-app-pub-xxxxxxxxxxxxxxxx~yyyyyyyyyy`).
2. Replace the App ID in `app/src/main/AndroidManifest.xml` under the `com.google.android.gms.ads.APPLICATION_ID` meta-data tag.
3. Create these 4 ad units in AdMob and replace the IDs at the top of `app/src/main/java/com/diplomaone/app/ads/AdManager.kt`:
   - App Open Ad
   - Interstitial Ad
   - Rewarded Interstitial Ad
   - Banner Ad
4. Review AdMob's policy docs for rewarded ads (users must know they're watching an ad to unlock content — the gate screen in PaperScreen already handles this).

### Ad policy implemented
- **App Open Ad**: shown every time the app returns to the foreground (`onResume`).
- **Interstitial**: shown on forward navigation at most once every **2 hours** (cooldown tracked via SharedPreferences; wall-clock time, not app-usage time).
- **Rewarded Interstitial**: required before opening a paid paper; grants **5 hours** of unrestricted paper access (wall-clock window; same 5-hour window regardless of app use).
- **Banner**: pinned to the bottom of every list screen via the `Scaffold` bottomBar.

Free papers (Winter 2025, Summer 2025) bypass the rewarded gate entirely.

## Content updates
Paper catalog data (branches, subjects, sessions) is hard-coded in `Repository.kt` and points to a specific CDN commit:

```kotlin
private const val COMMIT = "e7f7730"
```

To roll out new papers or new semesters, update the `sessionMap`, `subjectNamesEn`, and `branches` data structures in `Repository.kt` and bump `COMMIT` to the latest Git commit of `Sunilpa4/diplomaone-content` on GitHub. Then rebuild and ship a new APK (or set up Play Store in-app updates).

## Features
- ✅ Beautiful rectangular card UI matching the website (blue primary #145C8B, light grey background, 1px grey borders)
- ✅ MathJax support for math/equations in papers
- ✅ Noto Sans Gujarati font loaded for bilingual papers
- ✅ Print / Export to PDF (uses Android PrintManager)
- ✅ Pinch-to-zoom in WebView
- ✅ Full back-stack handling
- ✅ Free/Paid badges on session list
- ✅ Error retry UI when network fails
- ✅ App Open / Interstitial / Rewarded / Banner ads with correct frequency capping

## Next steps for production
- [ ] Replace all test AdMob IDs with real production IDs
- [ ] Add a proper launcher icon (currently a placeholder vector)
- [ ] Configure release signing keystore in `app/build.gradle.kts`
- [ ] Set up Play App Signing
- [ ] Add a privacy policy URL (required for AdMob and Play Store)
- [ ] Consider Adaptive icons for all densities
