import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("com.google.gms.google-services")
}

val signingPropertiesFile = rootProject.file("keystore.properties")
val signingProperties = Properties()
if (signingPropertiesFile.isFile) {
    signingPropertiesFile.inputStream().use { signingProperties.load(it) }
}

fun signingProperty(name: String): String =
    signingProperties.getProperty(name)?.takeIf { it.isNotBlank() }
        ?: error("Missing '$name' in ${signingPropertiesFile.path}")

val admobPropertiesFile = rootProject.file("admob.properties")
val admobProperties = Properties()
if (admobPropertiesFile.isFile) {
    admobPropertiesFile.inputStream().use { admobProperties.load(it) }
}

fun admobProperty(name: String, fallback: String): String =
    admobProperties.getProperty(name)?.takeIf { it.isNotBlank() } ?: fallback

android {
    namespace = "com.mindbend.optical.game"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.mindbend.optical.game"
        minSdk = 24
        targetSdk = 36
        versionCode = 11
        versionName = "2.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        // Inject AdMob IDs from gitignored admob.properties (fallback: Google sample test IDs)
        val admobAppId = admobProperty("ADMOB_APP_ID", "ca-app-pub-3940256099942544~3347511713")
        val appOpenId = admobProperty("ADMOB_APP_OPEN_ID", "ca-app-pub-3940256099942544/9257395921")
        val bannerId = admobProperty("ADMOB_BANNER_ID", "ca-app-pub-3940256099942544/6300978111")
        val interstitialId = admobProperty("ADMOB_INTERSTITIAL_ID", "ca-app-pub-3940256099942544/1033173712")
        val nativeId = admobProperty("ADMOB_NATIVE_ID", "ca-app-pub-3940256099942544/2247696110")

        manifestPlaceholders["admobAppId"] = admobAppId
        buildConfigField("String", "ADMOB_APP_OPEN_ID", "\"$appOpenId\"")
        buildConfigField("String", "ADMOB_BANNER_ID", "\"$bannerId\"")
        buildConfigField("String", "ADMOB_INTERSTITIAL_ID", "\"$interstitialId\"")
        buildConfigField("String", "ADMOB_NATIVE_ID", "\"$nativeId\"")
    }

    signingConfigs {
        if (signingPropertiesFile.isFile) {
            create("release") {
                storeFile = rootProject.file(signingProperty("storeFile"))
                storePassword = signingProperty("storePassword")
                keyAlias = signingProperty("keyAlias")
                keyPassword = signingProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (signingPropertiesFile.isFile) {
                signingConfig = signingConfigs.getByName("release")
            }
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
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.lifecycle:lifecycle-process:2.7.0")
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)

    // Firebase BoM, Analytics & Firestore Sync
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation("com.google.firebase:firebase-firestore")

    // Google Mobile Ads SDK (AdMob)
    implementation("com.google.android.gms:play-services-ads:23.1.0")

    // Google Play Games Services v2 SDK
    implementation("com.google.android.gms:play-services-games-v2:20.1.2")
}
