package com.guyteichman.mageknightbuddy.data

/**
 * Generic engine behind a single-slot ("one row, always overwritten") autosave repository, shared
 * by the Dummy Player tab's 3 session types (Dummy Player, Volkare, Proxy Player - see GitHub
 * issue #151). Knows nothing about Room, a specific Dao type, or any domain type: [upsert]/[get]/
 * [getUpdatedAt] are bound method references off a concrete Dao (e.g. `dao::upsert`), and
 * [toEntity]/[toDomain] are that session type's own mapper extension functions (e.g.
 * [DummyPlayerSession.toEntity]/[DummyPlayerSessionEntity.toDomain]) - passing these in as plain
 * lambdas/method references means this class never needs a shared Dao interface, so it adds zero
 * dependency on how Room's code generation handles generic `@Dao` supertypes.
 *
 * @param TDomain the plain-Kotlin domain session type (e.g. [DummyPlayerSession])
 * @param TEntity the Room entity type it's persisted as (e.g. [DummyPlayerSessionEntity])
 */
class SingleSlotAutosaveRepository<TDomain, TEntity>(
    private val upsert: suspend (TEntity) -> Unit,
    private val get: suspend () -> TEntity?,
    private val getUpdatedAt: suspend () -> Long?,
    private val toEntity: TDomain.(updatedAt: Long) -> TEntity,
    private val toDomain: TEntity.() -> TDomain,
) {
    /** Autosaves [session], overwriting whatever was previously saved. [updatedAt] defaults to "now". */
    suspend fun save(session: TDomain, updatedAt: Long = System.currentTimeMillis()) {
        upsert(session.toEntity(updatedAt))
    }

    /**
     * Loads the autosaved session, or `null` if nothing has been saved yet *or* the saved row can't
     * be read by this build (saved by a newer version, or corrupt - issue #392). The unreadable row
     * itself is left in the database untouched, so a later build that understands it can still
     * load it; it is only replaced if the user starts a new session in this slot. Use
     * [hasUnreadableSave] to tell the two `null` cases apart.
     */
    suspend fun restore(): TDomain? = get()?.let { entity -> decodeOrNull { entity.toDomain() } }

    /**
     * Reads just the last save's timestamp, or `null` if nothing has been saved yet or the saved
     * row is unreadable (see [restore]). The second case matters for the Dummy Player tab's
     * "Restore Game", which resumes whichever slot has the newest timestamp: an unreadable slot
     * must not win that comparison and land the player on a session that can never load.
     */
    suspend fun updatedAt(): Long? {
        val timestamp = getUpdatedAt() ?: return null
        // Only decodes when a row exists; `takeIf` returns the timestamp if the check passes, else null.
        return timestamp.takeIf { restore() != null }
    }

    /**
     * Whether a row exists in this slot that this build can't read (see [restore]). Lets a screen
     * that would otherwise create and save a fresh session on open (the Enemy Picker) hold off,
     * so merely opening the tab doesn't overwrite a newer build's save.
     */
    suspend fun hasUnreadableSave(): Boolean {
        val entity = get() ?: return false
        return decodeOrNull { entity.toDomain() } == null
    }
}
