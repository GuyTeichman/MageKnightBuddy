plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.guyteichman.mageknightbuddy"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.guyteichman.mageknightbuddy"
        minSdk = 26
        targetSdk = 36
        versionCode = 4
        versionName = "1.2.0-beta"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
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

    androidResources {
        // Keep the provenance README.md beside each asset folder in the repo but out of the APK.
        // Setting this pattern replaces AGP's built-in one, so the first part repeats AGP 8.13's
        // default (`!.svn:...:!*~`, the string built into AGP 8.13 / sdk-common 31.13) and only
        // `!README.md` is new. A leading `!` means "skip silently"; `.*` skips dotfiles and
        // `<dir>_*` skips folders whose name starts with an underscore.
        ignoreAssetsPattern =
            "!.svn:!.git:!.ds_store:!*.scc:.*:<dir>_*:!CVS:!thumbs.db:!picasa.ini:!*~:!README.md"
    }

    testOptions {
        // Robolectric loads Android framework resources (AndroidManifest, etc.) for tests that run
        // real Android types like Parcel/Bundle on the JVM - needed by the saved-state round-trip
        // regression tests (see VolkareSetupViewModelSavedStateTest).
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {
    implementation(project(":domain"))
    implementation(project(":data"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.kotlinx.serialization.json)
    debugImplementation(libs.androidx.ui.tooling)

    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.robolectric)
}
