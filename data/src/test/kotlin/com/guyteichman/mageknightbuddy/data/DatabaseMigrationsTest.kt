package com.guyteichman.mageknightbuddy.data

import androidx.room.Room
import androidx.room.migration.Migration
import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Rule

/**
 * Guards the "no destructive migrations from schema 15 onward" rule (issue #417): every schema
 * version from 15 up has a committed schema file and a Migration from the version before it, a
 * version-15 database keeps its rows, and versions 1-14 and downgrades are still wiped as before.
 * Bumping DATABASE_VERSION without a Migration fails three tests here (checked by hand at 16): the
 * missing-step check, and both version-15 tests, because the app's rule then throws on open
 * instead of wiping.
 *
 * To test a new Migration (say 15 -> 16), copy the pattern in
 * `a version 15 database keeps its rows when opened by the app`: `helper.createDatabase(15)`,
 * insert rows with plain SQL (DAOs only know the newest schema), close it, then call
 * `helper.runMigrationsAndValidate(16, listOf(MIGRATION_15_16))` and read the rows back.
 */
class DatabaseMigrationsTest {
    // Where the committed schema files live; data/build.gradle.kts passes this to the test JVM.
    private val schemaDirectory: Path = Path.of(System.getProperty("room.schemaDirectory"))

    // Room writes one folder per database class, named after its fully qualified class name.
    private val databaseSchemaFolder: File =
        schemaDirectory.resolve(MageKnightBuddyDatabase::class.java.name).toFile()

    private val dbFile: File = Files.createTempFile("test-migrations", ".db").toFile().also { it.delete() }

    // MigrationTestHelper builds a database file at any exported schema version straight from its
    // schema JSON, and can then run Migrations on it and check the result matches the next schema.
    // As a JUnit @Rule it also closes whatever it opened once each test ends.
    @get:Rule
    val helper = MigrationTestHelper(
        schemaDirectoryPath = schemaDirectory,
        databasePath = dbFile.toPath(),
        driver = BundledSQLiteDriver(),
        databaseClass = MageKnightBuddyDatabase::class,
    )

    @AfterTest
    fun tearDown() {
        dbFile.delete()
    }

    /** Opens [dbFile] the way the app does: same driver, same migration rule. */
    private fun openAsApp(): MageKnightBuddyDatabase =
        Room.databaseBuilder<MageKnightBuddyDatabase>(name = dbFile.absolutePath)
            .setDriver(BundledSQLiteDriver())
            .applyMigrationRule()
            .build()

    /** Creates a bare SQLite file at [version] holding one unrelated table with one row. */
    private fun createRawDatabaseAtVersion(version: Int) {
        val connection: SQLiteConnection = BundledSQLiteDriver().open(dbFile.absolutePath)
        connection.execSQL("CREATE TABLE legacy_table (id INTEGER PRIMARY KEY)")
        connection.execSQL("INSERT INTO legacy_table (id) VALUES (1)")
        connection.execSQL("PRAGMA user_version = $version")
        connection.close()
    }

    @Test
    fun `missingMigrationSteps lists a version step that has no Migration`() {
        // Checks the checker itself: pretend the code were at version 17 with only 15 -> 16 written.
        val only15To16 = object : Migration(15, 16) {}

        assertEquals(listOf(16 to 17), missingMigrationSteps(upTo = 17, migrations = listOf(only15To16)))
    }

    @Test
    fun `every version step from 15 up to the current version has a Migration`() {
        assertEquals(
            emptyList(),
            missingMigrationSteps(upTo = DATABASE_VERSION, migrations = ALL_MIGRATIONS.toList()),
            "Each schema version bump needs a Migration in ALL_MIGRATIONS (Database.kt); " +
                "without one the app would throw on upgrade. See docs/design/workflow.md \"Room schema changes\".",
        )
    }

    @Test
    fun `every schema version from 15 up to the current version has a committed schema file`() {
        for (version in FIRST_EXPORTED_SCHEMA_VERSION..DATABASE_VERSION) {
            val schemaFile = File(databaseSchemaFolder, "$version.json")
            assertTrue(schemaFile.isFile, "Missing schema file $schemaFile - build once and commit it.")
            // The file's own recorded version must match its name.
            val recordedVersion = Json.parseToJsonElement(schemaFile.readText())
                .jsonObject.getValue("database").jsonObject.getValue("version").jsonPrimitive.int
            assertEquals(version, recordedVersion)
        }
    }

    @Test
    fun `no schema file is newer than the version the code is at`() {
        val exportedVersions = databaseSchemaFolder.listFiles().orEmpty()
            .mapNotNull { it.name.removeSuffix(".json").toIntOrNull() }

        assertEquals(DATABASE_VERSION, exportedVersions.max())
    }

    @Test
    fun `only versions 1 to 14 may be wiped on upgrade`() {
        assertEquals((1..14).toList(), VERSIONS_WITHOUT_MIGRATIONS.toList())
    }

    @Test
    fun `a version 15 database keeps its rows when opened by the app`() = runTest {
        // Built from the committed 15.json, not from the entities: if that file ever stopped
        // matching what v1.2.0-beta devices have, Room's identity check would fail the open below.
        val connection = helper.createDatabase(15)
        connection.execSQL("INSERT INTO favorite_sites (siteId) VALUES ('keep')")
        connection.close()

        val database = openAsApp()
        try {
            assertEquals(listOf("keep"), database.favoriteSiteDao().getAllOnce())
        } finally {
            database.close()
        }
    }

    @Test
    fun `a version 15 database migrates to the current version and matches its schema`() {
        // Runs every Migration from 15 up to the current version and checks the resulting tables
        // and columns against the current schema file. Trivial while the code is still at 15; it
        // starts checking real Migrations from the first bump on.
        helper.createDatabase(FIRST_EXPORTED_SCHEMA_VERSION).close()

        helper.runMigrationsAndValidate(DATABASE_VERSION, ALL_MIGRATIONS.toList()).close()
    }

    @Test
    fun `a database from before version 15 is wiped and recreated as before`() = runTest {
        createRawDatabaseAtVersion(14)

        val database = openAsApp()
        try {
            assertEquals(emptyList(), database.favoriteSiteDao().getAllOnce())
            assertFalse(tableExists("legacy_table"), "dropAllTables should remove every old table")
        } finally {
            database.close()
        }
    }

    @Test
    fun `a database from a newer app version is wiped on downgrade`() = runTest {
        createRawDatabaseAtVersion(DATABASE_VERSION + 1)

        val database = openAsApp()
        try {
            assertEquals(emptyList(), database.favoriteSiteDao().getAllOnce())
            assertFalse(tableExists("legacy_table"))
        } finally {
            database.close()
        }
    }

    /** True if a table named [name] exists in [dbFile] (read over a second, plain connection). */
    private fun tableExists(name: String): Boolean {
        val connection = BundledSQLiteDriver().open(dbFile.absolutePath)
        try {
            return connection.prepare("SELECT name FROM sqlite_master WHERE type = 'table' AND name = ?").use {
                it.bindText(1, name)
                it.step()
            }
        } finally {
            connection.close()
        }
    }
}

/**
 * The version steps from [FIRST_EXPORTED_SCHEMA_VERSION] up to [upTo] (as `from to to` pairs) that
 * no Migration in [migrations] covers.
 */
private fun missingMigrationSteps(upTo: Int, migrations: List<Migration>): List<Pair<Int, Int>> =
    (FIRST_EXPORTED_SCHEMA_VERSION until upTo)
        .map { from -> from to from + 1 }
        .filter { (from, to) -> migrations.none { it.startVersion == from && it.endVersion == to } }
