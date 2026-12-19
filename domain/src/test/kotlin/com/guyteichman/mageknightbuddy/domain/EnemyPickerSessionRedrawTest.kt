package com.guyteichman.mageknightbuddy.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests for issue #345: un-defeating / un-discarding a token whose id has **more than one** Draw Log
 * entry - it left the board, was reshuffled, and was drawn again. The copy now in the pile belongs to
 * the *newest* entry that put it there, so only that entry may take it back; an older entry for the
 * same id is refused, or the same physical token would stand for two entries.
 *
 * Every state is built through the session's own methods (draw / summon / setDefeated / setDiscarded)
 * under an identity shuffle, and every expected pile is reasoned out by hand from the fixture.
 */
class EnemyPickerSessionRedrawTest {

    // Identity "shuffle": leaves order untouched, so draws are deterministic (top = first element).
    private val noShuffle: (List<String>) -> List<String> = { it }

    // GREEN draw pile under identity shuffle: [orc_a, orc_a, orc_b, orc_c]. BROWN: [brown_x].
    private val greenA = EnemyToken(id = "orc_a", name = "Orc A", pile = TokenPileId.GREEN, expansion = Expansion.BASE, copies = 2, armor = 3, fame = 2, attacks = listOf(EnemyAttack(4)))
    private val greenB = EnemyToken(id = "orc_b", name = "Orc B", pile = TokenPileId.GREEN, expansion = Expansion.BASE, copies = 1, armor = 4, fame = 3, attacks = listOf(EnemyAttack(3)))
    private val greenC = EnemyToken(id = "orc_c", name = "Orc C", pile = TokenPileId.GREEN, expansion = Expansion.BASE, copies = 1, armor = 5, fame = 4, attacks = listOf(EnemyAttack(2)))
    private val brownX = EnemyToken(id = "brown_x", name = "Brown X", pile = TokenPileId.BROWN, expansion = Expansion.BASE, copies = 1, armor = 6, fame = 5, attacks = listOf(EnemyAttack(5)))
    private val catalogue = listOf(greenA, greenB, greenC, brownX)

    // The only ruin in the RUIN pile: an Enemies-With-Treasure ruin with one GREEN and one BROWN enemy.
    private val ruinEwt = RuinToken(id = "ruin_green_brown", expansion = Expansion.BASE, enemyPiles = listOf(TokenPileId.GREEN, TokenPileId.BROWN), reward = "Artifact")

    private fun start() = EnemyPickerSession.start(catalogue, shuffle = noShuffle, ruinCatalogue = listOf(ruinEwt))

    private fun drawGreen(session: EnemyPickerSession, batchId: Long) =
        session.draw(mapOf(TokenPileId.GREEN to 1), batchId = batchId, shuffle = noShuffle)

    /**
     * orc_b (a single copy) drawn as log 2 and taken off the board by [firstOff]; orc_c drawn as log 3
     * (emptying the draw pile, so the discard [orc_b] reshuffles back); orc_b re-drawn as log 4 and
     * taken off the board by [secondOff]. GREEN ends as draw [] / discard [orc_b], and that one orc_b
     * is log 4's - log 2's copy was the one log 4 drew.
     */
    private fun orcBTwice(
        firstOff: (EnemyPickerSession) -> EnemyPickerSession,
        secondOff: (EnemyPickerSession) -> EnemyPickerSession,
    ): EnemyPickerSession {
        var s = start()
        repeat(3) { s = drawGreen(s, batchId = it.toLong()) } // log 0 orc_a, 1 orc_a, 2 orc_b
        s = firstOff(s)
        s = drawGreen(s, batchId = 3L) // log 3 orc_c
        s = drawGreen(s, batchId = 4L) // log 4 orc_b again
        assertEquals("orc_b", s.drawLog[4].tokenId)
        s = secondOff(s)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = listOf("orc_b")), s.piles.getValue(TokenPileId.GREEN))
        return s
    }

    @Test
    fun `the issue scenario - a re-drawn and re-resolved ruin keeps the old ruin resolved when its enemy is un-defeated`() {
        // Log 0: the ruin. Log 1, 2: its enemies (orc_a, brown_x). Defeating both auto-resolves log 0.
        var s = start()
            .draw(mapOf(TokenPileId.RUIN to 1), batchId = 1L, shuffle = noShuffle)
            .summon(parentIndex = 0, pileIds = listOf(TokenPileId.GREEN, TokenPileId.BROWN), ephemeral = false, batchId = 2L, shuffle = noShuffle)
            .setDefeated(index = 1)
            .setDefeated(index = 2)
        assertTrue(s.drawLog[0].defeated)
        // Log 3: the same ruin token re-drawn (the RUIN pile replenishes from its discard), then resolved by hand.
        s = s.draw(mapOf(TokenPileId.RUIN to 1), batchId = 3L, shuffle = noShuffle)
        assertEquals("ruin_green_brown", s.drawLog[3].tokenId)
        s = s.setDefeated(index = 3)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = listOf("ruin_green_brown")), s.piles.getValue(TokenPileId.RUIN))

        // The ruin token in the discard is log 3's, not log 0's.
        assertFalse(s.canUndefeat(0))
        assertTrue(s.canUndefeat(3))

        val after = s.setDefeated(index = 2, defeated = false)

        // The enemy is back on the board (out of the BROWN discard)...
        assertFalse(after.drawLog[2].defeated)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = emptyList()), after.piles.getValue(TokenPileId.BROWN))
        // ...but the old ruin stays resolved, and log 3 still owns the token in the RUIN discard.
        assertTrue(after.drawLog[0].defeated)
        assertTrue(after.drawLog[3].defeated)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = listOf("ruin_green_brown")), after.piles.getValue(TokenPileId.RUIN))
        assertEquals(0, after.onBoardCount(TokenPileId.RUIN))
        assertTrue(after.canUndefeat(3))
    }

    @Test
    fun `a single-copy token defeated twice can only be un-defeated through its newest entry`() {
        val s = orcBTwice(firstOff = { it.setDefeated(index = 2) }, secondOff = { it.setDefeated(index = 4) })

        assertFalse(s.canUndefeat(2))
        assertTrue(s.canUndefeat(4))
        // The old entry's un-defeat is refused: the very same session comes back.
        assertEquals(s, s.setDefeated(index = 2, defeated = false))

        val back = s.setDefeated(index = 4, defeated = false)
        assertFalse(back.drawLog[4].defeated)
        assertTrue(back.drawLog[2].defeated)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = emptyList()), back.piles.getValue(TokenPileId.GREEN))
        // log 0, 1 (orc_a x2), 3 (orc_c), 4 (orc_b) stand: every GREEN token once.
        assertEquals(4, back.onBoardCount(TokenPileId.GREEN))
        // And the old entry is still blocked afterwards.
        assertFalse(back.canUndefeat(2))
    }

    @Test
    fun `a single-copy token discarded twice can only be un-discarded through its newest entry`() {
        val s = orcBTwice(firstOff = { it.setDiscarded(index = 2) }, secondOff = { it.setDiscarded(index = 4) })

        assertFalse(s.canUndiscard(2))
        assertTrue(s.canUndiscard(4))
        assertEquals(s, s.setDiscarded(index = 2, discarded = false))

        val back = s.setDiscarded(index = 4, discarded = false)
        assertFalse(back.drawLog[4].discarded)
        assertTrue(back.drawLog[2].discarded)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = emptyList()), back.piles.getValue(TokenPileId.GREEN))
        assertEquals(4, back.onBoardCount(TokenPileId.GREEN))
    }

    @Test
    fun `defeats and discards share the claim on a re-drawn copy`() {
        // Defeated first, discarded second: the old defeat can't come back.
        val defeatThenDiscard = orcBTwice(firstOff = { it.setDefeated(index = 2) }, secondOff = { it.setDiscarded(index = 4) })
        assertFalse(defeatThenDiscard.canUndefeat(2))
        assertTrue(defeatThenDiscard.canUndiscard(4))
        assertEquals(defeatThenDiscard, defeatThenDiscard.setDefeated(index = 2, defeated = false))

        // Discarded first, defeated second: the old discard can't come back.
        val discardThenDefeat = orcBTwice(firstOff = { it.setDiscarded(index = 2) }, secondOff = { it.setDefeated(index = 4) })
        assertFalse(discardThenDefeat.canUndiscard(2))
        assertTrue(discardThenDefeat.canUndefeat(4))
        assertEquals(discardThenDefeat, discardThenDefeat.setDiscarded(index = 2, discarded = false))
    }

    @Test
    fun `with two copies, only as many entries as there are copies in the pile can come back - the newest first`() {
        var s = start()
        repeat(2) { s = drawGreen(s, batchId = it.toLong()) } // log 0, 1: both orc_a
        s = s.setDefeated(index = 0).setDefeated(index = 1)
        assertTrue(s.canUndefeat(0))
        assertTrue(s.canUndefeat(1))
        // Log 2 orc_b, log 3 orc_c: the draw pile empties, so the discard [orc_a, orc_a] reshuffles
        // back. Log 4 draws one orc_a, leaving draw [orc_a] / discard [].
        repeat(3) { s = drawGreen(s, batchId = 2L + it) }
        assertEquals("orc_a", s.drawLog[4].tokenId)
        assertEquals(TokenPile(drawPile = listOf("orc_a"), discardPile = emptyList()), s.piles.getValue(TokenPileId.GREEN))

        // One copy is left for two old claims: the newer one (log 1) keeps it, log 0's was re-drawn.
        assertTrue(s.canUndefeat(1))
        assertFalse(s.canUndefeat(0))

        val back = s.setDefeated(index = 1, defeated = false)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = emptyList()), back.piles.getValue(TokenPileId.GREEN))
        assertFalse(back.canUndefeat(0))
        assertEquals(back, back.setDefeated(index = 0, defeated = false))
    }

    @Test
    fun `an untouched copy still in the draw pile lets an older entry come back`() {
        // orc_a has two copies. Log 0 draws one and is defeated (discard [orc_a]); log 1 then draws
        // the second orc_a straight off the draw pile (no reshuffle), so it never touched log 0's copy.
        val s = drawGreen(start(), batchId = 0L).setDefeated(index = 0).let { drawGreen(it, batchId = 1L) }
        assertEquals("orc_a", s.drawLog[1].tokenId)
        assertEquals(TokenPile(drawPile = listOf("orc_b", "orc_c"), discardPile = listOf("orc_a")), s.piles.getValue(TokenPileId.GREEN))

        // Log 1 is on the board, not a claim; the orc_a in the discard is still log 0's.
        assertTrue(s.canUndefeat(0))
        val back = s.setDefeated(index = 0, defeated = false)
        assertFalse(back.drawLog[0].defeated)
        assertEquals(TokenPile(drawPile = listOf("orc_b", "orc_c"), discardPile = emptyList()), back.piles.getValue(TokenPileId.GREEN))
        assertEquals(2, back.onBoardCount(TokenPileId.GREEN))
    }
}
