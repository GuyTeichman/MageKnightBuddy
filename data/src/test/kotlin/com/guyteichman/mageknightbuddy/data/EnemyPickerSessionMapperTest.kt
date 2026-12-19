package com.guyteichman.mageknightbuddy.data

import com.guyteichman.mageknightbuddy.domain.DrawLogEntry
import com.guyteichman.mageknightbuddy.domain.EnemyAttack
import com.guyteichman.mageknightbuddy.domain.EnemyPickerSession
import com.guyteichman.mageknightbuddy.domain.EnemyToken
import com.guyteichman.mageknightbuddy.domain.Expansion
import com.guyteichman.mageknightbuddy.domain.FactionRewardToken
import com.guyteichman.mageknightbuddy.domain.PossessedToken
import com.guyteichman.mageknightbuddy.domain.TokenPile
import com.guyteichman.mageknightbuddy.domain.TokenPileId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EnemyPickerSessionMapperTest {

    private val noShuffle: (List<String>) -> List<String> = { it }

    private val greenA = EnemyToken(id = "orc_a", name = "Orc A", pile = TokenPileId.GREEN, expansion = Expansion.BASE, copies = 2, armor = 3, fame = 2, attacks = listOf(EnemyAttack(4)))
    private val greenB = EnemyToken(id = "orc_b", name = "Orc B", pile = TokenPileId.GREEN, expansion = Expansion.BASE, copies = 1, armor = 4, fame = 3, attacks = listOf(EnemyAttack(3)))
    private val catalogue = listOf(greenA, greenB)

    private val rewardElem = FactionRewardToken(id = "reward_elem_a", expansion = Expansion.SHADES_OF_TEZLA_ELEMENTALIST, pile = TokenPileId.ELEMENTALIST_REWARDS, name = "Elem A", effectText = "Heal 1.", copies = 2)
    private val factionRewardCatalogue = listOf(rewardElem)

    // Two possessed tokens so a single possessed draw leaves the pile non-empty (no eager replenish),
    // keeping the round-trip's expected pile state simple to reason about.
    private val poss1 = PossessedToken(id = "poss_1", expansion = Expansion.APOCALYPSE_DRAGON, copies = 1, armorDelta = 2, psychicAttack = 3)
    private val poss2 = PossessedToken(id = "poss_2", expansion = Expansion.APOCALYPSE_DRAGON, copies = 1, attackDelta = 1)
    private val possessedCatalogue = listOf(poss1, poss2)

    @Test
    fun `toEntity then toDomain round-trips a session with drawn and defeated log entries`() {
        // Build realistic state via the session's own methods, not by hand-constructing it (per
        // CLAUDE.md): start, draw two (one batch), then mark the first entry defeated.
        val session = EnemyPickerSession.start(catalogue, shuffle = noShuffle)
            .draw(mapOf(TokenPileId.GREEN to 2), batchId = 42L, shuffle = noShuffle)
            .setDefeated(index = 0, defeated = true, note = "keep, NE tile")

        val roundTripped = session.toEntity().toDomain()

        assertEquals(session, roundTripped)

        // Independent ground truth, reasoned out by hand from the fixture (green pile is
        // [orc_a, orc_a, orc_b] under identity shuffle), NOT read off `session` - a bare
        // assertEquals(session, roundTripped) can't tell a correct mapper from a buggy one that
        // preserved wrong data (issue #150). Two draws hold both orc_a copies on the board (issue
        // #251), so the draw pile is [orc_b] and the discard is empty - until we defeat the first
        // entry, which moves *only that one* orc_a into the discard.
        assertEquals(
            TokenPile(drawPile = listOf("orc_b"), discardPile = listOf("orc_a")),
            roundTripped.piles.getValue(TokenPileId.GREEN),
        )
        assertEquals(
            listOf(
                DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 42L, defeated = true, note = "keep, NE tile"),
                DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 42L),
            ),
            roundTripped.drawLog,
        )
        assertEquals(setOf(Expansion.BASE), roundTripped.tokenSet)
        assertEquals(false, roundTripped.drawWithReplacement)
    }

    @Test
    fun `toEntity then toDomain round-trips the token set and draw-with-replacement config`() {
        val session = EnemyPickerSession.start(
            catalogue,
            tokenSet = setOf(Expansion.BASE, Expansion.LOST_LEGION),
            drawWithReplacement = true,
            shuffle = noShuffle,
        )

        val roundTripped = session.toEntity().toDomain()

        assertEquals(session, roundTripped)
        assertEquals(setOf(Expansion.BASE, Expansion.LOST_LEGION), roundTripped.tokenSet)
        assertEquals(true, roundTripped.drawWithReplacement)
    }

    @Test
    fun `toEntity then toDomain round-trips a Summon Draw child's parentIndex`() {
        // Realistic state via the session's own methods: draw a parent, then summon a child from it.
        val session = EnemyPickerSession.start(catalogue, shuffle = noShuffle)
            .draw(mapOf(TokenPileId.GREEN to 1), batchId = 1L, shuffle = noShuffle) // parent at index 0
            .summon(parentIndex = 0, pileIds = listOf(TokenPileId.GREEN), batchId = 2L, shuffle = noShuffle)

        val roundTripped = session.toEntity().toDomain()

        assertEquals(session, roundTripped)

        // Independent ground truth (not read off `session`, per CLAUDE.md's round-trip-test
        // guidance): green is [orc_a, orc_a, orc_b] under identity shuffle, so the parent draws the
        // first "orc_a" and the summon draws the second. A true Summon child is ephemeral (issue
        // #251) - discarded on draw - so its entry round-trips with ephemeral = true.
        assertEquals(
            listOf(
                DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 1L),
                DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 2L, parentIndex = 0, ephemeral = true),
            ),
            roundTripped.drawLog,
        )
        // The child's parentIndex + ephemeral specifically, called out since ephemeral is the new field.
        assertEquals(0, roundTripped.drawLog[1].parentIndex)
        assertEquals(true, roundTripped.drawLog[1].ephemeral)
        assertEquals(null, roundTripped.drawLog[0].parentIndex)
        assertEquals(false, roundTripped.drawLog[0].ephemeral)
    }

    @Test
    fun `toEntity then toDomain round-trips a session that holds a drawn faction reward token`() {
        // A faction reward pile (issue #252) is just another TokenPileId, so the generic pile-map
        // mapper should carry it with no special-casing - this proves it does.
        val session = EnemyPickerSession.start(
            catalogue,
            tokenSet = setOf(Expansion.BASE, Expansion.SHADES_OF_TEZLA_ELEMENTALIST),
            shuffle = noShuffle,
            factionRewardCatalogue = factionRewardCatalogue,
        ).draw(mapOf(TokenPileId.ELEMENTALIST_REWARDS to 1), batchId = 8L, shuffle = noShuffle)

        val roundTripped = session.toEntity().toDomain()

        assertEquals(session, roundTripped)

        // Independent ground truth (reward pile is [reward_elem_a, reward_elem_a] under identity
        // shuffle): one draw holds the top copy on the board (issue #251) - it leaves the draw pile
        // but the discard stays empty (nothing spent yet), leaving the other copy in the draw pile.
        assertEquals(
            TokenPile(drawPile = listOf("reward_elem_a"), discardPile = emptyList()),
            roundTripped.piles.getValue(TokenPileId.ELEMENTALIST_REWARDS),
        )
        assertEquals(
            DrawLogEntry(tokenId = "reward_elem_a", pile = TokenPileId.ELEMENTALIST_REWARDS, batchId = 8L),
            roundTripped.drawLog.single(),
        )
        assertTrue(Expansion.SHADES_OF_TEZLA_ELEMENTALIST in roundTripped.tokenSet)
    }

    @Test
    fun `toEntity then toDomain round-trips a possessed enemy's possessedTokenId and the POSSESSED pile`() {
        // Realistic state via the session's own possessed draw, not hand-built (per CLAUDE.md).
        val session = EnemyPickerSession.start(
            catalogue,
            tokenSet = setOf(Expansion.BASE, Expansion.APOCALYPSE_DRAGON),
            shuffle = noShuffle,
            possessedCatalogue = possessedCatalogue,
        ).draw(mapOf(TokenPileId.GREEN to 1), batchId = 3L, possessed = true, shuffle = noShuffle)

        val roundTripped = session.toEntity().toDomain()

        assertEquals(session, roundTripped)

        // Independent ground truth (not read off `session`): green [orc_a, orc_a, orc_b] draws the
        // first orc_a; the possessed pile [poss_1, poss_2] pairs poss_1 with it, so the entry carries
        // both ids. poss_1 stands on the board with its enemy (issue 419): in neither POSSESSED list,
        // while poss_2 stays on the draw pile.
        assertEquals(
            DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 3L, possessedTokenId = "poss_1", possessedPaired = true),
            roundTripped.drawLog.single(),
        )
        // The possessedTokenId and possessedPaired specifically, called out since they're the possessed fields.
        assertEquals("poss_1", roundTripped.drawLog.single().possessedTokenId)
        assertTrue(roundTripped.drawLog.single().possessedPaired)
        assertTrue(""""possessedPaired":true""" in session.toEntity().drawLogJson)
        assertEquals(
            TokenPile(drawPile = listOf("poss_2"), discardPile = emptyList()),
            roundTripped.piles.getValue(TokenPileId.POSSESSED),
        )
        assertEquals(1, roundTripped.onBoardCount(TokenPileId.POSSESSED))
    }

    @Test
    fun `toDomain loads a pre-419 possessed entry as unpaired, so its already-discarded possessed token never moves again`() {
        // The JSON a build before issue 419 wrote after one possessed draw: no "possessedPaired" key,
        // and poss_1 already in the POSSESSED discard while orc_a still stands. Built by hand because
        // the current mapper always writes the key.
        val entity = EnemyPickerSessionEntity(
            drawWithReplacement = false,
            tokenSetJson = """["BASE","APOCALYPSE_DRAGON"]""",
            pilesJson = """{"GREEN":{"drawPile":["orc_a","orc_b"],"discardPile":[]},""" +
                """"POSSESSED":{"drawPile":["poss_2"],"discardPile":["poss_1"]}}""",
            drawLogJson = """[{"tokenId":"orc_a","pile":"GREEN","batchId":3,"defeated":false,"note":"","possessedTokenId":"poss_1"}]""",
            updatedAt = 1L,
        )

        val restored = entity.toDomain()

        assertEquals(
            listOf(DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 3L, possessedTokenId = "poss_1", possessedPaired = false)),
            restored.drawLog,
        )
        assertEquals(0, restored.onBoardCount(TokenPileId.POSSESSED))
        // Defeating it later moves only the circular token; poss_1 is not discarded a second time.
        val defeated = restored.setDefeated(index = 0)
        assertEquals(TokenPile(drawPile = listOf("orc_a", "orc_b"), discardPile = listOf("orc_a")), defeated.piles.getValue(TokenPileId.GREEN))
        assertEquals(TokenPile(drawPile = listOf("poss_2"), discardPile = listOf("poss_1")), defeated.piles.getValue(TokenPileId.POSSESSED))
    }

    @Test
    fun `toDomain drops an unknown expansion name instead of crashing`() {
        // A row saved by an older build can name an Expansion this build no longer has - e.g.
        // "SHADES_OF_TEZLA" from before it was split into two faction entries (issue #188). A raw
        // Expansion.valueOf would throw and crash the load (cf. the #194 migration crash-loop), so
        // an unknown name is silently dropped, keeping the known ones. Built by hand because the
        // legacy name can't be produced through the current enum/session API.
        val entity = EnemyPickerSessionEntity(
            drawWithReplacement = false,
            tokenSetJson = """["BASE","SHADES_OF_TEZLA","LOST_LEGION"]""",
            pilesJson = "{}",
            drawLogJson = "[]",
            updatedAt = 1L,
        )

        val restored = entity.toDomain()

        // The two names this build still knows survive; the stale one is gone (not a crash).
        assertEquals(setOf(Expansion.BASE, Expansion.LOST_LEGION), restored.tokenSet)
    }

    @Test
    fun `toDomain drops an unknown pile-map key instead of crashing`() {
        // A session can be saved by a build whose TokenPileId set differs from this one's - a pile a
        // later refactor removed or renamed, or a newer build's pile (as the POSSESSED / faction
        // reward piles are to a build predating them) opened by an older one. A bare
        // TokenPileId.valueOf would throw and crash the whole load (cf. the #194 migration crash-loop),
        // so an unknown pile key is dropped. Built by hand with a name no current enum value matches,
        // since the live enum can't produce a stale key.
        val entity = EnemyPickerSessionEntity(
            drawWithReplacement = false,
            tokenSetJson = """["BASE"]""",
            pilesJson = """{"GREEN":{"drawPile":["orc_a"],"discardPile":[]},"REMOVED_LEGACY_PILE":{"drawPile":["x"],"discardPile":[]}}""",
            drawLogJson = "[]",
            updatedAt = 1L,
        )

        val restored = entity.toDomain()

        // The known pile survives intact; the stale one is simply absent (not a crash).
        assertEquals(setOf(TokenPileId.GREEN), restored.piles.keys)
        assertEquals(
            TokenPile(drawPile = listOf("orc_a"), discardPile = emptyList()),
            restored.piles.getValue(TokenPileId.GREEN),
        )
    }

    @Test
    fun `toEntity then toDomain round-trips a discarded-undefeated entry (issue 379)`() {
        // Built through the session's own methods: draw both orc_a copies (one batch), discard the
        // first without defeating it, defeat the second.
        val session = EnemyPickerSession.start(catalogue, shuffle = noShuffle)
            .draw(mapOf(TokenPileId.GREEN to 2), batchId = 7L, shuffle = noShuffle)
            .setDiscarded(index = 0, note = "tomb, failed")
            .setDefeated(index = 1)

        val entity = session.toEntity()
        val roundTripped = entity.toDomain()

        assertEquals(session, roundTripped)
        // Independent ground truth (green = [orc_a, orc_a, orc_b] under identity shuffle): both orc_a
        // copies left the board, one discarded and one defeated, so both sit in the discard.
        assertEquals(
            TokenPile(drawPile = listOf("orc_b"), discardPile = listOf("orc_a", "orc_a")),
            roundTripped.piles.getValue(TokenPileId.GREEN),
        )
        assertEquals(
            listOf(
                DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 7L, note = "tomb, failed", discarded = true),
                DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 7L, defeated = true),
            ),
            roundTripped.drawLog,
        )
        // The flag is really in the stored JSON, not just reconstructed.
        assertTrue(""""discarded":true""" in entity.drawLogJson)
    }

    @Test
    fun `toDomain loads a v1-shaped Draw Log with no discarded field as not discarded`() {
        // The exact JSON shape a build before issue #379 wrote (v1.0.0 shipped): no "discarded" key.
        // Built by hand because the current mapper always writes the key. Old rows must load with
        // no Room migration - the missing field defaults to false, and "defeated" is kept as is.
        val entity = EnemyPickerSessionEntity(
            drawWithReplacement = false,
            tokenSetJson = """["BASE"]""",
            pilesJson = """{"GREEN":{"drawPile":["orc_b"],"discardPile":["orc_a"]}}""",
            drawLogJson = """[{"tokenId":"orc_a","pile":"GREEN","batchId":3,"defeated":true,"note":""},""" +
                """{"tokenId":"orc_a","pile":"GREEN","batchId":3,"defeated":false,"note":"keep"}]""",
            updatedAt = 1L,
        )

        val restored = entity.toDomain()

        assertEquals(
            listOf(
                DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 3L, defeated = true, discarded = false),
                DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 3L, defeated = false, note = "keep", discarded = false),
            ),
            restored.drawLog,
        )
        assertEquals(1, restored.onBoardCount(TokenPileId.GREEN))
    }

    @Test
    fun `toDomain treats a row flagged both defeated and discarded as defeated instead of crashing`() {
        // Can't be produced by the session API (DrawLogEntry forbids it); a hand-edited or corrupt
        // row must still load rather than crash-loop the tab (cf. #194). Defeated wins.
        val entity = EnemyPickerSessionEntity(
            drawWithReplacement = false,
            tokenSetJson = """["BASE"]""",
            pilesJson = """{"GREEN":{"drawPile":[],"discardPile":["orc_a"]}}""",
            drawLogJson = """[{"tokenId":"orc_a","pile":"GREEN","batchId":3,"defeated":true,"discarded":true}]""",
            updatedAt = 1L,
        )

        val restored = entity.toDomain()

        assertEquals(listOf(DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 3L, defeated = true)), restored.drawLog)
    }

    @Test
    fun `toEntity stamps the given updatedAt onto the entity`() {
        val session = EnemyPickerSession.start(catalogue, shuffle = noShuffle)

        val entity = session.toEntity(updatedAt = 99L)

        assertEquals(99L, entity.updatedAt)
    }

    @Test
    fun `toEntity defaults updatedAt to roughly the current time when not given explicitly`() {
        val session = EnemyPickerSession.start(catalogue, shuffle = noShuffle)
        val before = System.currentTimeMillis()

        val entity = session.toEntity()

        val after = System.currentTimeMillis()
        assertTrue(entity.updatedAt in before..after)
    }
}
