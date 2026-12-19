package com.guyteichman.mageknightbuddy.data

import kotlinx.serialization.json.Json

/**
 * The one [Json] configuration every Room mapper uses for its JSON columns (session logs, decks,
 * scoring inputs, the Enemy Picker's piles and Draw Log, ...). Issue #392.
 *
 * `ignoreUnknownKeys = true`: a row may have been written by a *newer* build that added an optional
 * field (e.g. a Volkare Frenzy event's `cityRevealed`, which crashed an older build at startup).
 * Every field this build has must still be present or have a default, so dropping the extra key
 * loses only what this build couldn't use anyway. The trade-off: if this build later re-saves that
 * session, the extra key is gone from the row. Losing one newer-only detail beats a launch crash.
 *
 * Encoding is unchanged: `ignoreUnknownKeys` only affects decoding, so rows this build writes are
 * byte-identical to what the bare default `Json` wrote before.
 *
 * Not used by [BackupCodec]: a backup file has its own `formatVersion` stamp, and its strict parse
 * deliberately rejects unknown keys (see [BackupCodec.decode]).
 */
internal val PersistedJson: Json = Json { ignoreUnknownKeys = true }

/**
 * Runs [decode] (one saved row's entity -> domain conversion) and returns `null` instead of throwing
 * if the row can't be read by this build: an unknown scenario id (`NoSuchElementException` from
 * `Scenario.fromId`), an unknown enum name (`IllegalArgumentException` from `valueOf`), an unknown
 * sealed subtype or malformed JSON (`SerializationException`), or a domain `restore(...)` check that
 * rejects the decoded state. Issue #392: one unreadable row must never crash the app.
 *
 * `inline` means the lambda's body is pasted in at each call site (no extra object), which is the
 * usual Kotlin idiom for small higher-order helpers like this one. Catching `Exception` broadly is
 * deliberate: [decode] does no I/O and isn't a suspend call, so the only things it can throw are
 * "this row isn't readable" failures - there's no cancellation or I/O error to accidentally swallow.
 */
internal inline fun <T> decodeOrNull(decode: () -> T): T? = try {
    decode()
} catch (e: Exception) {
    null
}
