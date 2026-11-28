# DiplomaOne Android App

Native Android app (Kotlin + Jetpack Compose, Material 3) for DiplomaOne solved papers. Content is fetched online-only from the same CDN as the website.

**Package**: `com.diplomaone.app` · **minSdk**: 24 · **targetSdk**: 34

---

## 🚀 Build the APK / AAB — 3 options

### Option 1 (easiest): Android Studio GUI (recommended)

1. Download & install **Android Studio Hedgehog (2023.1.1) or newer** from https://developer.android.com/studio
2. Open Android Studio → **File → Open** → select the `android-app/` folder
3. Wait for Gradle sync (first time downloads ~500 MB of dependencies — 2-5 min)
4. Connect an Android phone (enable USB debugging) or start an emulator (API 24+)
5. Click the green **Run ▶** button at the top
6. To export a file:
   - **APK**: **Build → Build Bundle(s) / APK(s) → Build APK(s)** → click "locate" in the popup
   - **AAB** (for Play Store): **Build → Generate Signed Bundle / APK…** → Android App Bundle → follow wizard (needs a keystore, see below)

### Option 2: Command line (debug APK)

```bash
cd android-app
./build-apk.sh
```
The APK lands at `app/build/outputs/apk/debug/app-debug.apk`. Install it via:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Option 3: Command line (release AAB for Play Store)

```bash
# 1. Create an upload key (run ONCE, keep the file safe!):
keytool -genkey -v -keystore release.keystore \
  -alias diplomaone -keyalg RSA -keysize 2048 -validity 10000

# 2. Create keystore.properties in this folder (DO NOT commit):
cat > keystore.properties <<EOF
storeFile=release.keystore
storePassword=YOUR_STORE_PASSWORD
keyAlias=diplomaone
keyPassword=YOUR_KEY_PASSWORD
EOF

# 3. Build the AAB:
./build-aab.sh
```
The signed AAB lands at `app/build/outputs/bundle/release/app-release.aab` — upload this to Play Console.

---

## 🧱 Tech Stack

- **Language**: Kotlin 1.9.22
- **UI**: Jetpack Compose (BOM 2024.02) + Material 3
- **Navigation**: Navigation Compose 2.7.7
- **Network**: OkHttp 4.12 + JSoup 1.17
- **Paper rendering**: Android WebView + MathJax 3 + Noto Sans Gujarati
- **Ads**: Google Mobile Ads (AdMob) 22.6
- **Gradle**: 8.2.1, AGP 8.2.2

## 📁 Project Structure

```
app/src/main/java/com/diplomaone/app/
├── DiplomaOneApp.kt          # Application class (MobileAds init)
├── MainActivity.kt           # Entry point, NavHost, ad orchestration
├── ads/AdManager.kt          # All ad logic: preload/show, cooldowns
├── data/Repository.kt        # Catalog (5 branches, 47 subjects) + paper fetching
├── navigation/NavRoutes.kt   # Strongly-typed Compose routes
├── ui/theme/Theme.kt         # DiplomaOne brand colors (#145C8B primary)
└── ui/screens/
    ├── BranchesScreen.kt     # 5 rectangular branch cards (home)
    ├── SemestersScreen.kt    # Semester list
    ├── SubjectsScreen.kt     # Subject list
    ├── SessionsScreen.kt     # Exam session list (FREE/PAID badges)
    ├── PaperScreen.kt        # WebView paper reader (ad-gated) + Print/PDF
    └── BannerAdView.kt       # Banner composable (reserved, not used yet)
```

## 📢 Ad Units (PRODUCTION IDs — already configured)

| Ad Type             | AdMob Unit ID                                  | Placement                                              |
|---------------------|------------------------------------------------|--------------------------------------------------------|
| **App Open**        | `ca-app-pub-9622139822966375/7421086093`       | Every app launch / return to foreground (`onResume`)   |
| **Interstitial**    | `ca-app-pub-9622139822966375/9794153905`       | On forward navigation (branch→sem→subject), **max 1 per 2 hours** (wall-clock cooldown via SharedPreferences) |
| **Rewarded Interstitial** | `ca-app-pub-9622139822966375/9411010524` | Required before opening paid papers; grants **5 hours** of paper access (wall-clock window) |
| **Rewarded**        | `ca-app-pub-9622139822966375/2929362655`       | Reserved for future use (e.g. extra unlocks / tip)     |
| **Native**          | `ca-app-pub-9622139822966375/7199780155`       | Reserved — will be placed inline in session lists later |
| **Banner**          | *(disabled for now)*                           | Not used; can be added back by uncommenting the BannerAdBar in MainActivity |

- **App ID** (in `AndroidManifest.xml`): `ca-app-pub-9622139822966375~2957282817`
- Free papers (Winter 2025, Summer 2025) **bypass** the rewarded gate entirely — users can read them immediately.

### Ad policy rules (already implemented)

- ✅ App Open Ad shown every `onResume()`
- ✅ Interstitial: max 1 per 2 hours (tracked in SharedPreferences by timestamp — wall-clock time, not session time)
- ✅ Rewarded Interstitial: one watch = 5 hours paper access (same wall-clock window regardless of whether app is open)
- ✅ Ads are preloaded in advance so they're ready when needed
- ✅ If an ad fails to load, navigation continues gracefully (never blocks the user permanently)

## 🎨 Design

- Rectangular bordered cards matching the website (`1px #D9D9D9` border, `#FFFFFF` background, `8dp` radius)
- Primary brand color `#145C8B` (deep blue), accent `#E8B84D` (gold)
- Light-grey screen background `#F7F9FB`
- Free (green) / Paid (orange) badges on session cards
- Gujarati Noto Sans font auto-loaded inside WebView for bilingual papers
- MathJax 3 loaded from jsdelivr CDN for math/equations
- Pinch-to-zoom enabled on papers
- Print/PDF export button in TopAppBar (uses Android PrintManager)

## 🔄 Updating content

Paper catalog data is hard-coded in `data/Repository.kt`. To add new semesters/papers:
1. Update `sessionMap` with the new session key (e.g. `"winter-2026"`) and list it under the right subject codes
2. Add a friendly label in `sessionLabels`
3. If new subjects, add to the relevant branch's `semesters` map and give names in `subjectNamesEn`
4. Update the CDN commit pin at the top of `Repository.kt`:
   ```kotlin
   private const val COMMIT = "e7f7730"   // ← bump to latest diplomaone-content commit
   ```
5. Rebuild and upload a new APK/AAB.

## ✅ Pre-launch checklist for Play Store

- [ ] Replace placeholder launcher icon (`res/drawable/ic_launcher_foreground.xml`) with real branded icon across all densities (mipmap-hdpi/mdpi/xhdpi/xxhdpi/xxxhdpi)
- [ ] Configure release signing keystore (see Option 3 above)
- [ ] Add a **privacy policy URL** in AdMob and Play Console (required)
- [ ] Fill in Play Store listing: title (DiplomaOne Solved Papers), description, screenshots (16:9 phone), feature graphic, icon
- [ ] Complete the **Ads disclosure** and **Data safety** forms in Play Console — declare that ad IDs are collected for advertising
- [ ] Set content rating in Play Console (likely "Everyone" or "Everyone 10+" for educational content)
- [ ] Test on real devices: Android 7.0 (API 24), Android 10, Android 14
- [ ] Test ad flows: open app → App Open plays; navigate branches → Interstitial plays (only if 2h cooldown passed); open paid paper → Rewarded gate appears → watch ad → paper loads
- [ ] Verify free papers open without ad gate
- [ ] Verify 5-hour unlock works (close/reopen app after watching → shouldn't re-prompt)

## ⚠️ Notes / Known limitations

- No offline mode — content is online-only. If CDN is unreachable, an error screen with Retry button is shown.
- Gujarati font is loaded from Google Fonts CDN inside the WebView; it falls back to system Gujarati font if that fails.
- Print/PDF creates a system print job — on most Android versions the user can pick "Save as PDF" from the print dialog.
- Sandbox development environment has no Android SDK, so the first build must be done on your machine via Android Studio or `./build-apk.sh`.
