package com.guyteichman.mageknightbuddy.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Tests for the Apocalypse Dragon **possessed** draw path on [EnemyPickerSession] (issue #189,
 * docs/rules/apocalypse-dragon.md): building the [TokenPileId.POSSESSED] pile, and pairing each
 * circular enemy with a possessed token in one batch. Uses an identity `shuffle` so every drawn id
 * is deterministic and reasoned out by hand from the fixture below.
 */
class EnemyPickerSessionPossessedTest {

    private val noShuffle: (List<String>) -> List<String> = { it }

    // Circular enemy fixtures (base game): green has 2 copies of one type; brown has 1.
    private val green = EnemyToken(id = "orc_a", name = "Orc A", pile = TokenPileId.GREEN, expansion = Expansion.BASE, copies = 2, armor = 3, fame = 2, attacks = listOf(EnemyAttack(4)))
    private val brown = EnemyToken(id = "brown_x", name = "Brown X", pile = TokenPileId.BROWN, expansion = Expansion.BASE, copies = 1, armor = 6, fame = 5, attacks = listOf(EnemyAttack(5)))
    private val catalogue = listOf(green, brown)

    // Two possessed tokens (1 copy each) -> POSSESSED draw pile [poss_1, poss_2] under identity shuffle.
    private val poss1 = PossessedToken(id = "poss_1", expansion = Expansion.APOCALYPSE_DRAGON, copies = 1, armorDelta = 2, psychicAttack = 3)
    private val poss2 = PossessedToken(id = "poss_2", expansion = Expansion.APOCALYPSE_DRAGON, copies = 1, attackDelta = 1)
    private val possessedCatalogue = listOf(poss1, poss2)

    private val adSet = setOf(Expansion.BASE, Expansion.APOCALYPSE_DRAGON)

    private fun startAd() = EnemyPickerSession.start(
        catalogue, tokenSet = adSet, shuffle = noShuffle, possessedCatalogue = possessedCatalogue,
    )

    @Test
    fun `start builds a POSSESSED pile only when Apocalypse Dragon is in the token set`() {
        val ad = startAd()
        assertEquals(listOf("poss_1", "poss_2"), ad.piles.getValue(TokenPileId.POSSESSED).drawPile)

        // Base-only session: the possessed catalogue is supplied but AD isn't in the set, so no pile.
        val baseOnly = EnemyPickerSession.start(
            catalogue, tokenSet = setOf(Expansion.BASE), shuffle = noShuffle, possessedCatalogue = possessedCatalogue,
        )
        assertFalse(baseOnly.piles.containsKey(TokenPileId.POSSESSED))
    }

    @Test
    fun `start expands possessed copies into the POSSESSED pile`() {
        val multi = PossessedToken(id = "poss_multi", expansion = Expansion.APOCALYPSE_DRAGON, copies = 3, fameDelta = 1)
        val session = EnemyPickerSession.start(catalogue, tokenSet = adSet, shuffle = noShuffle, possessedCatalogue = listOf(multi))
        assertEquals(listOf("poss_multi", "poss_multi", "poss_multi"), session.piles.getValue(TokenPileId.POSSESSED).drawPile)
    }

    @Test
    fun `a possessed single draw pairs the circular with the top possessed token`() {
        val after = startAd().draw(mapOf(TokenPileId.GREEN to 1), batchId = 7L, possessed = true, shuffle = noShuffle)

        assertEquals(1, after.drawLog.size)
        val entry = after.drawLog.single()
        assertEquals("orc_a", entry.tokenId) // circular is the enemy...
        assertEquals(TokenPileId.GREEN, entry.pile) // ...and the entry's pile stays the colour pile
        assertEquals("poss_1", entry.possessedTokenId) // top of the possessed pile
        assertEquals(7L, entry.batchId)

        // The circular enemy is held on the board (issue #251): it leaves the GREEN draw pile but
        // isn't discarded until it's defeated, so the GREEN discard is still empty.
        assertEquals(listOf("orc_a"), after.piles.getValue(TokenPileId.GREEN).drawPile)
        assertEquals(emptyList(), after.piles.getValue(TokenPileId.GREEN).discardPile)
        // The possessed token stays paired with its enemy (issue 419): it is on the board too, so it
        // leaves the POSSESSED draw pile without entering the discard, leaving poss_2 on top.
        assertEquals(TokenPile(drawPile = listOf("poss_2"), discardPile = emptyList()), after.piles.getValue(TokenPileId.POSSESSED))
        assertTrue(entry.possessedPaired)
        assertEquals(1, after.onBoardCount(TokenPileId.POSSESSED))
    }

    @Test
    fun `a possessed group draw across piles pairs each enemy with its own possessed token in one batch`() {
        // GREEN x2 + BROWN x1, all possessed. Drawn in TokenPileId.entries order: GREEN, GREEN, BROWN.
        // Possessed pile [poss_1, poss_2] serves poss_1 and poss_2; both are then on the board, so the
        // pile is empty and the third enemy gets no possessed token (rulebook p.7, "all in use").
        val after = startAd().draw(mapOf(TokenPileId.GREEN to 2, TokenPileId.BROWN to 1), batchId = 5L, possessed = true, shuffle = noShuffle)

        assertEquals(3, after.drawLog.size)
        assertEquals(listOf("orc_a", "orc_a", "brown_x"), after.drawLog.map { it.tokenId })
        assertEquals(listOf(TokenPileId.GREEN, TokenPileId.GREEN, TokenPileId.BROWN), after.drawLog.map { it.pile })
        assertEquals(listOf("poss_1", "poss_2", null), after.drawLog.map { it.possessedTokenId })
        // One batch: every entry shares the batchId, so the UI groups them as one grouped draw.
        assertEquals(setOf(5L), after.drawLog.map { it.batchId }.toSet())
    }

    @Test
    fun `a non-possessed draw leaves possessedTokenId null and never touches the possessed pile`() {
        val after = startAd().draw(mapOf(TokenPileId.GREEN to 1), batchId = 1L, possessed = false, shuffle = noShuffle)

        assertNull(after.drawLog.single().possessedTokenId)
        // The possessed pile is untouched by an ordinary draw.
        assertEquals(listOf("poss_1", "poss_2"), after.piles.getValue(TokenPileId.POSSESSED).drawPile)
        assertEquals(emptyList(), after.piles.getValue(TokenPileId.POSSESSED).discardPile)
    }

    @Test
    fun `a possessed draw may not target the RUIN or POSSESSED pile`() {
        val session = startAd()
        assertFailsWith<IllegalArgumentException> {
            session.draw(mapOf(TokenPileId.RUIN to 1), possessed = true, shuffle = noShuffle)
        }
        assertFailsWith<IllegalArgumentException> {
            session.draw(mapOf(TokenPileId.POSSESSED to 1), possessed = true, shuffle = noShuffle)
        }
    }
    // ---- Issue 419: the possessed token shares its enemy's on-board -> off-board lifecycle. ----

    /** One possessed GREEN draw: log 0 = orc_a + poss_1, both on the board; POSSESSED is [poss_2] / []. */
    private fun onePossessed() = startAd().draw(mapOf(TokenPileId.GREEN to 1), batchId = 1L, possessed = true, shuffle = noShuffle)

    @Test
    fun `defeating a possessed enemy sends its possessed token to the POSSESSED discard with it`() {
        val after = onePossessed().setDefeated(index = 0)

        val entry = after.drawLog.single()
        assertTrue(entry.defeated)
        assertFalse(entry.discarded)
        assertEquals("poss_1", entry.possessedTokenId)
        assertTrue(entry.possessedPaired)
        // GREEN started [orc_a, orc_a]; one drawn and now defeated.
        assertEquals(TokenPile(drawPile = listOf("orc_a"), discardPile = listOf("orc_a")), after.piles.getValue(TokenPileId.GREEN))
        // POSSESSED started [poss_1, poss_2]; poss_1 now follows its enemy into the discard.
        assertEquals(TokenPile(drawPile = listOf("poss_2"), discardPile = listOf("poss_1")), after.piles.getValue(TokenPileId.POSSESSED))
        assertEquals(0, after.onBoardCount(TokenPileId.GREEN))
        assertEquals(0, after.onBoardCount(TokenPileId.POSSESSED))
        // BROWN is untouched.
        assertEquals(TokenPile(drawPile = listOf("brown_x")), after.piles.getValue(TokenPileId.BROWN))
    }

    @Test
    fun `un-defeating a possessed enemy brings its possessed token back on the board`() {
        val drawn = onePossessed()
        val after = drawn.setDefeated(index = 0).setDefeated(index = 0, defeated = false)

        assertFalse(after.drawLog.single().defeated)
        assertEquals(TokenPile(drawPile = listOf("orc_a"), discardPile = emptyList()), after.piles.getValue(TokenPileId.GREEN))
        assertEquals(TokenPile(drawPile = listOf("poss_2"), discardPile = emptyList()), after.piles.getValue(TokenPileId.POSSESSED))
        assertEquals(1, after.onBoardCount(TokenPileId.POSSESSED))
        // Exactly the state straight after the draw.
        assertEquals(drawn, after)
    }

    @Test
    fun `discarding a possessed enemy sends its possessed token to the POSSESSED discard, and un-discarding returns it`() {
        val drawn = onePossessed()
        val discarded = drawn.setDiscarded(index = 0)

        assertTrue(discarded.drawLog.single().discarded)
        assertFalse(discarded.drawLog.single().defeated)
        assertEquals(TokenPile(drawPile = listOf("orc_a"), discardPile = listOf("orc_a")), discarded.piles.getValue(TokenPileId.GREEN))
        assertEquals(TokenPile(drawPile = listOf("poss_2"), discardPile = listOf("poss_1")), discarded.piles.getValue(TokenPileId.POSSESSED))
        assertEquals(0, discarded.onBoardCount(TokenPileId.POSSESSED))

        val returned = discarded.setDiscarded(index = 0, discarded = false)
        assertEquals(drawn, returned)
    }

    @Test
    fun `relabelling a possessed enemy between defeated and discarded never moves its possessed token`() {
        val defeated = onePossessed().setDefeated(index = 0)
        val possessedAfterDefeat = TokenPile(drawPile = listOf("poss_2"), discardPile = listOf("poss_1"))

        val relabelled = defeated.setDiscarded(index = 0)
        assertTrue(relabelled.drawLog.single().discarded)
        assertEquals(possessedAfterDefeat, relabelled.piles.getValue(TokenPileId.POSSESSED))

        val back = relabelled.setDefeated(index = 0)
        assertTrue(back.drawLog.single().defeated)
        assertEquals(possessedAfterDefeat, back.piles.getValue(TokenPileId.POSSESSED))
        assertEquals(TokenPile(drawPile = listOf("orc_a"), discardPile = listOf("orc_a")), back.piles.getValue(TokenPileId.GREEN))
    }

    @Test
    fun `when every possessed token is on the board a possessed draw pairs no possessed token`() {
        // Two possessed GREEN draws take poss_1 and poss_2; both stand, so POSSESSED is empty.
        val twoStanding = startAd()
            .draw(mapOf(TokenPileId.GREEN to 1), batchId = 1L, possessed = true, shuffle = noShuffle)
            .draw(mapOf(TokenPileId.GREEN to 1), batchId = 2L, possessed = true, shuffle = noShuffle)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = emptyList()), twoStanding.piles.getValue(TokenPileId.POSSESSED))
        assertEquals(2, twoStanding.onBoardCount(TokenPileId.POSSESSED))

        val after = twoStanding.draw(mapOf(TokenPileId.BROWN to 1), batchId = 3L, possessed = true, shuffle = noShuffle)

        val entry = after.drawLog[2]
        assertEquals("brown_x", entry.tokenId)
        assertNull(entry.possessedTokenId)
        assertFalse(entry.possessedPaired)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = emptyList()), after.piles.getValue(TokenPileId.POSSESSED))
        assertEquals(2, after.onBoardCount(TokenPileId.POSSESSED))
        // The brown enemy is still drawn and held on the board.
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = emptyList()), after.piles.getValue(TokenPileId.BROWN))
        assertEquals(1, after.onBoardCount(TokenPileId.BROWN))
    }

    @Test
    fun `a possessed undo is blocked once the possessed copy is reshuffled and re-drawn, but allowed while it is only reshuffled`() {
        // A = orc_a + poss_1, B = orc_a + poss_2. Defeat both: POSSESSED discard [poss_1, poss_2].
        val bothDefeated = startAd()
            .draw(mapOf(TokenPileId.GREEN to 1), batchId = 1L, possessed = true, shuffle = noShuffle)
            .draw(mapOf(TokenPileId.GREEN to 1), batchId = 2L, possessed = true, shuffle = noShuffle)
            .setDefeated(index = 0)
            .setDefeated(index = 1)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = listOf("poss_1", "poss_2")), bothDefeated.piles.getValue(TokenPileId.POSSESSED))

        // C = brown_x, possessed: POSSESSED replenishes to [poss_1, poss_2] and C takes poss_1.
        val c = bothDefeated.draw(mapOf(TokenPileId.BROWN to 1), batchId = 3L, possessed = true, shuffle = noShuffle)
        assertEquals("poss_1", c.drawLog[2].possessedTokenId)
        assertEquals(TokenPile(drawPile = listOf("poss_2"), discardPile = emptyList()), c.piles.getValue(TokenPileId.POSSESSED))

        // A's GREEN copy is still in the discard, but its poss_1 is under C now: A can't come back.
        assertFalse(c.canUndefeat(0))
        assertSame(c, c.setDefeated(index = 0, defeated = false))

        // B's poss_2 was reshuffled into the draw pile but not re-drawn: B comes back, pulling it out.
        assertTrue(c.canUndefeat(1))
        val bBack = c.setDefeated(index = 1, defeated = false)
        assertFalse(bBack.drawLog[1].defeated)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = emptyList()), bBack.piles.getValue(TokenPileId.POSSESSED))
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = listOf("orc_a")), bBack.piles.getValue(TokenPileId.GREEN))
        assertEquals(2, bBack.onBoardCount(TokenPileId.POSSESSED))

        // Defeating C puts poss_1 back in the discard - but it is C's copy now, so A stays blocked.
        val cDefeated = bBack.setDefeated(index = 2)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = listOf("poss_1")), cDefeated.piles.getValue(TokenPileId.POSSESSED))
        assertFalse(cDefeated.canUndefeat(0))
        assertTrue(cDefeated.canUndefeat(2))
    }

    @Test
    fun `a discarded possessed enemy whose possessed copy was re-drawn can't be un-discarded`() {
        // A = orc_a + poss_1 discarded; B = orc_a + poss_2; C (brown) replenishes POSSESSED from [poss_1].
        val c = startAd()
            .draw(mapOf(TokenPileId.GREEN to 1), batchId = 1L, possessed = true, shuffle = noShuffle)
            .setDiscarded(index = 0)
            .draw(mapOf(TokenPileId.GREEN to 1), batchId = 2L, possessed = true, shuffle = noShuffle)
            .draw(mapOf(TokenPileId.BROWN to 1), batchId = 3L, possessed = true, shuffle = noShuffle)
        assertEquals("poss_1", c.drawLog[2].possessedTokenId)

        assertFalse(c.canUndiscard(0))
        assertSame(c, c.setDiscarded(index = 0, discarded = false))
    }

    @Test
    fun `a legacy possessed entry whose token was discarded at draw time never moves the POSSESSED pile`() {
        // What a build before issue 419 saved after one possessed draw: poss_1 already in the
        // POSSESSED discard while orc_a stands, and no possessedPaired flag (decoded as false).
        val legacy = EnemyPickerSession.restore(
            tokenSet = adSet,
            drawWithReplacement = false,
            piles = mapOf(
                TokenPileId.GREEN to TokenPile(drawPile = listOf("orc_a")),
                TokenPileId.BROWN to TokenPile(drawPile = listOf("brown_x")),
                TokenPileId.POSSESSED to TokenPile(drawPile = listOf("poss_2"), discardPile = listOf("poss_1")),
            ),
            drawLog = listOf(DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 1L, possessedTokenId = "poss_1")),
        )
        val legacyPossessed = TokenPile(drawPile = listOf("poss_2"), discardPile = listOf("poss_1"))
        assertEquals(0, legacy.onBoardCount(TokenPileId.POSSESSED))

        val defeated = legacy.setDefeated(index = 0)
        assertEquals(legacyPossessed, defeated.piles.getValue(TokenPileId.POSSESSED))
        assertEquals(TokenPile(drawPile = listOf("orc_a"), discardPile = listOf("orc_a")), defeated.piles.getValue(TokenPileId.GREEN))

        assertTrue(defeated.canUndefeat(0))
        assertEquals(legacy, defeated.setDefeated(index = 0, defeated = false))

        val discarded = legacy.setDiscarded(index = 0)
        assertEquals(legacyPossessed, discarded.piles.getValue(TokenPileId.POSSESSED))
        assertEquals(legacy, discarded.setDiscarded(index = 0, discarded = false))

        // A new possessed draw in the same session is paired: it takes poss_2 onto the board.
        val newDraw = legacy.draw(mapOf(TokenPileId.BROWN to 1), batchId = 2L, possessed = true, shuffle = noShuffle)
        assertTrue(newDraw.drawLog[1].possessedPaired)
        assertEquals("poss_2", newDraw.drawLog[1].possessedTokenId)
        // poss_2 leaves; the emptied draw pile eagerly replenishes from the legacy discard [poss_1].
        assertEquals(TokenPile(drawPile = listOf("poss_1"), discardPile = emptyList()), newDraw.piles.getValue(TokenPileId.POSSESSED))
        assertEquals(1, newDraw.onBoardCount(TokenPileId.POSSESSED))
    }

    @Test
    fun `with replacement a possessed enemy's lifecycle never touches the POSSESSED pile`() {
        val start = EnemyPickerSession.start(
            catalogue, tokenSet = adSet, drawWithReplacement = true, shuffle = noShuffle, possessedCatalogue = possessedCatalogue,
        )
        val full = TokenPile(drawPile = listOf("poss_1", "poss_2"))
        val drawn = start.draw(mapOf(TokenPileId.GREEN to 1), batchId = 1L, possessed = true, shuffle = noShuffle)
        assertEquals("poss_1", drawn.drawLog.single().possessedTokenId)
        assertEquals(full, drawn.piles.getValue(TokenPileId.POSSESSED))
        assertEquals(full, drawn.setDefeated(index = 0).piles.getValue(TokenPileId.POSSESSED))
        assertEquals(full, drawn.setDiscarded(index = 0).piles.getValue(TokenPileId.POSSESSED))
    }
}
