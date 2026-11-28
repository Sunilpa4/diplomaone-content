plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// ---- Optional release signing ----
// Create a keystore once with:
//   keytool -genkey -v -keystore release.keystore -alias diplomaone -keyalg RSA -keysize 2048 -validity 10000
// Then create keystore.properties at project root (NEVER commit it!):
//   storeFile=../release.keystore
//   storePassword=YOUR_STORE_PASS
//   keyAlias=diplomaone
//   keyPassword=YOUR_KEY_PASS
val keystorePropertiesFile = rootProject.file("keystore.properties")
val useReleaseSigning = keystorePropertiesFile.exists()

android {
    namespace = "com.diplomaone.app"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.diplomaone.app"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
        vectorDrawables.useSupportLibrary = true
    }

    signingConfigs {
        if (useReleaseSigning) {
            create("release") {
                val props = java.util.Properties().apply { load(keystorePropertiesFile.inputStream()) }
                storeFile = file(props["storeFile"] as String)
                storePassword = props["storePassword"] as String
                keyAlias = props["keyAlias"] as String
                keyPassword = props["keyPassword"] as String
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false  // disable R8 for now to avoid any issues with AdMob/JSoup
            isShrinkResources = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (useReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        debug {
            isMinifyEnabled = false
            applicationIdSuffix = ".debug"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL20,LGPL2.1}"
        }
    }
}

dependencies {
    // Compose BOM (Sept 2024 — Kotlin 2.0 compatible)
    val composeBom = platform("androidx.compose:compose-bom:2024.09.03")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    debugImplementation("androidx.compose.ui:ui-tooling")

    // Core Android
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Data / Network
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("org.jsoup:jsoup:1.17.2")

    // WebView for rendering paper content
    implementation("androidx.webkit:webkit:1.10.0")

    // AdMob
    implementation("com.google.android.gms:play-services-ads:22.6.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // Coil
    implementation("io.coil-kt:coil-compose:2.5.0")
}
