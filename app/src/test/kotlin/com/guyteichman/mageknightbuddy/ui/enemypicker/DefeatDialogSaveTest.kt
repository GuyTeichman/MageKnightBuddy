package com.guyteichman.mageknightbuddy.ui.enemypicker

import com.guyteichman.mageknightbuddy.domain.DrawLogEntry
import com.guyteichman.mageknightbuddy.domain.EnemyAttack
import com.guyteichman.mageknightbuddy.domain.EnemyPickerSession
import com.guyteichman.mageknightbuddy.domain.EnemyToken
import com.guyteichman.mageknightbuddy.domain.Expansion
import com.guyteichman.mageknightbuddy.domain.TokenPile
import com.guyteichman.mageknightbuddy.domain.TokenPileId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DefeatDialogSaveTest {

    private val noShuffle: (List<String>) -> List<String> = { it }
    // GREEN draw pile under identity shuffle: [orc_a, orc_b].
    private val catalogue = listOf(
        EnemyToken(id = "orc_a", name = "Orc A", pile = TokenPileId.GREEN, expansion = Expansion.BASE, copies = 1, armor = 3, fame = 2, attacks = listOf(EnemyAttack(4))),
        EnemyToken(id = "orc_b", name = "Orc B", pile = TokenPileId.GREEN, expansion = Expansion.BASE, copies = 1, armor = 4, fame = 3, attacks = listOf(EnemyAttack(3))),
    )

    /** One GREEN token (orc_a) drawn and standing on the board at log index 0. */
    private fun oneDrawn() = EnemyPickerSession.start(catalogue, shuffle = noShuffle)
        .draw(mapOf(TokenPileId.GREEN to 1), batchId = 1L, shuffle = noShuffle)

    /** Applies a Save exactly as the screen does: route, then call the chosen session setter. */
    private fun EnemyPickerSession.save(index: Int, defeated: Boolean, discarded: Boolean, note: String = ""): EnemyPickerSession =
        when (val save = routeDefeatDialogSave(drawLog[index], defeated, discarded)) {
            is DefeatDialogSave.SetDiscarded -> setDiscarded(index, save.discarded, note)
            is DefeatDialogSave.SetDefeated -> setDefeated(index, save.defeated, note)
        }

    private val onBoard = TokenPile(drawPile = listOf("orc_b"), discardPile = emptyList())
    private val inDiscard = TokenPile(drawPile = listOf("orc_b"), discardPile = listOf("orc_a"))

    @Test
    fun `routes each switch combination to one session call`() {
        val plain = DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 1L)
        val defeated = plain.copy(defeated = true)
        val discarded = plain.copy(discarded = true)

        assertEquals(DefeatDialogSave.SetDiscarded(true), routeDefeatDialogSave(plain, defeated = false, discarded = true))
        assertEquals(DefeatDialogSave.SetDefeated(true), routeDefeatDialogSave(plain, defeated = true, discarded = false))
        assertEquals(DefeatDialogSave.SetDefeated(false), routeDefeatDialogSave(plain, defeated = false, discarded = false))
        assertEquals(DefeatDialogSave.SetDiscarded(true), routeDefeatDialogSave(defeated, defeated = false, discarded = true))
        assertEquals(DefeatDialogSave.SetDefeated(false), routeDefeatDialogSave(defeated, defeated = false, discarded = false))
        assertEquals(DefeatDialogSave.SetDefeated(true), routeDefeatDialogSave(discarded, defeated = true, discarded = false))
        assertEquals(DefeatDialogSave.SetDiscarded(false), routeDefeatDialogSave(discarded, defeated = false, discarded = false))
    }

    @Test
    fun `both switches on is rejected`() {
        val plain = DrawLogEntry(tokenId = "orc_a", pile = TokenPileId.GREEN, batchId = 1L)
        assertFailsWith<IllegalArgumentException> { routeDefeatDialogSave(plain, defeated = true, discarded = true) }
    }

    @Test
    fun `defeated then switched to discarded relabels it and leaves the token in the discard`() {
        val defeated = oneDrawn().save(0, defeated = true, discarded = false)
        assertEquals(inDiscard, defeated.piles.getValue(TokenPileId.GREEN))

        val after = defeated.save(0, defeated = false, discarded = true)

        assertTrue(after.drawLog[0].discarded)
        assertFalse(after.drawLog[0].defeated)
        assertEquals(inDiscard, after.piles.getValue(TokenPileId.GREEN))
        assertEquals(0, after.onBoardCount(TokenPileId.GREEN))
    }

    @Test
    fun `discarded then switched to defeated relabels it and leaves the token in the discard`() {
        val discarded = oneDrawn().save(0, defeated = false, discarded = true)
        assertEquals(inDiscard, discarded.piles.getValue(TokenPileId.GREEN))

        val after = discarded.save(0, defeated = true, discarded = false)

        assertTrue(after.drawLog[0].defeated)
        assertFalse(after.drawLog[0].discarded)
        assertEquals(inDiscard, after.piles.getValue(TokenPileId.GREEN))
        assertEquals(0, after.onBoardCount(TokenPileId.GREEN))
    }

    @Test
    fun `discarded then both switched off returns the token to the board`() {
        val discarded = oneDrawn().save(0, defeated = false, discarded = true)

        val after = discarded.save(0, defeated = false, discarded = false, note = "NE tile")

        assertFalse(after.drawLog[0].defeated)
        assertFalse(after.drawLog[0].discarded)
        assertEquals("NE tile", after.drawLog[0].note)
        assertEquals(onBoard, after.piles.getValue(TokenPileId.GREEN))
        assertEquals(1, after.onBoardCount(TokenPileId.GREEN))
    }

    @Test
    fun `defeated then both switched off returns the token to the board`() {
        val defeated = oneDrawn().save(0, defeated = true, discarded = false)

        val after = defeated.save(0, defeated = false, discarded = false)

        assertFalse(after.drawLog[0].defeated)
        assertFalse(after.drawLog[0].discarded)
        assertEquals(onBoard, after.piles.getValue(TokenPileId.GREEN))
    }
}
