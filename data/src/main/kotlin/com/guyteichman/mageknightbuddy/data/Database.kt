package com.guyteichman.mageknightbuddy.data

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

/**
 * The schema version [MageKnightBuddyDatabase] is at. Read by its `@Database` annotation and by
 * DatabaseMigrationsTest, which fails if any step up to this version lacks a Migration or a
 * committed schema file.
 */
internal const val DATABASE_VERSION = 15

/**
 * The first schema version whose shape is recorded in `data/schemas/` (issue #417). Every upgrade
 * from this version onward must come with a Migration in [ALL_MIGRATIONS].
 */
internal const val FIRST_EXPORTED_SCHEMA_VERSION = 15

/**
 * Versions 1-14, which shipped (or existed in dev builds) before schemas were exported and never had
 * Migrations. A device still on one of these is wiped and recreated on upgrade, the same as before
 * issue #417. Never add a version to this list from 15 upward: that is exactly the silent data
 * loss this rule exists to prevent.
 */
internal val VERSIONS_WITHOUT_MIGRATIONS: IntArray =
    // `until` excludes its upper bound, so this is 1, 2, ..., 14.
    (1 until FIRST_EXPORTED_SCHEMA_VERSION).toList().toIntArray()

/**
 * Every hand-written schema Migration, one per version step from [FIRST_EXPORTED_SCHEMA_VERSION]
 * upward (15 -> 16, 16 -> 17, ...). Empty while the database is still at version 15.
 */
internal val ALL_MIGRATIONS: Array<Migration> = arrayOf()

/**
 * Applies the app's migration rule to a database builder. Shared by [createDatabase] and the
 * migration tests, so the tests check the exact rule the app runs with.
 *
 * - Upgrades run the Migrations in [ALL_MIGRATIONS].
 * - Upgrades from a version in [VERSIONS_WITHOUT_MIGRATIONS] (1-14) wipe and recreate every table.
 * - Any other upgrade with no Migration (e.g. 15 -> 16 when none was written) throws an
 *   IllegalStateException when the database opens, instead of wiping the user's data.
 * - Downgrades (a database file from a newer app build) wipe and recreate every table, as before:
 *   there is no way to migrate down, and the only alternative is a crash on every launch.
 */
internal fun <T : RoomDatabase> RoomDatabase.Builder<T>.applyMigrationRule(): RoomDatabase.Builder<T> =
    // The `*` spreads an array into a vararg parameter, passing its elements one by one.
    addMigrations(*ALL_MIGRATIONS)
        .fallbackToDestructiveMigrationFrom(true, *VERSIONS_WITHOUT_MIGRATIONS)
        .fallbackToDestructiveMigrationOnDowngrade(dropAllTables = true)

/**
 * Builds the app's real [MageKnightBuddyDatabase] instance, backed by a file on disk.
 *
 * This is the one place production code constructs the database (tests build their own
 * instances instead), so any wiring that should apply everywhere - the driver, the migration
 * rule, the file name - lives here.
 */
fun createDatabase(context: Context): MageKnightBuddyDatabase =
    // Room.databaseBuilder returns a builder; each `.xyz(...)` call below configures one aspect
    // and returns the same builder, so the chain reads top-to-bottom as a list of settings
    // before `.build()` actually constructs the database.
    Room.databaseBuilder(context, MageKnightBuddyDatabase::class.java, "mageknightbuddy.db")
        // BundledSQLiteDriver runs Room's SQLite engine itself rather than relying on the
        // Android platform's built-in SQLite. Using the same driver in production and in
        // JVM unit tests keeps their behavior identical - see ADR-0003 for why tests need this.
        .setDriver(BundledSQLiteDriver())
        // Releases have shipped, so a schema change must keep the user's saved sessions and
        // scoring history: see applyMigrationRule and docs/design/workflow.md "Room schema changes".
        .applyMigrationRule()
        .build()
