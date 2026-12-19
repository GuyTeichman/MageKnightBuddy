package com.guyteichman.mageknightbuddy.ui.enemypicker

import com.guyteichman.mageknightbuddy.data.EnemyPickerSessionRepository
import com.guyteichman.mageknightbuddy.domain.EnemyAttack
import com.guyteichman.mageknightbuddy.domain.EnemyToken
import com.guyteichman.mageknightbuddy.domain.Expansion
import com.guyteichman.mageknightbuddy.domain.FactionRewardToken
import com.guyteichman.mageknightbuddy.domain.RuinToken
import com.guyteichman.mageknightbuddy.domain.TokenPileId
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

/**
 * Issue #399: every one-tap Defeated / Discarded change (the zoom view's Defeat / Discard / Return
 * buttons, a grid's checkmark and bin, a faction reward's Spend, the ruin auto-resolve cascade) must
 * keep the note already saved on the Draw Log entry. Only the log-row dialog edits the note, so only
 * a note it passes explicitly - including an emptied field - may change it.
 *
 * Notes are saved the way the dialog saves them (a `setDefeated` with the entry's current flag and
 * the new note), then each path is called without a note, exactly as the screen calls it. The
 * fixture has one token per pile, so the random shuffles inside the ViewModel can't change which
 * token is drawn.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class EnemyPickerViewModelNoteTest {

    @BeforeTest
    fun setUp() {
        // init {} restores on viewModelScope, which dispatches via Dispatchers.Main.
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val orc = EnemyToken(id = "orc", name = "Orc", pile = TokenPileId.GREEN, expansion = Expansion.BASE, copies = 1, armor = 3, fame = 2, attacks = listOf(EnemyAttack(4)))
    private val guard = EnemyToken(id = "guard", name = "Guard", pile = TokenPileId.GREY, expansion = Expansion.BASE, copies = 1, armor = 5, fame = 3, attacks = listOf(EnemyAttack(3)))
    private val ruin = RuinToken(id = "ruin_green", expansion = Expansion.BASE, enemyPiles = listOf(TokenPileId.GREEN), reward = "Artifact")
    private val reward = FactionRewardToken(id = "reward_elem", expansion = Expansion.SHADES_OF_TEZLA_ELEMENTALIST, pile = TokenPileId.ELEMENTALIST_REWARDS, name = "Elem", effectText = "Heal 1.", copies = 1)

    private fun viewModel() = EnemyPickerViewModel(
        EnemyPickerSessionRepository(FakeEnemyPickerSessionDao()),
        catalogue = listOf(orc, guard),
        ruinCatalogue = listOf(ruin),
        possessedCatalogue = emptyList(),
        factionRewardCatalogue = listOf(reward),
    )

    private fun EnemyPickerViewModel.note(index: Int) = session!!.drawLog[index].note

    @Test
    fun `defeating, un-defeating, discarding and returning without a note keep the saved note`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        vm.draw(mapOf(TokenPileId.GREY to 1)) // log 0: the guard
        vm.setDefeated(0, defeated = false, note = "keep, NE tile") // the dialog's note-only save

        vm.setDefeated(0, defeated = true) // zoom Defeat button / grid checkmark
        assertEquals(true to "keep, NE tile", vm.session!!.drawLog[0].defeated to vm.note(0))

        vm.setDefeated(0, defeated = false) // un-ticking the grid checkmark
        assertEquals(false to "keep, NE tile", vm.session!!.drawLog[0].defeated to vm.note(0))

        vm.setDiscarded(0, discarded = true) // zoom Discard button / grid bin
        assertEquals(true to "keep, NE tile", vm.session!!.drawLog[0].discarded to vm.note(0))

        vm.setDefeated(0, defeated = true) // Defeat on a discarded token (relabel)
        assertEquals(true to "keep, NE tile", vm.session!!.drawLog[0].defeated to vm.note(0))

        vm.setDiscarded(0, discarded = true)
        vm.setDiscarded(0, discarded = false) // zoom Return button
        assertEquals(false to "keep, NE tile", vm.session!!.drawLog[0].discarded to vm.note(0))
    }

    @Test
    fun `the dialog can still clear a note, with or without changing the flag`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        vm.draw(mapOf(TokenPileId.GREY to 1))
        vm.setDefeated(0, defeated = false, note = "keep")

        vm.setDefeated(0, defeated = true, note = "") // Defeated on + note field emptied
        assertEquals(true to "", vm.session!!.drawLog[0].defeated to vm.note(0))

        vm.setDefeated(0, defeated = true, note = "again")
        vm.setDiscarded(0, discarded = true, note = "") // Discarded on + note field emptied
        assertEquals(true to "", vm.session!!.drawLog[0].discarded to vm.note(0))
    }

    @Test
    fun `a ruin enemy's one-tap defeat keeps its note and the auto-resolved ruin's note`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        vm.draw(mapOf(TokenPileId.RUIN to 1)) // log 0: the ruin
        vm.drawRuinEnemies(0) // log 1: the orc guarding it
        vm.setDefeated(0, defeated = false, note = "ruin, S")
        vm.setDefeated(1, defeated = false, note = "orc at ruin")

        vm.setDefeated(1, defeated = true)

        // The orc was the ruin's only enemy, so the ruin auto-resolves; both notes survive.
        assertEquals(true to "orc at ruin", vm.session!!.drawLog[1].defeated to vm.note(1))
        assertEquals(true to "ruin, S", vm.session!!.drawLog[0].defeated to vm.note(0))
    }

    @Test
    fun `spending a faction reward keeps its note`() = runTest {
        val vm = viewModel()
        advanceUntilIdle()
        vm.applyConfig(setOf(Expansion.BASE, Expansion.SHADES_OF_TEZLA_ELEMENTALIST), drawWithReplacement = false)
        vm.draw(mapOf(TokenPileId.ELEMENTALIST_REWARDS to 1))
        vm.setDefeated(0, defeated = false, note = "for later")

        vm.setDefeated(0, defeated = true) // the reward sheet's Spend button

        assertEquals(true to "for later", vm.session!!.drawLog[0].defeated to vm.note(0))
    }
}
