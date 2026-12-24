plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// "Send to Car": one APK for both ends. On the phone it adds "Send to car" to the
// Share menu; on the head unit it runs a receiver that opens Waze. The car screens are Compose
// (works on the Android 8.1 unit); so are the phone screens.
android {
    namespace = "com.nik.sendtocar"
    compileSdk = 36

    defaultConfig {
        // The Play package; the Kotlin namespace above stays com.nik.sendtocar.
        applicationId = "com.redbrickdev.sendtocar"
        minSdk = 23
        targetSdk = 36
        // Bump both for every release: CI publishes v<versionName> when that tag doesn't exist yet,
        // and Obtainium updates from those releases. Google Play also refuses a versionCode it has seen.
        versionCode = 12
        versionName = "1.0.0"
    }

    // Release key comes from CI secrets, never from git. CI passes a different keystore for the Play bundle (upload key).
    // Every release must use the same key or Android refuses the update.
    val keystore = System.getenv("SIGNING_KEYSTORE")?.let { file(it) }?.takeIf { it.exists() }
    signingConfigs {
        if (keystore != null) create("release") {
            storeFile = keystore
            storePassword = System.getenv("SIGNING_STORE_PASSWORD") ?: System.getenv("SIGNING_PASSWORD")
            keyAlias = System.getenv("SIGNING_ALIAS")?.takeIf { it.isNotBlank() } ?: "sendtocar"
            keyPassword = System.getenv("SIGNING_KEY_PASSWORD")?.takeIf { it.isNotBlank() }
                ?: System.getenv("SIGNING_STORE_PASSWORD") ?: System.getenv("SIGNING_PASSWORD")
        }
    }

    buildTypes {
        getByName("release") {
            // R8 keeps Compose small and quick on the head unit's slow CPU.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Without the key (forks, local builds) the release APK is debug-signed: fine to try, not to update.
            signingConfig = if (keystore != null) signingConfigs.getByName("release") else signingConfigs.getByName("debug")
        }
    }

    // The Play bundle is never debug-signed.
    tasks.matching { it.name == "bundleRelease" }.configureEach {
        doFirst { if (keystore == null) throw GradleException("bundleRelease needs a release keystore (SIGNING_KEYSTORE) and its passwords") }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { buildConfig = true; compose = true }
    lint { abortOnError = false }
}

dependencies {
    // Car screens.
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    // QR codes for the diagnostics report.
    implementation("com.google.zxing:core:3.5.3")
    // Phone side: Google's QR scanner (no camera permission; needs Play services, which phones have).
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
    testImplementation("junit:junit:4.13.2")
}
