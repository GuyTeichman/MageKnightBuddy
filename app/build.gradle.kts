import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

// --- Release signing key (optional) -----------------------------------------------------------
// Android only installs an update over an existing app when both are signed with the SAME key.
// Without a fixed key every machine (and every CI run) signs with its own throwaway "debug" key,
// so each published APK would force an uninstall - and uninstalling deletes the app's data.
//
// The key itself is never in the repo. Its location and passwords come from four values, read
// from environment variables first (that's how .github/workflows/publish.yml passes them) and
// otherwise from a git-ignored `keystore.properties` file in the repo root (for local builds):
//   MKB_KEYSTORE_FILE, MKB_KEYSTORE_PASSWORD, MKB_KEY_ALIAS, MKB_KEY_PASSWORD
// If they are absent, the build silently falls back to the usual per-machine debug key, so a
// fresh clone still builds. See docs/design/workflow.md, "Signing key".
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    // `use` closes the stream when the block ends, even if load() throws.
    if (file.exists()) file.inputStream().use { load(it) }
}

/** Reads one signing value: environment variable first, then keystore.properties; blank = unset. */
fun signingValue(name: String): String? =
    System.getenv(name)?.takeIf { it.isNotBlank() }
        ?: keystoreProperties.getProperty(name)?.takeIf { it.isNotBlank() }

val fixedKeystorePath = signingValue("MKB_KEYSTORE_FILE")

android {
    namespace = "com.guyteichman.mageknightbuddy"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.guyteichman.mageknightbuddy"
        minSdk = 26
        targetSdk = 36
        versionCode = 5
        versionName = "1.3.0-beta"
    }

    signingConfigs {
        // Only defined when a keystore was actually supplied (see the block above `android {`).
        if (fixedKeystorePath != null) {
            create("fixed") {
                // rootProject.file() resolves a relative path against the repo root; an absolute
                // path (what CI passes) is used as-is.
                storeFile = rootProject.file(fixedKeystorePath)
                storePassword = signingValue("MKB_KEYSTORE_PASSWORD")
                keyAlias = signingValue("MKB_KEY_ALIAS")
                keyPassword = signingValue("MKB_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        // Both build types use the fixed key when there is one, so the published APK (a debug
        // build - see workflow.md) and a locally built one can be installed over each other.
        debug {
            if (fixedKeystorePath != null) signingConfig = signingConfigs.getByName("fixed")
        }
        release {
            isMinifyEnabled = false
            if (fixedKeystorePath != null) signingConfig = signingConfigs.getByName("fixed")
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
