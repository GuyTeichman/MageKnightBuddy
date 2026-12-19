package com.guyteichman.mageknightbuddy.domain

/**
 * Immutable snapshot of the Enemy Picker's state (see `CONTEXT.md`'s "Enemy Picker"): the live
 * [piles], the [drawLog], and the two config choices that shape them - the [tokenSet] (which
 * expansions' tokens are in play) and [drawWithReplacement]. The app is authoritative over both the
 * randomness and what is left in each pile, so this whole object is persisted for the length of a
 * game (ADR-0006); it models no map.
 *
 * A drawn token follows the pile-correct three-state lifecycle of issue #251: **in-pile → on-board
 * → discarded**. Drawing removes it from the draw pile and holds it **on the board** (out of both
 * piles, tracked only by its [DrawLogEntry]); [setDefeated] then moves it into that pile's discard
 * when it is defeated. Only the discard is reshuffled on a Replenish, so an undefeated token is
 * never re-drawn. On-board is *derived* from [drawLog] (undefeated, non-ephemeral entries), keeping
 * the log the sole record of what is standing where; the pile itself stores only the draw pile and
 * the discard. The one exception is an **ephemeral** Summon child ([DrawLogEntry.ephemeral]), which
 * is discarded the instant it is drawn (it never sits on the board).
 *
 * A token can leave the board two ways, both into its pile's discard: **defeated** ([setDefeated]) or
 * **discarded without being defeated** ([setDiscarded], issue #379 - undefeated enemies at a dungeon,
 * tomb or monastery, rulebook p.10 step 3b). The Draw Log records which one happened.
 *
 * A possessed enemy's **possessed token** stays paired with its circular enemy (issue #419): it stands
 * on the board while the enemy does, goes to the POSSESSED discard when the enemy is defeated or
 * discarded, and comes back when that is undone. Entries saved before #419 had their possessed token
 * discarded at draw time; they carry [DrawLogEntry.possessedPaired] = false and their possessed token
 * is never moved again (see [possessedFollows]).
 *
 * Follows the same shape as [VolkareSession]/[DummyPlayerSession]: a private constructor with a
 * companion-object [start]/[restore] pair, and every mutating method ([draw], [setDefeated],
 * [setDiscarded], [reset]) returns a **new** session rather than mutating this one. Randomness is always injected
 * (`shuffle`) so tests are deterministic, mirroring [VolkareSession.start]'s explicit `deckOrder`.
 */
data class EnemyPickerSession private constructor(
    val tokenSet: Set<Expansion>,
    val drawWithReplacement: Boolean,
    val piles: Map<TokenPileId, TokenPile>,
    val drawLog: List<DrawLogEntry>,
) {
    /**
     * Draws from one or more piles in a single action - [draws] maps each requested
     * [TokenPileId] to how many tokens to take from it - returning a new session with every
     * touched pile and [drawLog] updated. Every new [DrawLogEntry] across every pile shares one
     * [batchId], so the UI can group a whole multi-pile (or multi-count single-pile) draw as one
     * batch. A single-pile draw is just the degenerate case of a one-entry [draws] map.
     *
     * Piles are drawn from in [TokenPileId.entries] order (not [draws]' own iteration order) so
     * [drawLog] insertion order - and therefore display order - is deterministic regardless of how
     * the caller built the map; that enum order is itself the rulebook's enemy difficulty order.
     *
     * Without replacement (the rules-correct default): each draw takes the top of that pile's draw
     * pile and holds it **on the board** - out of both piles until it is defeated (issue #251), not
     * moved to the discard. If the draw pile is empty when a token is needed, the pile **Replenishes**
     * first (its discard is `shuffle`d into a new draw pile - see `CONTEXT.md`); if the discard is
     * *also* empty (everything drawn is still on the board), the pile is genuinely empty and this
     * throws. With replacement: each draw picks a `shuffle`-randomised token but leaves the pile
     * untouched, so piles never deplete and no discard accumulates. Both rules apply independently
     * per pile, even within one multi-pile batch - one pile replenishing has no effect on any other.
     *
     * [shuffle] is the injected randomness (default: a real shuffle); it is used both to Replenish
     * and to pick under replacement. Draws never touch a pile absent from [draws], and never touch
     * existing [drawLog] entries' flags.
     *
     * When [possessed] is true this is an Apocalypse Dragon **possessed** draw: every circular enemy
     * drawn is paired with one token pulled from the [TokenPileId.POSSESSED] pile (recorded on the
     * entry's [DrawLogEntry.possessedTokenId]), so each drawn enemy is a composite possessed enemy.
     * [draws] may then only name colour piles - never [TokenPileId.RUIN] or [TokenPileId.POSSESSED].
     * The circular enemy is held **on the board** like any draw (issue #251, tracked by its entry),
     * and so is its possessed token (issue #419): it leaves the POSSESSED draw pile but enters no
     * discard until the enemy is defeated or discarded, and the entry is marked
     * [DrawLogEntry.possessedPaired]. The POSSESSED pile replenishes like any other. If every possessed
     * token is on the board (draw pile and discard both empty), the enemy is drawn without one -
     * `possessedTokenId = null` - per the rulebook's "if all possessed enemy tokens are in use, do not
     * place a possessed enemy token" (Apocalypse Dragon rulebook p.7). See docs/rules/apocalypse-dragon.md.
     */
    fun draw(
        draws: Map<TokenPileId, Int>,
        batchId: Long = System.currentTimeMillis(),
        possessed: Boolean = false,
        shuffle: (List<String>) -> List<String> = { it.shuffled() },
    ): EnemyPickerSession {
        require(draws.isNotEmpty()) { "draws must not be empty" }
        require(draws.values.all { it >= 1 }) { "every requested count must be >= 1, was $draws" }
        // A possessed draw pairs each *circular* enemy with a possessed token, so it may only target
        // the colour piles - never RUIN (a ruin is not an enemy) or POSSESSED (that pile is the
        // companion, never a primary draw target). See docs/rules/apocalypse-dragon.md.
        require(!possessed || draws.keys.none { it == TokenPileId.RUIN || it == TokenPileId.POSSESSED }) {
            "a possessed draw can only target circular enemy piles, was $draws"
        }

        var updatedPiles = piles
        val newEntries = ArrayList<DrawLogEntry>()

        // TokenPileId.entries (not draws.keys) fixes the order - see the KDoc above.
        for (pileId in TokenPileId.entries) {
            val count = draws[pileId] ?: continue
            // `getValue` throws a clear error if the pile id isn't one this session was built with,
            // rather than silently returning null.
            var pile = updatedPiles.getValue(pileId)

            repeat(count) {
                // discardImmediately = false: a normal draw holds the token on the board (issue #251).
                val (drawnId, next) = drawOneFrom(pileId, pile, shuffle, discardImmediately = false)
                pile = next
                // For a possessed draw, pair this circular enemy with a token drawn from the
                // POSSESSED pile (its own draw/replenish rules), recording its id on the entry so the
                // pair renders as one composite. POSSESSED is a different map key than the colour
                // pile we write back after the loop, so updating it here in-place is safe.
                //
                // discardImmediately = false: the possessed token stands on the board with its enemy
                // (issue #419) and follows it off the board in [setDefeated] / [setDiscarded].
                val possessedPile = if (possessed) updatedPiles.getValue(TokenPileId.POSSESSED) else null
                // All possessed tokens on the board -> nothing to pair (rulebook p.7, see KDoc above).
                val allInUse = possessedPile != null && !drawWithReplacement &&
                    possessedPile.drawPile.isEmpty() && possessedPile.discardPile.isEmpty()
                val possessedTokenId = if (possessedPile != null && !allInUse) {
                    val (pid, possessedNext) = drawOneFrom(TokenPileId.POSSESSED, possessedPile, shuffle, discardImmediately = false)
                    updatedPiles = updatedPiles + (TokenPileId.POSSESSED to possessedNext)
                    pid
                } else {
                    null
                }
                newEntries += DrawLogEntry(
                    tokenId = drawnId, pile = pileId, batchId = batchId, possessedTokenId = possessedTokenId,
                    possessedPaired = possessedTokenId != null,
                )
            }

            // `updatedPiles + (pileId to pile)` returns a new map with just this pile replaced -
            // every other pile (including ones already updated earlier in this loop) is kept.
            updatedPiles = updatedPiles + (pileId to pile)
        }

        return copy(piles = updatedPiles, drawLog = drawLog + newEntries)
    }

    /**
     * The **Summon Draw** action (see `CONTEXT.md`'s "Summon Draw"): draws one token from each pile
     * in [pileIds] - a summoner token's own `EnemyAttack.summons` piles, resolved by the caller from
     * the catalogue, since this session never looks up [EnemyToken] itself (same separation [draw]
     * keeps). Every new entry is tagged [DrawLogEntry.parentIndex] = [parentIndex] (the summoner's
     * own chronological [drawLog] index) and shares one [batchId], so multiple summon slots on one
     * token are drawn and discarded together, matching the rulebook.
     *
     * A summoner can be re-engaged and summoned again - each call appends a *new* set of entries
     * rather than replacing the old ones (the log stays append-only, like [setDefeated]); the
     * previous children remain in [drawLog] but are superseded - see [currentChildrenOf].
     *
     * [ephemeral] distinguishes the two callers of this machinery (issue #251). `true` (the default,
     * for a real **Summon ability**): the child is discarded the instant it is drawn - it just fills
     * the summoner's fight slot and is never independently defeated - so it goes straight to the
     * discard, exactly the pre-#251 behaviour. `false` (for a ruin **Enemies-With-Treasure** draw):
     * the child is a real, independently-defeatable enemy, so it is held **on the board** like a
     * normal [draw] until the player defeats it. The flag is recorded on each child's
     * [DrawLogEntry.ephemeral] so restore and [setDefeated] treat it consistently.
     *
     * Reuses the same per-pile draw/replenish rules [draw] uses (with/without replacement), via the
     * shared [drawOneFrom] helper.
     */
    fun summon(
        parentIndex: Int,
        pileIds: List<TokenPileId>,
        ephemeral: Boolean = true,
        batchId: Long = System.currentTimeMillis(),
        shuffle: (List<String>) -> List<String> = { it.shuffled() },
    ): EnemyPickerSession {
        require(parentIndex in drawLog.indices) { "parentIndex $parentIndex is out of range" }
        require(pileIds.isNotEmpty()) { "pileIds must not be empty" }

        var updatedPiles = piles
        val newEntries = ArrayList<DrawLogEntry>()
        for (pileId in pileIds) {
            // An ephemeral summon child discards on draw; a ruin enemy child is held on the board.
            val (drawnId, next) = drawOneFrom(pileId, updatedPiles.getValue(pileId), shuffle, discardImmediately = ephemeral)
            newEntries += DrawLogEntry(tokenId = drawnId, pile = pileId, batchId = batchId, parentIndex = parentIndex, ephemeral = ephemeral)
            updatedPiles = updatedPiles + (pileId to next)
        }

        return copy(piles = updatedPiles, drawLog = drawLog + newEntries)
    }

    /**
     * The [drawLog] indices of the *current* Summon Draw children of the entry at [parentIndex] -
     * the entries whose [DrawLogEntry.parentIndex] points here, filtered down to the most recent
     * shared [DrawLogEntry.batchId] among them (a re-summon appends a whole new batch rather than
     * replacing the old one - see [summon]). Empty if this entry has never been summoned from.
     */
    fun currentChildrenOf(parentIndex: Int): List<Int> {
        val children = drawLog.withIndex().filter { it.value.parentIndex == parentIndex }
        val latestBatchId = children.maxOfOrNull { it.value.batchId } ?: return emptyList()
        return children.filter { it.value.batchId == latestBatchId }.map { it.index }
    }

    /**
     * Draws one token from [pile] (named [pileId] only for its error messages), following the same
     * with/without-replacement rules [draw] and [summon] both need. With replacement: samples a token
     * and leaves [pile] untouched. Without: replenishes from a shuffled discard if the draw pile just
     * ran out, then removes the drawn token from the draw pile.
     *
     * [discardImmediately] decides where the drawn token goes (issue #251): `false` (a normal [draw]
     * or a ruin enemy) holds it **on the board** - removed from the draw pile but added to neither
     * pile - so it can't be re-drawn while it stands; `true` (an ephemeral [summon] child) moves it
     * straight to the discard, the pre-#251 behaviour. Returns the drawn token id alongside the
     * [pile] state after the draw.
     */
    private fun drawOneFrom(
        pileId: TokenPileId,
        pile: TokenPile,
        shuffle: (List<String>) -> List<String>,
        discardImmediately: Boolean,
    ): Pair<String, TokenPile> {
        if (drawWithReplacement) {
            require(pile.drawPile.isNotEmpty()) { "pile $pileId has no tokens to draw" }
            return shuffle(pile.drawPile).first() to pile
        }

        // Replenish if the draw pile is empty on entry: reshuffle the discard into a new draw pile.
        // If the discard is *also* empty, everything drawn is on the board - the pile is genuinely
        // empty and cannot be drawn (issue #251's new edge case; the UI disables the draw for it).
        val replenished = if (pile.drawPile.isEmpty()) {
            require(pile.discardPile.isNotEmpty()) { "pile $pileId is completely empty" }
            TokenPile(drawPile = shuffle(pile.discardPile), discardPile = emptyList())
        } else {
            pile
        }
        val drawnId = replenished.drawPile.first()
        val afterDraw = if (discardImmediately) {
            // Ephemeral summon child: to the discard immediately.
            TokenPile(drawPile = replenished.drawPile.drop(1), discardPile = replenished.discardPile + drawnId)
        } else {
            // On the board: only leaves the draw pile; added to neither pile until defeated.
            TokenPile(drawPile = replenished.drawPile.drop(1), discardPile = replenished.discardPile)
        }
        // Eager **Replenish** (issue #231, adapted for #251): the moment a draw empties the draw pile,
        // reshuffle the discard back so the pile never rests at 0 while it still has discardable
        // tokens - but *only* if the discard is non-empty. If both are empty (all drawn tokens are on
        // the board), the pile is legitimately empty and is left that way.
        val next = if (afterDraw.drawPile.isEmpty() && afterDraw.discardPile.isNotEmpty()) {
            TokenPile(drawPile = shuffle(afterDraw.discardPile), discardPile = emptyList())
        } else {
            afterDraw
        }
        return drawnId to next
    }

    /**
     * Sets the [defeated] flag and free-text [note] on the [drawLog] entry at [index] (chronological
     * order, since the log is append-only) - the one-tap Defeat action, and its inverse (for a
     * faction reward token this same action is "Spend"). [note] replaces the entry's note; like
     * [setDiscarded]'s, it defaults to the current one, so a one-tap Defeat / Spend keeps it (issue
     * #399) - pass `""` explicitly to clear it. Since issue #251 this is **not** a pure
     * memory aid: defeating an on-board token moves it into its pile's discard, and un-defeating
     * pulls it back out, so a Replenish reshuffles exactly the defeated tokens.
     *
     * The pile move is skipped - only the flag/note change - in the two cases where there is no
     * accumulated pile state to move the token in: under [drawWithReplacement] (piles never deplete
     * and no discard accumulates, so the flag is a memory aid again), and for an ephemeral Summon
     * child (already discarded when drawn, and never independently defeated). Stays pure (no
     * `shuffle`), so it is cleanly reversible.
     *
     * Un-defeat pulls the token back on the board from wherever it physically is: the discard if it's
     * still there, otherwise the draw pile (it may have been reshuffled back by a Replenish). If its
     * copy is gone - reshuffled out *and* re-drawn, so the copy now in the pile (if any) belongs to a
     * newer entry for the same token (issue #345, see [canUndefeat]) - un-defeat can't return it
     * without counting one physical token twice, so this is a **no-op** (the flag stays defeated).
     * [canUndefeat] reports that case up front so the UI can block the control rather than let it
     * silently do nothing.
     *
     * A **discarded** entry ([DrawLogEntry.discarded], issue #379 - see [setDiscarded]): defeating it
     * relabels it (sets [DrawLogEntry.defeated], clears [DrawLogEntry.discarded]) without moving any
     * token, since its token is already in the discard; un-defeating it changes only the note.
     *
     * **Ruin auto-resolve (issue #342).** When [index] is a ruin enemy - a non-ephemeral [summon]
     * child whose parent entry was drawn from [TokenPileId.RUIN] - its parent ruin follows it:
     * - A fresh defeat of the **last** undefeated enemy in the ruin's current batch
     *   ([currentChildrenOf]) also resolves the ruin (flag + RUIN discard, exactly like a manual
     *   Resolve), per the rulebook's "whoever defeats the last enemy removes the ruins token"
     *   (docs/rules/enemy-tokens.md).
     * - An un-defeat of one of those enemies un-resolves the ruin if it is resolved, **however it got
     *   resolved** (auto or the manual Resolve button): an enemy standing means the ruin isn't
     *   cleared. The ruin's own un-defeat follows the usual [canUndefeat] rule: if its token was
     *   re-drawn since (even if that newer ruin entry was resolved again and its token is back in the
     *   RUIN discard), the old ruin stays resolved while the enemy still returns to the board.
     *
     * Only real lifecycle transitions cascade - a note-only edit, a refused un-defeat, or a stale
     * (superseded) batch's child never touches the ruin. The ruin keeps its own note. Under
     * [drawWithReplacement] the cascade still flips the ruin's flag but, as above, moves no pile.
     *
     * A **possessed enemy** whose possessed token is paired with it ([possessedFollows], issue #419)
     * moves that token in step: a fresh defeat also puts it in the POSSESSED discard, and an
     * un-defeat pulls it back out of the POSSESSED discard or draw pile. The un-defeat is refused
     * (no-op) if *either* copy was reshuffled and re-drawn - see [canUndefeat].
     *
     * Fields touched: the entry's [DrawLogEntry.defeated], [DrawLogEntry.discarded] and
     * [DrawLogEntry.note]; that entry's pile in [piles] (discard and, for an un-defeat of a
     * reshuffled token, the draw pile); for a paired possessed enemy, the POSSESSED pile the same
     * way; and, via the ruin cascade above, the parent ruin's [DrawLogEntry.defeated] and RUIN pile.
     * Nothing else.
     */
    fun setDefeated(index: Int, defeated: Boolean = true, note: String = drawLog[index].note): EnemyPickerSession {
        val entry = drawLog[index]
        val updated = setDefeatedSingle(index, defeated, note)

        // Not a ruin enemy -> nothing else to update. `?: return` exits early when parentIndex is null.
        val parentIndex = entry.parentIndex ?: return updated
        if (entry.ephemeral || drawLog[parentIndex].pile != TokenPileId.RUIN) return updated
        // A child from a superseded batch no longer belongs to the ruin's current fight.
        if (index !in updated.currentChildrenOf(parentIndex)) return updated

        val ruin = updated.drawLog[parentIndex]
        val freshDefeat = defeated && !entry.defeated
        // `updated` still says defeated if the un-defeat was refused (token in neither pile).
        val realUndefeat = !defeated && entry.defeated && !updated.drawLog[index].defeated
        return when {
            // `all { ... }` is true only if every current child is defeated - this was the last one.
            freshDefeat && !ruin.defeated &&
                updated.currentChildrenOf(parentIndex).all { updated.drawLog[it].defeated } ->
                updated.setDefeatedSingle(parentIndex, defeated = true, note = ruin.note)
            // setDefeatedSingle itself no-ops if the ruin's token was re-drawn since (canUndefeat).
            realUndefeat && ruin.defeated ->
                updated.setDefeatedSingle(parentIndex, defeated = false, note = ruin.note)
            else -> updated
        }
    }

    /**
     * The single-entry body of [setDefeated]: flips the flag/note on the entry at [index] and moves
     * its token between the board and its pile's discard, with no ruin cascade. Split out so the
     * cascade can apply the very same rules to the parent ruin without recursing into itself.
     */
    private fun setDefeatedSingle(index: Int, defeated: Boolean, note: String): EnemyPickerSession {
        val entry = drawLog[index]

        // Refuse an un-defeat we can't honour (its copy was re-drawn), leaving flag + pile consistent.
        if (!defeated && entry.defeated && !drawWithReplacement && !entry.ephemeral && !canUndefeat(index)) {
            return this
        }

        // Defeating a *discarded* entry (issue #379) just relabels it: clear [DrawLogEntry.discarded]
        // so the entry is never both. Its token is already in the discard, so no pile move (below).
        val updatedEntry = entry.copy(defeated = defeated, discarded = entry.discarded && !defeated, note = note)
        // toMutableList().also { it[index] = ... } replaces one element without mutating the
        // original list (drawLog stays untouched; a fresh list is stored on the copy).
        val updatedLog = drawLog.toMutableList().also { it[index] = updatedEntry }

        // No pile effect for a replacement game or an ephemeral child - see the doc comment above.
        if (drawWithReplacement || entry.ephemeral) return copy(drawLog = updatedLog)

        // Which way (if any) the token crosses the board edge. A discarded entry being defeated is
        // a relabel only - its token is already in the discard - so it is neither.
        val leavesBoard = defeated && !entry.defeated && !entry.discarded
        val returnsToBoard = !defeated && entry.defeated
        // No lifecycle transition (e.g. a note-only edit): leave the piles alone.
        if (!leavesBoard && !returnsToBoard) return copy(drawLog = updatedLog)
        // The no-op guard above guarantees each copy being returned is still in its pile.
        return copy(piles = movePairedTokens(entry, leavesBoard), drawLog = updatedLog)
    }

    /**
     * Moves the token(s) of the [drawLog] entry [entry] across the board edge, returning the new
     * [piles]: when [leavesBoard], into the discard; otherwise back onto the board, out of the discard
     * if the copy is still there, else out of the draw pile (a Replenish reshuffled it back). Moves the
     * circular token in its own pile and, when [possessedFollows], the possessed token in the
     * POSSESSED pile - the one place [setDefeated] and [setDiscarded] share their pile moves. The
     * caller has already checked a returned copy is there ([holdsPileCopy]).
     */
    private fun movePairedTokens(entry: DrawLogEntry, leavesBoard: Boolean): Map<TokenPileId, TokenPile> {
        var updated = piles
        // `?.let` runs the block only when the pile exists, so an absent pile is simply skipped.
        piles[entry.pile]?.let { updated = updated + (entry.pile to it.moveAcrossBoardEdge(entry.tokenId, leavesBoard)) }
        if (possessedFollows(entry)) {
            // `!!` is safe: possessedFollows only holds for an entry with a possessedTokenId.
            piles[TokenPileId.POSSESSED]?.let {
                updated = updated + (TokenPileId.POSSESSED to it.moveAcrossBoardEdge(entry.possessedTokenId!!, leavesBoard))
            }
        }
        return updated
    }

    /**
     * One token crossing the board edge in this pile: [leavesBoard] appends [tokenId] to the discard;
     * otherwise one copy is removed from the discard if present, else from the draw pile.
     */
    private fun TokenPile.moveAcrossBoardEdge(tokenId: String, leavesBoard: Boolean): TokenPile = when {
        leavesBoard -> copy(discardPile = discardPile + tokenId)
        // removeAt(indexOf(...)) drops exactly one copy, leaving any other copies of the token.
        tokenId in discardPile -> copy(discardPile = discardPile.toMutableList().also { it.removeAt(it.indexOf(tokenId)) })
        else -> copy(drawPile = drawPile.toMutableList().also { it.removeAt(it.indexOf(tokenId)) })
    }

    /**
     * Whether the possessed token of [entry] shares its pile moves (issue #419): only for a possessed
     * enemy drawn since #419 ([DrawLogEntry.possessedPaired]), and never under [drawWithReplacement]
     * (no pile is ever moved there). A **legacy** possessed entry - saved before #419, its possessed
     * token already put in the POSSESSED discard at draw time - returns false, so its possessed token
     * is never moved a second time; only its circular token follows the defeat/discard.
     */
    private fun possessedFollows(entry: DrawLogEntry): Boolean =
        entry.possessedTokenId != null && entry.possessedPaired && !drawWithReplacement

    /**
     * Whether the [drawLog] entry at [index] can be **un-defeated** - returned to the board (issue
     * #251). True for anything that isn't a blocked un-defeat: a non-defeated entry (nothing to undo),
     * a [drawWithReplacement] game or ephemeral child (the flag is pure memory there), or a defeated
     * entry whose copy is still in its pile ([holdsPileCopy]). **False** when that copy was reshuffled
     * out and re-drawn - un-defeating would count one physical token twice. For a paired possessed
     * enemy (issue #419) its possessed token's copy must still be in the POSSESSED pile too. The UI
     * uses this to disable / warn on the un-defeat control instead of no-opping silently.
     */
    fun canUndefeat(index: Int): Boolean {
        val entry = drawLog[index]
        if (!entry.defeated || drawWithReplacement || entry.ephemeral) return true
        return holdsPileCopy(index)
    }

    /**
     * Whether the off-board (defeated or discarded) [drawLog] entry at [index] still has **its own**
     * copy of its token in its pile's draw or discard pile - the shared test behind [canUndefeat] and
     * [canUndiscard] (issue #345). For a possessed enemy whose possessed token follows it
     * ([possessedFollows], issue #419) the same count test must also pass for that token in the
     * POSSESSED pile.
     *
     * Copies of one token id are interchangeable, so this is count-based rather than tracking which
     * physical copy is which: if `n` copies of the id are in the pile, the `n` **newest** off-board
     * entries for that id own them, and any older off-board entry's copy was reshuffled and re-drawn
     * by a later entry. Checking only "is the id in the pile" (the pre-#345 rule) let an old entry
     * take the copy a newer entry had put there - e.g. a single-copy ruin, re-drawn and resolved
     * again, could be un-resolved through its old entry too. On-board and ephemeral entries hold no
     * pile copy, so they never count as a claim. Newest is by log index (the log is append-only, so
     * that is draw order); for a single-copy token that is exact, since each draw of it must come
     * after the previous holder left the board.
     */
    private fun holdsPileCopy(index: Int): Boolean {
        val entry = drawLog[index]
        val pile = piles[entry.pile] ?: return false
        // `count { ... }` returns how many elements match - here, copies of this id in each list.
        val copiesInPile = pile.drawPile.count { it == entry.tokenId } + pile.discardPile.count { it == entry.tokenId }
        // `drop(index + 1)` keeps only the entries drawn after this one.
        val newerClaims = drawLog.drop(index + 1).count {
            it.pile == entry.pile && it.tokenId == entry.tokenId && it.offBoard && !it.ephemeral
        }
        if (newerClaims >= copiesInPile) return false
        if (!possessedFollows(entry)) return true

        // The same count rule for the possessed token. Only paired entries hold a claim: a legacy
        // entry's token is older than any paired one (it was drawn before #419), so it never counts
        // as a newer claim.
        val possessedId = entry.possessedTokenId
        val possessedPile = piles[TokenPileId.POSSESSED] ?: return false
        val possessedCopies = possessedPile.drawPile.count { it == possessedId } + possessedPile.discardPile.count { it == possessedId }
        val newerPossessedClaims = drawLog.drop(index + 1).count {
            it.possessedTokenId == possessedId && possessedFollows(it) && it.offBoard
        }
        return newerPossessedClaims < possessedCopies
    }

    /**
     * How many tokens drawn from [pileId] are currently **on the board** - undefeated, non-ephemeral
     * [drawLog] entries for that pile (issue #251). Derived from the log rather than stored, since the
     * log is the sole record of what is still standing (ADR-0006); the UI shows this alongside a
     * pile's remaining-to-draw count. For [TokenPileId.POSSESSED] it counts the paired possessed tokens
     * standing under on-board possessed enemies (issue #419); legacy pre-#419 entries' tokens are
     * already in the discard, so they don't count.
     */
    fun onBoardCount(pileId: TokenPileId): Int =
        if (pileId == TokenPileId.POSSESSED) {
            // No entry is drawn *from* POSSESSED; its tokens stand under their paired enemies (#419).
            drawLog.count { it.possessedTokenId != null && it.possessedPaired && !it.offBoard }
        } else {
            // offBoard = defeated or discarded-undefeated (issue #379); either way it no longer stands.
            drawLog.count { it.pile == pileId && !it.offBoard && !it.ephemeral }
        }

    /**
     * Whether the [drawLog] entry at [index] is the kind of token that can be **discarded without
     * being defeated** (issue #379, [setDiscarded]) - independent of its current state. Ultimate
     * Edition Rule Book p.10, Combat Outcomes 3b: enemies drawn at a dungeon, tomb or monastery that
     * you fail to defeat are discarded. The picker models no map, so it can't check the site; it
     * allows any ordinary drawn enemy (a normal draw, including a summoner or a possessed enemy) and
     * refuses the tokens the rule can't apply to:
     * - a **ruin** token, and a ruin's own enemies (non-ephemeral [summon] children): undefeated ruin
     *   enemies stay face up on the space (3c), and the ruin token leaves only when they're all beaten;
     * - an ephemeral **Summon** child: already discarded the moment it was drawn;
     * - a **faction reward** token: it is held and spent, never fought.
     */
    fun canDiscard(index: Int): Boolean {
        val entry = drawLog[index]
        return !entry.ephemeral &&
            entry.parentIndex == null &&
            entry.pile != TokenPileId.RUIN &&
            !entry.pile.isFactionReward
    }

    /**
     * Sends the [drawLog] entry at [index] to its pile's discard **without marking it defeated**
     * (issue #379; [DrawLogEntry.discarded]), or with [discarded] = false takes that back. [note]
     * replaces the entry's note; it defaults to the current one, so a one-tap Discard keeps it.
     *
     * Discarding ([discarded] = true; throws if ![canDiscard]):
     * - an **on-board** entry: sets [DrawLogEntry.discarded] and moves its token into the pile's
     *   discard - the same place a defeat puts it, so a **Replenish** reshuffles it and a later draw
     *   can bring it back as a "new" enemy, as the rule says;
     * - a **defeated** entry: relabels it (clears [DrawLogEntry.defeated], sets
     *   [DrawLogEntry.discarded]); its token is already in the discard, so no pile move;
     * - an already-discarded entry: only the note changes.
     *
     * Un-discarding ([discarded] = false) a discarded entry clears the flag and pulls its token back
     * on the board - from the discard if it's still there, else from the draw pile (a Replenish
     * reshuffled it back). If its copy was reshuffled *and* re-drawn (issue #345), returning it would
     * count one physical token twice, so this is a **no-op** - [canUndiscard] reports that up front,
     * the same rule [canUndefeat] applies. Un-discarding an entry that isn't discarded only changes
     * the note.
     *
     * Under [drawWithReplacement] no pile is ever touched - only the flag and note change, just as
     * for [setDefeated]. A possessed enemy's paired possessed token moves with it (issue #419): into
     * the POSSESSED discard on a discard, back out on an un-discard (refused if either copy was
     * re-drawn, see [canUndiscard]). A legacy pre-#419 entry moves only its circular token
     * ([possessedFollows]).
     *
     * Fields touched: the entry's [DrawLogEntry.discarded], [DrawLogEntry.defeated] (cleared on the
     * relabel only) and [DrawLogEntry.note]; that entry's pile in [piles], and the POSSESSED pile for
     * a paired possessed enemy. Nothing else - no other entry, and no ruin cascade (ruins and their
     * enemies can't be discarded).
     */
    fun setDiscarded(index: Int, discarded: Boolean = true, note: String = drawLog[index].note): EnemyPickerSession {
        val entry = drawLog[index]
        require(!discarded || canDiscard(index)) { "entry $index (${entry.tokenId}) can't be discarded undefeated" }

        // Refuse an un-discard we can't honour (its copy was re-drawn), leaving flag + pile consistent.
        if (!discarded && !canUndiscard(index)) return this

        val updatedEntry = if (discarded) {
            entry.copy(defeated = false, discarded = true, note = note)
        } else {
            entry.copy(discarded = false, note = note)
        }
        // Replace one element in a copy of the log (the original list is never mutated).
        val updatedLog = drawLog.toMutableList().also { it[index] = updatedEntry }

        // Only an on-board <-> discarded transition moves a token, and never under replacement.
        val leavesBoard = discarded && !entry.offBoard
        val returnsToBoard = !discarded && entry.discarded
        if (drawWithReplacement || !(leavesBoard || returnsToBoard)) return copy(drawLog = updatedLog)

        // The canUndiscard guard above guarantees each returned copy is still in its pile.
        return copy(piles = movePairedTokens(entry, leavesBoard), drawLog = updatedLog)
    }

    /**
     * Whether the [drawLog] entry at [index] can be **un-discarded** - returned to the board (issue
     * #379). The [canUndefeat] rule for a discarded entry: true for anything that isn't discarded, or
     * under [drawWithReplacement]; for a discarded token, true only while its own copy - and, for a
     * paired possessed enemy (issue #419), its possessed token's copy - is still in its pile
     * ([holdsPileCopy]). False means that copy was reshuffled out and re-drawn, so returning it
     * would count one physical token twice; the UI warns instead.
     */
    fun canUndiscard(index: Int): Boolean {
        val entry = drawLog[index]
        if (!entry.discarded || drawWithReplacement) return true
        return holdsPileCopy(index)
    }

    /**
     * Rebuilds every pile from [catalogue] (and [ruinCatalogue] for the RUIN pile) and clears the
     * [drawLog], keeping the current [tokenSet] and [drawWithReplacement] - the config section's
     * "Apply & Reset" and the standalone Reset button both land here. Equivalent to [start] with this
     * session's config.
     */
    fun reset(
        catalogue: List<EnemyToken>,
        shuffle: (List<String>) -> List<String> = { it.shuffled() },
        ruinCatalogue: List<RuinToken> = emptyList(),
        possessedCatalogue: List<PossessedToken> = emptyList(),
        factionRewardCatalogue: List<FactionRewardToken> = emptyList(),
    ): EnemyPickerSession = start(catalogue, tokenSet, drawWithReplacement, shuffle, ruinCatalogue, possessedCatalogue, factionRewardCatalogue)

    companion object {
        /**
         * Builds the initial [TokenPile] map from the three catalogues: every [EnemyToken] whose
         * [EnemyToken.expansion] is in [tokenSet] is expanded into [EnemyToken.copies] entries of its
         * id and grouped into its [EnemyToken.pile]; every [FactionRewardToken] in [tokenSet] is
         * expanded the same way into its [FactionRewardToken.pile] (issue #252); and the [RuinToken]s
         * in [tokenSet] each contribute a single id (ruins are unique - no copy count) to the one
         * [TokenPileId.RUIN] pile; and the [PossessedToken]s in [tokenSet] are expanded by copy count
         * into the [TokenPileId.POSSESSED] pile (docs/rules/apocalypse-dragon.md). Each pile's
         * combined list is `shuffle`d into its draw pile (discard empty). Piles with no matching
         * tokens are omitted - including RUIN, POSSESSED and every reward pile, e.g. when their
         * catalogue isn't supplied or that expansion isn't ticked.
         */
        private fun buildPiles(
            catalogue: List<EnemyToken>,
            ruinCatalogue: List<RuinToken>,
            possessedCatalogue: List<PossessedToken>,
            factionRewardCatalogue: List<FactionRewardToken>,
            tokenSet: Set<Expansion>,
            shuffle: (List<String>) -> List<String>,
        ): Map<TokenPileId, TokenPile> {
            val enemyPiles = catalogue
                .filter { it.expansion in tokenSet }
                // groupBy collects tokens into a map keyed by their pile; each value is the list of
                // tokens in that pile, which we then expand-by-copies and shuffle.
                .groupBy { it.pile }
                .mapValues { (_, tokens) ->
                    val ids = tokens.flatMap { token -> List(token.copies) { token.id } }
                    TokenPile(drawPile = shuffle(ids))
                }

            // Faction reward piles build identically to the enemy piles above (gate by expansion,
            // group by pile, expand copies, shuffle) - a reward token carries the same pile/copies/
            // expansion trio. Their pile ids are disjoint from the enemy colours and RUIN, so the
            // maps merge cleanly.
            val factionPiles = factionRewardCatalogue
                .filter { it.expansion in tokenSet }
                .groupBy { it.pile }
                .mapValues { (_, tokens) ->
                    val ids = tokens.flatMap { token -> List(token.copies) { token.id } }
                    TokenPile(drawPile = shuffle(ids))
                }

            // The RUIN pile comes from its own catalogue (a different token shape); one copy per ruin.
            val ruinIds = ruinCatalogue.filter { it.expansion in tokenSet }.map { it.id }
            // The POSSESSED pile expands each possessed token by its copy count, like enemy tokens
            // (possessed_03 has three copies).
            val possessedIds = possessedCatalogue
                .filter { it.expansion in tokenSet }
                .flatMap { token -> List(token.copies) { token.id } }

            // Enemy + faction reward piles merge cleanly (their pile ids are disjoint); then add the
            // RUIN and POSSESSED single-key piles only when non-empty, so an absent pile is omitted
            // just like any empty colour pile above.
            var piles = enemyPiles + factionPiles
            if (ruinIds.isNotEmpty()) piles = piles + (TokenPileId.RUIN to TokenPile(drawPile = shuffle(ruinIds)))
            if (possessedIds.isNotEmpty()) piles = piles + (TokenPileId.POSSESSED to TokenPile(drawPile = shuffle(possessedIds)))
            return piles
        }

        /**
         * Begins a fresh session. [tokenSet] defaults to base game only and [drawWithReplacement]
         * to false (the rules-correct default). [shuffle] defaults to a real shuffle; tests pass a
         * deterministic one (e.g. identity) the same way [VolkareSession.start] takes `deckOrder`.
         * [ruinCatalogue] populates the [TokenPileId.RUIN] pile, [possessedCatalogue] the
         * [TokenPileId.POSSESSED] pile, and [factionRewardCatalogue] the four faction reward piles
         * (issue #252); omit any (the default) to build a session without those piles.
         */
        fun start(
            catalogue: List<EnemyToken>,
            tokenSet: Set<Expansion> = setOf(Expansion.BASE),
            drawWithReplacement: Boolean = false,
            shuffle: (List<String>) -> List<String> = { it.shuffled() },
            ruinCatalogue: List<RuinToken> = emptyList(),
            possessedCatalogue: List<PossessedToken> = emptyList(),
            factionRewardCatalogue: List<FactionRewardToken> = emptyList(),
        ): EnemyPickerSession = EnemyPickerSession(
            tokenSet = tokenSet,
            drawWithReplacement = drawWithReplacement,
            piles = buildPiles(catalogue, ruinCatalogue, possessedCatalogue, factionRewardCatalogue, tokenSet, shuffle),
            drawLog = emptyList(),
        )

        /**
         * Reconstructs a session from fully-persisted state (used by the data layer to restore a
         * saved game). Not for general use - [start] is the entry point for a new session.
         */
        fun restore(
            tokenSet: Set<Expansion>,
            drawWithReplacement: Boolean,
            piles: Map<TokenPileId, TokenPile>,
            drawLog: List<DrawLogEntry>,
        ): EnemyPickerSession = EnemyPickerSession(
            tokenSet = tokenSet,
            drawWithReplacement = drawWithReplacement,
            piles = piles,
            drawLog = drawLog,
        )
    }
}
