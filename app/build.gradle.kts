plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "dev.calmtide"
    compileSdk = 34

    defaultConfig {
        applicationId = "dev.calmtide"
        minSdk = 24
        targetSdk = 34
        versionCode = 1
        versionName = "0.1.0"

        // Polylex manifest URL — points at the live demo R2 bucket by default.
        // Override with -Ppolylex.manifestUrl=... at build time to test against
        // a different bucket (e.g., a local mock-cdn).
        val defaultManifestUrl =
            project.findProperty("polylex.manifestUrl") as String?
                ?: "https://pub-6b024abd7a6c48aab35899fc3644645a.r2.dev/calmtide/manifest.json"
        buildConfigField("String", "POLYLEX_MANIFEST_URL", "\"$defaultManifestUrl\"")
    }

    buildFeatures {
        buildConfig = true
        compose = true
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(libs.polylex.sdk)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material.icons)
    implementation(libs.androidx.navigation.compose)

    debugImplementation(libs.compose.ui.tooling)

    implementation(libs.kotlinx.coroutines.android)
}
