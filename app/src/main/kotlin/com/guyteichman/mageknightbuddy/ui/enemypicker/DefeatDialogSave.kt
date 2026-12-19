package com.guyteichman.mageknightbuddy.ui.enemypicker

import com.guyteichman.mageknightbuddy.domain.DrawLogEntry

/**
 * Which session call a Draw Log row's Defeat dialog Save turns into (issue #379). The dialog has two
 * mutually exclusive switches ("Defeated" and "Discarded"), but the session has two separate
 * setters, so the chosen pair has to be routed to exactly one of them.
 */
internal sealed interface DefeatDialogSave {
    /** Call `EnemyPickerSession.setDefeated(index, defeated, note)`. */
    data class SetDefeated(val defeated: Boolean) : DefeatDialogSave

    /** Call `EnemyPickerSession.setDiscarded(index, discarded, note)`. */
    data class SetDiscarded(val discarded: Boolean) : DefeatDialogSave
}

/**
 * Routes a Defeat dialog Save for [entry] (its state *before* the edit) to one session call, given
 * the switches' final [defeated] / [discarded] values (never both true - the dialog clears one when
 * the other is turned on):
 * - Discarded on -> [DefeatDialogSave.SetDiscarded] (true): discards an on-board entry, or relabels
 *   a defeated one (no pile move).
 * - Both off on a discarded entry -> [DefeatDialogSave.SetDiscarded] (false): returns it to the board.
 * - Anything else -> [DefeatDialogSave.SetDefeated], including discarded -> defeated (a relabel, no
 *   pile move) and a note-only edit.
 */
internal fun routeDefeatDialogSave(entry: DrawLogEntry, defeated: Boolean, discarded: Boolean): DefeatDialogSave {
    // require(...) throws if the caller ever passes both on - the session can't represent that state.
    require(!(defeated && discarded)) { "an entry can't be both defeated and discarded" }
    return when {
        discarded -> DefeatDialogSave.SetDiscarded(true)
        entry.discarded && !defeated -> DefeatDialogSave.SetDiscarded(false)
        else -> DefeatDialogSave.SetDefeated(defeated)
    }
}
