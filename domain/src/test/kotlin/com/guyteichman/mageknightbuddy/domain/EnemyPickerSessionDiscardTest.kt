package com.guyteichman.mageknightbuddy.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Tests for **discarding an on-board token without defeating it** (issue #379): Ultimate Edition Rule
 * Book p.10, Combat Outcomes 3b - enemies drawn at a dungeon, tomb or monastery that you fail to defeat
 * are discarded, and new ones are drawn next time. So the token goes to the same discard pile a
 * defeated one does, but it was not defeated.
 *
 * Every state is built through the session's own methods (draw / summon / setDefeated / setDiscarded),
 * never a hand-made log, and every expected pile below is reasoned out by hand from the fixture under
 * an identity shuffle - not read off the code.
 */
class EnemyPickerSessionDiscardTest {

    // Identity "shuffle": leaves order untouched, so draws are deterministic (top = first element).
    private val noShuffle: (List<String>) -> List<String> = { it }

    // GREEN draw pile under identity shuffle: [orc_a, orc_a, orc_b]. BROWN: [summoner, brown_x].
    private val greenA = EnemyToken(id = "orc_a", name = "Orc A", pile = TokenPileId.GREEN, expansion = Expansion.BASE, copies = 2, armor = 3, fame = 2, attacks = listOf(EnemyAttack(4)))
    private val greenB = EnemyToken(id = "orc_b", name = "Orc B", pile = TokenPileId.GREEN, expansion = Expansion.BASE, copies = 1, armor = 4, fame = 3, attacks = listOf(EnemyAttack(3)))
    private val summoner = EnemyToken(id = "summoner", name = "Summoner", pile = TokenPileId.BROWN, expansion = Expansion.BASE, copies = 1, armor = 4, fame = 4, attacks = listOf(EnemyAttack(summons = TokenPileId.BROWN)))
    private val brownX = EnemyToken(id = "brown_x", name = "Brown X", pile = TokenPileId.BROWN, expansion = Expansion.BASE, copies = 1, armor = 6, fame = 5, attacks = listOf(EnemyAttack(5)))
    private val catalogue = listOf(greenA, greenB, summoner, brownX)

    private val ruinEwt = RuinToken(id = "ruin_green", expansion = Expansion.BASE, enemyPiles = listOf(TokenPileId.GREEN), reward = "Artifact")
    private val rewardElem = FactionRewardToken(id = "reward_elem_a", expansion = Expansion.SHADES_OF_TEZLA_ELEMENTALIST, pile = TokenPileId.ELEMENTALIST_REWARDS, name = "Elem A", effectText = "Heal 1.", copies = 2)
    private val poss1 = PossessedToken(id = "poss_1", expansion = Expansion.APOCALYPSE_DRAGON, copies = 1, armorDelta = 2)
    private val poss2 = PossessedToken(id = "poss_2", expansion = Expansion.APOCALYPSE_DRAGON, copies = 1, attackDelta = 1)

    private fun start(drawWithReplacement: Boolean = false) =
        EnemyPickerSession.start(catalogue, drawWithReplacement = drawWithReplacement, shuffle = noShuffle)

    /** Two GREEN tokens drawn in one batch (a tomb-style pair): log 0 and 1 are both orc_a. */
    private fun twoDrawn() = start().draw(mapOf(TokenPileId.GREEN to 2), batchId = 1L, shuffle = noShuffle)

    @Test
    fun `discarding an on-board token moves it to the discard and marks it discarded, not defeated`() {
        val session = twoDrawn()

        val after = session.setDiscarded(index = 0)

        // The entry: discarded, still not defeated, off the board; note unchanged (empty).
        val entry = after.drawLog[0]
        assertTrue(entry.discarded)
        assertFalse(entry.defeated)
        assertTrue(entry.offBoard)
        assertEquals("", entry.note)
        // The other entry is untouched.
        assertEquals(DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 1L), after.drawLog[1])
        // The pile: one orc_a joins the discard; the draw pile is unchanged ([orc_b]).
        assertEquals(TokenPile(drawPile = listOf("orc_b"), discardPile = listOf("orc_a")), after.piles.getValue(TokenPileId.GREEN))
        // Only one GREEN token still stands.
        assertEquals(1, after.onBoardCount(TokenPileId.GREEN))
        // Config and log length are untouched.
        assertEquals(2, after.drawLog.size)
        assertEquals(session.tokenSet, after.tokenSet)
    }

    @Test
    fun `discarding keeps the entry's note unless a new one is given`() {
        val noted = twoDrawn().setDefeated(index = 0, defeated = false, note = "tomb, NE")

        assertEquals("tomb, NE", noted.setDiscarded(index = 0).drawLog[0].note)
        assertEquals("gave up", noted.setDiscarded(index = 0, note = "gave up").drawLog[0].note)
    }

    @Test
    fun `a discarded token is reshuffled on a Replenish and can be drawn again`() {
        // Draw all three GREEN tokens; the pile is genuinely empty (all on the board).
        val allDrawn = start().draw(mapOf(TokenPileId.GREEN to 3), batchId = 1L, shuffle = noShuffle)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = emptyList()), allDrawn.piles.getValue(TokenPileId.GREEN))

        // Discard orc_b (log 2) undefeated: the next draw replenishes from the discard and draws it.
        val redrawn = allDrawn.setDiscarded(index = 2).draw(mapOf(TokenPileId.GREEN to 1), batchId = 2L, shuffle = noShuffle)

        assertEquals("orc_b", redrawn.drawLog[3].tokenId)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = emptyList()), redrawn.piles.getValue(TokenPileId.GREEN))
        // The old entry stays discarded; the new one stands.
        assertTrue(redrawn.drawLog[2].discarded)
        assertEquals(3, redrawn.onBoardCount(TokenPileId.GREEN))
    }

    @Test
    fun `un-discarding returns the token from the discard to the board`() {
        val discarded = twoDrawn().setDiscarded(index = 0, note = "n")

        val back = discarded.setDiscarded(index = 0, discarded = false)

        assertFalse(back.drawLog[0].discarded)
        assertFalse(back.drawLog[0].defeated)
        assertFalse(back.drawLog[0].offBoard)
        assertEquals("n", back.drawLog[0].note)
        assertEquals(TokenPile(drawPile = listOf("orc_b"), discardPile = emptyList()), back.piles.getValue(TokenPileId.GREEN))
        assertEquals(2, back.onBoardCount(TokenPileId.GREEN))
    }

    @Test
    fun `un-discarding a reshuffled token pulls it back out of the draw pile`() {
        // Draw all three, discard orc_b (log 2), then a draw empties nothing - instead discard and
        // draw so the reshuffle puts orc_b back in the draw pile: draw 3, discard log 0 (orc_a) and
        // log 2 (orc_b); next draw replenishes [orc_a, orc_b] and takes orc_a, leaving [orc_b].
        val session = start().draw(mapOf(TokenPileId.GREEN to 3), batchId = 1L, shuffle = noShuffle)
            .setDiscarded(index = 0)
            .setDiscarded(index = 2)
            .draw(mapOf(TokenPileId.GREEN to 1), batchId = 2L, shuffle = noShuffle)
        assertEquals(TokenPile(drawPile = listOf("orc_b"), discardPile = emptyList()), session.piles.getValue(TokenPileId.GREEN))
        assertTrue(session.canUndiscard(2))

        val back = session.setDiscarded(index = 2, discarded = false)

        assertFalse(back.drawLog[2].discarded)
        assertEquals(TokenPile(drawPile = emptyList(), discardPile = emptyList()), back.piles.getValue(TokenPileId.GREEN))
    }

    @Test
    fun `un-discarding is refused when the token was reshuffled and re-drawn`() {
        // Draw all three, discard orc_b (log 2), draw it again (log 3): its only copy stands again.
        val session = start().draw(mapOf(TokenPileId.GREEN to 3), batchId = 1L, shuffle = noShuffle)
            .setDiscarded(index = 2)
            .draw(mapOf(TokenPileId.GREEN to 1), batchId = 2L, shuffle = noShuffle)
        assertFalse(session.canUndiscard(2))

        // No-op: the same session comes back, flag and piles unchanged.
        assertEquals(session, session.setDiscarded(index = 2, discarded = false))
    }

    @Test
    fun `canUndiscard is true for an entry that is not discarded`() {
        assertTrue(twoDrawn().canUndiscard(0))
    }

    @Test
    fun `discarding a defeated entry only relabels it - the token is already in the discard`() {
        val defeated = twoDrawn().setDefeated(index = 0)
        assertEquals(TokenPile(drawPile = listOf("orc_b"), discardPile = listOf("orc_a")), defeated.piles.getValue(TokenPileId.GREEN))

        val relabelled = defeated.setDiscarded(index = 0)

        assertTrue(relabelled.drawLog[0].discarded)
        assertFalse(relabelled.drawLog[0].defeated)
        // Still exactly one orc_a in the discard - not two.
        assertEquals(TokenPile(drawPile = listOf("orc_b"), discardPile = listOf("orc_a")), relabelled.piles.getValue(TokenPileId.GREEN))
    }

    @Test
    fun `defeating a discarded entry only relabels it - the token is already in the discard`() {
        val discarded = twoDrawn().setDiscarded(index = 0)

        val relabelled = discarded.setDefeated(index = 0)

        assertTrue(relabelled.drawLog[0].defeated)
        assertFalse(relabelled.drawLog[0].discarded)
        assertEquals(TokenPile(drawPile = listOf("orc_b"), discardPile = listOf("orc_a")), relabelled.piles.getValue(TokenPileId.GREEN))
    }

    @Test
    fun `un-defeating a discarded entry changes nothing but the note`() {
        val discarded = twoDrawn().setDiscarded(index = 0)

        val after = discarded.setDefeated(index = 0, defeated = false, note = "x")

        assertTrue(after.drawLog[0].discarded)
        assertFalse(after.drawLog[0].defeated)
        assertEquals("x", after.drawLog[0].note)
        assertEquals(discarded.piles, after.piles)
    }

    @Test
    fun `a discarded entry can never also be defeated`() {
        assertFailsWith<IllegalArgumentException> {
            DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 1L, defeated = true, discarded = true)
        }
    }

    @Test
    fun `under Draw with Replacement discarding is a flag only and never touches a pile`() {
        val session = start(drawWithReplacement = true).draw(mapOf(TokenPileId.GREEN to 1), batchId = 1L, shuffle = noShuffle)

        val after = session.setDiscarded(index = 0)

        assertTrue(after.drawLog[0].discarded)
        assertEquals(session.piles, after.piles)
        assertEquals(session.piles, after.setDiscarded(index = 0, discarded = false).piles)
    }

    @Test
    fun `a summoner can be discarded - its ephemeral summon child is already in the discard`() {
        // BROWN = [summoner, brown_x]: draw the summoner (log 0), then summon brown_x (log 1, ephemeral).
        val session = start().draw(mapOf(TokenPileId.BROWN to 1), batchId = 1L, shuffle = noShuffle)
            .summon(parentIndex = 0, pileIds = listOf(TokenPileId.BROWN), batchId = 2L, shuffle = noShuffle)
        // Summoning took the last token, so the eager Replenish already reshuffled [brown_x] back.
        assertEquals(TokenPile(drawPile = listOf("brown_x"), discardPile = emptyList()), session.piles.getValue(TokenPileId.BROWN))
        assertTrue(session.canDiscard(0))
        assertFalse(session.canDiscard(1))

        val after = session.setDiscarded(index = 0)

        assertTrue(after.drawLog[0].discarded)
        assertEquals(TokenPile(drawPile = listOf("brown_x"), discardPile = listOf("summoner")), after.piles.getValue(TokenPileId.BROWN))
        assertEquals(0, after.onBoardCount(TokenPileId.BROWN))
    }

    @Test
    fun `a possessed enemy is discarded together with its possessed token (issue 419)`() {
        val session = EnemyPickerSession.start(
            catalogue, tokenSet = setOf(Expansion.BASE, Expansion.APOCALYPSE_DRAGON), shuffle = noShuffle,
            possessedCatalogue = listOf(poss1, poss2),
        ).draw(mapOf(TokenPileId.GREEN to 1), batchId = 1L, possessed = true, shuffle = noShuffle)
        // The possessed token stands with its enemy: out of the draw pile, not yet in the discard.
        assertEquals(TokenPile(drawPile = listOf("poss_2"), discardPile = emptyList()), session.piles.getValue(TokenPileId.POSSESSED))

        val after = session.setDiscarded(index = 0)

        assertTrue(after.drawLog[0].discarded)
        assertEquals("poss_1", after.drawLog[0].possessedTokenId)
        assertEquals(TokenPile(drawPile = listOf("orc_a", "orc_b"), discardPile = listOf("orc_a")), after.piles.getValue(TokenPileId.GREEN))
        assertEquals(TokenPile(drawPile = listOf("poss_2"), discardPile = listOf("poss_1")), after.piles.getValue(TokenPileId.POSSESSED))
    }

    @Test
    fun `a one-tap defeat or un-defeat keeps the entry's note, and an explicit empty note still clears it (issue 399)`() {
        // The note is saved the way the log-row dialog saves a note-only edit.
        val noted = twoDrawn().setDefeated(index = 0, defeated = false, note = "keep, NE tile")

        // The zoom view's Defeat button / a grid checkmark: no note argument.
        val defeated = noted.setDefeated(index = 0)
        assertEquals(true, defeated.drawLog[0].defeated)
        assertEquals("keep, NE tile", defeated.drawLog[0].note)
        // ...and the token still moved into the discard: the one drawn orc_a, worked out by hand.
        assertEquals(TokenPile(drawPile = listOf("orc_b"), discardPile = listOf("orc_a")), defeated.piles.getValue(TokenPileId.GREEN))

        // Un-defeating with no note argument keeps it too.
        val undefeated = defeated.setDefeated(index = 0, defeated = false)
        assertEquals(false, undefeated.drawLog[0].defeated)
        assertEquals("keep, NE tile", undefeated.drawLog[0].note)

        // The dialog with its note field cleared passes "" explicitly: that still clears.
        assertEquals("", defeated.setDefeated(index = 0, defeated = true, note = "").drawLog[0].note)
        assertEquals("", noted.setDefeated(index = 0, defeated = true, note = "").drawLog[0].note)
    }

    @Test
    fun `a one-tap defeat of a ruin's last enemy keeps both the enemy's and the ruin's notes (issue 399)`() {
        val session = EnemyPickerSession.start(catalogue, shuffle = noShuffle, ruinCatalogue = listOf(ruinEwt))
            .draw(mapOf(TokenPileId.RUIN to 1), batchId = 1L, shuffle = noShuffle) // log 0: the ruin
            .summon(parentIndex = 0, pileIds = listOf(TokenPileId.GREEN), ephemeral = false, batchId = 2L, shuffle = noShuffle) // log 1: its enemy
            .setDefeated(index = 0, defeated = false, note = "ruin, S")
            .setDefeated(index = 1, defeated = false, note = "orc at ruin")

        val after = session.setDefeated(index = 1)

        // The cascade resolved the ruin (its only enemy is down) and neither note was lost.
        assertEquals(true to "orc at ruin", after.drawLog[1].defeated to after.drawLog[1].note)
        assertEquals(true to "ruin, S", after.drawLog[0].defeated to after.drawLog[0].note)
    }

    @Test
    fun `ruins, ruin enemies, summon children and faction rewards cannot be discarded undefeated`() {
        val session = EnemyPickerSession.start(
            catalogue, tokenSet = setOf(Expansion.BASE, Expansion.SHADES_OF_TEZLA_ELEMENTALIST), shuffle = noShuffle,
            ruinCatalogue = listOf(ruinEwt), factionRewardCatalogue = listOf(rewardElem),
        )
            .draw(mapOf(TokenPileId.RUIN to 1), batchId = 1L, shuffle = noShuffle) // log 0: the ruin
            .summon(parentIndex = 0, pileIds = listOf(TokenPileId.GREEN), ephemeral = false, batchId = 2L, shuffle = noShuffle) // log 1: ruin enemy
            .draw(mapOf(TokenPileId.BROWN to 1), batchId = 3L, shuffle = noShuffle) // log 2: summoner
            .summon(parentIndex = 2, pileIds = listOf(TokenPileId.BROWN), batchId = 4L, shuffle = noShuffle) // log 3: summon child
            .draw(mapOf(TokenPileId.ELEMENTALIST_REWARDS to 1), batchId = 5L, shuffle = noShuffle) // log 4: reward

        // A ruin's enemies stay on the space (rulebook p.10, 3c); the ruin token leaves only when
        // they are all defeated; a summon child is discarded on draw; a reward is spent, not fought.
        listOf(0, 1, 3, 4).forEach { index ->
            assertFalse(session.canDiscard(index), "canDiscard($index)")
            assertFailsWith<IllegalArgumentException>("setDiscarded($index)") { session.setDiscarded(index) }
        }
        // The summoner itself is an ordinary drawn enemy.
        assertTrue(session.canDiscard(2))
    }

    @Test
    fun `defeated and discarded stay mutually exclusive through every transition, and the token moves only on and off the board`() {
        val inDiscard = TokenPile(drawPile = listOf("orc_b"), discardPile = listOf("orc_a"))
        // Log 1 (the other orc_a) stays on the board throughout; only log 0 changes.
        val start = twoDrawn()
        assertEquals(TokenPile(drawPile = listOf("orc_b"), discardPile = emptyList()), start.piles.getValue(TokenPileId.GREEN))

        // on board -> discarded: token into the discard.
        val discarded = start.setDiscarded(index = 0)
        assertEquals(true to false, discarded.drawLog[0].discarded to discarded.drawLog[0].defeated)
        assertEquals(inDiscard, discarded.piles.getValue(TokenPileId.GREEN))

        // discarded -> defeated: relabel, discarded cleared, nothing moves.
        val defeated = discarded.setDefeated(index = 0)
        assertEquals(false to true, defeated.drawLog[0].discarded to defeated.drawLog[0].defeated)
        assertEquals(inDiscard, defeated.piles.getValue(TokenPileId.GREEN))

        // defeated -> discarded: relabel, defeated cleared, nothing moves.
        val discardedAgain = defeated.setDiscarded(index = 0)
        assertEquals(true to false, discardedAgain.drawLog[0].discarded to discardedAgain.drawLog[0].defeated)
        assertEquals(inDiscard, discardedAgain.piles.getValue(TokenPileId.GREEN))

        // discarded -> back on the board: both flags clear, the one orc_a leaves the discard.
        val returned = discardedAgain.setDiscarded(index = 0, discarded = false)
        assertEquals(false to false, returned.drawLog[0].discarded to returned.drawLog[0].defeated)
        assertEquals(TokenPile(drawPile = listOf("orc_b"), discardPile = emptyList()), returned.piles.getValue(TokenPileId.GREEN))
        assertEquals(2, returned.onBoardCount(TokenPileId.GREEN))

        // The untouched entry never changed.
        assertEquals(DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 1L), returned.drawLog[1])
    }
}
