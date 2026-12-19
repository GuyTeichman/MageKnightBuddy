package com.guyteichman.mageknightbuddy.data

import com.guyteichman.mageknightbuddy.domain.ScoringSession
import java.time.Instant
import kotlinx.serialization.SerializationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Encodes and decodes the app's scoring history to/from the versioned JSON string that gets
 * written to (and read back from) a user-chosen backup file (issue #121, ADR-0009). Pure and
 * Android-free so it's unit-testable on the JVM; the actual file I/O - opening the SAF `Uri` via
 * a `ContentResolver` - lives in the app module, which just hands strings to and from this codec.
 */
object BackupCodec {
    /**
     * The backup format version this build writes, and the newest it can read. Bump only on a
     * breaking change to [BackupDocument]'s shape; [decode] refuses any file whose formatVersion
     * exceeds this, so a backup from a newer app is never silently mis-parsed onto an older one.
     *
     * Bumped 1 -> 2: added [BackupDocument.favoriteSiteIds] (issue #236). It's an additive field with
     * an empty default, so *this* build reads an old v1 file fine (missing key -> no favorites); the
     * bump exists so an *older* build cleanly reports a v2 file as UnsupportedVersion instead of
     * choking on the unknown key (its strict parser rejects unknown fields - see [decode]).
     *
     * Bumped 2 -> 3: added `unusedFactionTokens` to every Fame-bearing [ScoringInputDto] variant
     * (issue #377). Same reasoning: it defaults to 0, so this build reads v1/v2 files fine, and the
     * bump makes an older build report a v3 file as UnsupportedVersion instead of Malformed.
     *
     * Bumped 3 -> 4: added the Solo Blitz scenario - a new `solo_blitz` [ScoringInputDto] variant
     * and scenario id (issue #382). Same reasoning again: this build reads v1-v3 files unchanged,
     * and an older build that meets a Solo Blitz record (unknown type tag) reports UnsupportedVersion
     * ("update the app") rather than Malformed. A new scenario gets a bump like a new field does.
     *
     * Bumped 4 -> 5: added `questPoints` (Greatest Quester) to the 11 Fame-bearing
     * [ScoringInputDto] variants that lacked it (issue #420). Same reasoning as 2 -> 3: it defaults
     * to 0, so this build reads v1-v4 files fine, and an older build reports a v5 file as
     * UnsupportedVersion instead of Malformed.
     */
    const val FORMAT_VERSION = 5

    // Compact (not pretty-printed) so the on-disk format is stable and byte-exactly testable;
    // kotlinx.serialization emits object keys in declaration order deterministically. The bare
    // default Json is also strict (unknown keys fail), which is what routes a foreign file to
    // Malformed below rather than being silently accepted.
    //
    // Deliberately NOT PersistedJson's ignoreUnknownKeys (issue #392): restore *replaces* all local
    // history, so silently dropping a newer file's extra fields would be quiet data loss. A backup
    // carries a formatVersion stamp for exactly this - an additive change bumps FORMAT_VERSION and
    // an older build reports UnsupportedVersion; anything else unknown refuses the whole file
    // (Malformed) and leaves local data untouched. Either way, decode never throws.
    private val json = Json

    // A lenient reader used only to sniff the formatVersion out of an otherwise-unknown document
    // before the strict parse. ignoreUnknownKeys matters: a *newer* backup may have added fields the
    // strict parser would choke on, but we still want to read its version so it's reported as
    // UnsupportedVersion (the whole point of the stamp) rather than being mistaken for Malformed.
    private val versionProbe = Json { ignoreUnknownKeys = true }

    /** Just enough of a [BackupDocument] to read its version before committing to a full parse. */
    @Serializable
    private class VersionEnvelope(val formatVersion: Int)

    /**
     * Serializes [sessions] and the favorited-site ids [favoriteSiteIds] into a [FORMAT_VERSION]
     * backup document stamped with [exportedAt] (issue #236 added the favorites payload).
     */
    fun encode(sessions: List<ScoringSession>, favoriteSiteIds: List<String>, exportedAt: Instant): String {
        val document = BackupDocument(
            formatVersion = FORMAT_VERSION,
            exportedAtEpochMillis = exportedAt.toEpochMilli(),
            records = sessions.map { it.toBackupRecord() },
            favoriteSiteIds = favoriteSiteIds,
        )
        return json.encodeToString(document)
    }

    /**
     * Parses [text] back into scoring sessions without ever throwing: the caller inspects the
     * returned [BackupDecodeResult] and must not touch local data unless it is
     * [BackupDecodeResult.Success]. Not valid backup JSON -> [BackupDecodeResult.Malformed];
     * a formatVersion newer than [FORMAT_VERSION] -> [BackupDecodeResult.UnsupportedVersion];
     * a record naming an unknown scenario/knight/outcome -> [BackupDecodeResult.Malformed].
     */
    fun decode(text: String): BackupDecodeResult {
        // Sniff the version first, leniently (see versionProbe) - so a newer file that added fields
        // still parses far enough to report its version instead of failing the strict parse below.
        // A failure here means it isn't a backup document at all. decodeFromString throws
        // SerializationException for shape/JSON errors and IllegalArgumentException for some inputs.
        val version = try {
            versionProbe.decodeFromString<VersionEnvelope>(text).formatVersion
        } catch (e: SerializationException) {
            return BackupDecodeResult.Malformed
        } catch (e: IllegalArgumentException) {
            return BackupDecodeResult.Malformed
        }

        if (version > FORMAT_VERSION) {
            return BackupDecodeResult.UnsupportedVersion(version)
        }

        // The version is one this build understands, so now strict-parse the whole document (where
        // unknown keys genuinely mean a malformed same-version file, not a newer format).
        val document = try {
            json.decodeFromString<BackupDocument>(text)
        } catch (e: SerializationException) {
            return BackupDecodeResult.Malformed
        } catch (e: IllegalArgumentException) {
            return BackupDecodeResult.Malformed
        }

        // The envelope parsed, but a record can still name a scenario/knight/outcome this build
        // doesn't know - treat that as a malformed file too, so a bad record can never crash the
        // restore or leave it half-applied. Knight/Outcome.valueOf throw IllegalArgumentException;
        // Scenario.fromId (backed by entries.first {}) throws NoSuchElementException.
        return try {
            BackupDecodeResult.Success(document.records.map { it.toDomain() }, document.favoriteSiteIds)
        } catch (e: IllegalArgumentException) {
            BackupDecodeResult.Malformed
        } catch (e: NoSuchElementException) {
            BackupDecodeResult.Malformed
        }
    }
}

/**
 * The result of [BackupCodec.decode]. Modeling the failure cases as data (instead of throwing)
 * is what lets the restore flow decide what to do - and, crucially, never wipe local records -
 * unless decoding actually produced [Success].
 */
sealed interface BackupDecodeResult {
    /**
     * The file decoded cleanly into [sessions] and [favoriteSiteIds] (either may be empty). A pre-v2
     * backup carries no favorites, so [favoriteSiteIds] is empty for it (issue #236).
     */
    data class Success(
        val sessions: List<ScoringSession>,
        val favoriteSiteIds: List<String>,
    ) : BackupDecodeResult

    /** The file wasn't a valid backup document (bad JSON, wrong shape, or an unknown enum name). */
    data object Malformed : BackupDecodeResult

    /** The file's [version] is newer than [BackupCodec.FORMAT_VERSION], so it can't be trusted. */
    data class UnsupportedVersion(val version: Int) : BackupDecodeResult
}
