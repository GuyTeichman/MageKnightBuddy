package com.guyteichman.mageknightbuddy.domain

/**
 * One drawn token recorded in the Enemy Picker's Draw Log (see `CONTEXT.md`'s "Draw Log"). Because
 * the picker holds an undefeated token *on the board* (out of both piles) and models no map, this
 * log is the *only* record of which enemy is still standing where - so entries are never removed,
 * only appended and flagged.
 *
 * [tokenId] points back into the [EnemyToken] catalogue (re-opening the entry shows that token's
 * full info). [batchId] groups tokens that were drawn together in one action (a stepper draw of
 * several, or - later - a multi-pile draw), so the UI can show them as one grouped entry.
 *
 * [defeated] tracks the drawn enemy's lifecycle (issue #251): a freshly drawn enemy is **on the
 * board** (`defeated = false`), held out of both the draw pile and the discard; it is marked
 * [defeated] once the player defeats it - the common reveal→defeat flow is a single tap - at which
 * point [EnemyPickerSession.setDefeated] moves it into its [TokenPile]'s discard (so it can later
 * be reshuffled on a Replenish). So unlike before #251, this flag is *not* a pure memory aid: it
 * governs whether the token is on the board or in the discard (ADR-0006, amended by #251). Its
 * free-text [note] ("keep, NE tile") is the accompanying memory aid. Kept as a plain domain data
 * class (no serialization annotations) per ADR-0001; the data layer has its own DTO mirror.
 *
 * [parentIndex] is set only for a **Summon Draw** child (see `CONTEXT.md`'s "Summon Draw"): the
 * chronological [EnemyPickerSession.drawLog] index of the summoner entry this token was drawn for.
 * A summoner can be re-engaged and re-summon a fresh child; every summon appends a new entry rather
 * than overwriting the old one (the log is append-only), so several entries can share one
 * [parentIndex] - [EnemyPickerSession.currentChildrenOf] resolves which of them is current (the
 * most recent shared [batchId]) rather than this field alone.
 *
 * [ephemeral] distinguishes the two kinds of child that both carry a [parentIndex] (issue #251): a
 * **true Summon-ability child** is `ephemeral = true` - it is discarded the instant it is drawn and
 * never independently defeated (it just fills the summoner's fight slot), so it goes straight to the
 * discard rather than on the board. A ruin **Enemies-With-Treasure** child reuses the same summon
 * machinery but is `ephemeral = false`: it is a real, independently-defeatable enemy that stays on
 * the board until beaten, exactly like a normal draw. Normal (parentless) draws are always
 * `ephemeral = false`.
 *
 * [possessedTokenId] is set only for an Apocalypse Dragon **possessed enemy** (see
 * docs/rules/apocalypse-dragon.md and `CONTEXT.md`'s "Possessed Enemy"): it names the
 * [PossessedToken] paired with this entry's circular [tokenId], so the two together render as one
 * composite enemy showing summed stats ([PossessedEnemy.combine]). The entry's [pile] stays the
 * *circular* enemy's colour pile - the possessed pile is drawn as a companion, not the entry's own
 * pile. `null` for every ordinary (non-possessed) draw, and for a possessed draw made while every
 * possessed token was already on the board (rulebook p.7). One composite is one entry: it is
 * defeated with a single [defeated] flag, never split into two rows.
 *
 * [possessedPaired] says the possessed token shares this entry's lifecycle (issue #419): it stands on
 * the board with the enemy and goes to the POSSESSED discard when the enemy is defeated or discarded
 * (and back on an undo). Every possessed draw since #419 sets it. It is `false` for an entry saved
 * before #419, whose possessed token was put in the discard at draw time - so
 * [EnemyPickerSession] never moves that token again.
 *
 * [discarded] is the *other* way a token leaves the board (issue #379): **discarded without being
 * defeated**. Enemies drawn at a dungeon, tomb or monastery that the player fails to defeat are
 * discarded, and the next visitor draws new ones (Ultimate Edition Rule Book p.10, Combat Outcomes
 * 3b). The token ends up in the same discard pile a defeated one does, but the Draw Log records that
 * it was *not* defeated. So an entry is in exactly one of three states - **on the board** (both flags
 * false), **defeated**, or **discarded** - and the two flags are never both true (checked in `init`).
 * It is a second flag rather than a reuse of [defeated] so that every existing reader of [defeated]
 * keeps meaning "defeated"; code that only needs "has this token left the board" reads [offBoard].
 * Set and cleared by [EnemyPickerSession.setDiscarded].
 */
data class DrawLogEntry(
    val tokenId: String,
    val pile: TokenPileId,
    val batchId: Long,
    val defeated: Boolean = false,
    val note: String = "",
    val parentIndex: Int? = null,
    val ephemeral: Boolean = false,
    val possessedTokenId: String? = null,
    val discarded: Boolean = false,
    val possessedPaired: Boolean = false,
) {
    init {
        // `require` throws IllegalArgumentException when its condition is false: an entry is never
        // both defeated and discarded-undefeated (see the class doc).
        require(!(defeated && discarded)) { "a Draw Log entry can't be both defeated and discarded: $this" }
    }

    /**
     * Whether this token has left the board - [defeated] or [discarded], either way now in (or
     * reshuffled out of) its pile's discard. A computed property (a `get()` in the class body), so it
     * isn't part of the data class's equals/copy and is never persisted.
     */
    val offBoard: Boolean get() = defeated || discarded
}
