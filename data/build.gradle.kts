import com.android.build.api.variant.HasUnitTest

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room)
}

// Room writes the database's schema (tables, columns, indices, identity hash) to
// schemas/<database class>/<version>.json every time it compiles. These files are committed: they
// are the record of what each shipped schema version looks like, which is what a Migration is
// written and tested against (MigrationTestHelper reads them; see DatabaseMigrationsTest and
// docs/design/workflow.md "Room schema changes"). Exported from version 15 onward (issue #417).
room {
    schemaDirectory("$projectDir/schemas")
}

android {
    namespace = "com.guyteichman.mageknightbuddy.data"
    compileSdk = 36

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

// Room's BundledSQLiteDriver lets DAO tests run on plain JVM (see docs/adr/0003-room-tests-via-bundled-sqlite-driver.md).
// The Android-flavored sqlite-bundled and room-runtime artifacts don't expose the context-free JVM
// builder APIs (sqlite-bundled also lacks JVM native binaries), so both are substituted with their
// -jvm variants for the unit test compile+runtime classpaths only; production stays untouched.
androidComponents {
    onVariants { variant ->
        (variant as HasUnitTest).unitTest?.let { unitTest ->
            listOf(unitTest.compileConfiguration, unitTest.runtimeConfiguration).forEach { configuration ->
                with(configuration.resolutionStrategy.dependencySubstitution) {
                    substitute(module("androidx.sqlite:sqlite-bundled:${libs.versions.sqlite.get()}"))
                        .using(module("androidx.sqlite:sqlite-bundled-jvm:${libs.versions.sqlite.get()}"))
                    substitute(module("androidx.sqlite:sqlite:${libs.versions.sqlite.get()}"))
                        .using(module("androidx.sqlite:sqlite-jvm:${libs.versions.sqlite.get()}"))
                    substitute(module("androidx.room:room-runtime:${libs.versions.room.get()}"))
                        .using(module("androidx.room:room-runtime-jvm:${libs.versions.room.get()}"))
                    // room-testing (MigrationTestHelper) gets the same swap, so it links against
                    // the -jvm room-runtime above rather than mixing in Android-target classes.
                    substitute(module("androidx.room:room-testing:${libs.versions.room.get()}"))
                        .using(module("androidx.room:room-testing-jvm:${libs.versions.room.get()}"))
                }
            }
        }
    }
}

dependencies {
    implementation(project(":domain"))

    api(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.sqlite.bundled)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(kotlin("test"))
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.androidx.room.testing)
}

// Tells the JVM unit tests where the committed schema files live, so DatabaseMigrationsTest can
// check them and MigrationTestHelper can build a database at an older schema version from them.
tasks.withType<Test>().configureEach {
    systemProperty("room.schemaDirectory", "$projectDir/schemas")
}
