package com.guyteichman.mageknightbuddy.ui.dummyplayer

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guyteichman.mageknightbuddy.data.ProxyPlayerSessionRepository
import com.guyteichman.mageknightbuddy.domain.CardColor
import com.guyteichman.mageknightbuddy.domain.CardIdentity
import com.guyteichman.mageknightbuddy.domain.ProxyPlayerSession
import kotlin.random.Random

/**
 * Backs Proxy Player mode's AI (turn/round) screen: restores the saved [ProxyPlayerSession] on
 * creation and mutates it via [playTurn]/[resolveObjective]/[endRound], autosaving through
 * [AutosaveSessionViewModel] after every mutation - the Proxy Player counterpart to
 * [DummyPlayerAiViewModel]/[VolkareAiViewModel], including the same isBusy double-tap guard.
 *
 * The session itself is deliberately NOT kept in a SavedStateHandle: it already round-trips
 * through Room on every mutation (like [ProxyPlayerSetupViewModel.hasSavedSession]), so recreating
 * this ViewModel just re-restores it from there instead of duplicating that state.
 */
class ProxyPlayerAiViewModel(repository: ProxyPlayerSessionRepository) :
    AutosaveSessionViewModel<ProxyPlayerSession>(repository) {

    /** Plays one Proxy Player turn (docs/rules/proxy-player.md) and autosaves. */
    suspend fun playTurn() = mutate { it.playTurn() }

    /** Resolves the current Objective Card, discarding it and its Shields (docs/rules/proxy-player.md's "Resolution") and autosaves. */
    suspend fun resolveObjective() = mutate { it.resolveObjective() }

    /** Applies the round-prep offer interactions and autosaves - see [ProxyPlayerSession.endRound]. */
    suspend fun endRound(advancedActionOfferColor: CardIdentity, spellOfferColor: CardColor) =
        mutate { it.endRound(advancedActionOfferColor, spellOfferColor) }

    /** Records the real player's Tactic pick for this round and autosaves - see [ProxyPlayerSession.pickPlayerTactic]. */
    suspend fun pickPlayerTactic(card: Int) = mutate { it.pickPlayerTactic(card) }

    /**
     * Draws the Dummy Player's Tactic pick for this round and autosaves - see [ProxyPlayerSession.pickDummyTactic].
     * Records no undo entry of its own: it is always fired automatically right after the action
     * that triggered it, so Undo reverts the two together (issue #340 - see
     * [AutosaveSessionViewModel.mutate]).
     */
    suspend fun pickDummyTactic(random: Random = Random) = mutate(recordUndo = false) { it.pickDummyTactic(random) }

    companion object {
        /**
         * Builds the [ViewModelProvider.Factory] that creates this ViewModel with [repository].
         * Needed because Compose's default `viewModel()` can only build no-argument ViewModels.
         */
        fun factory(repository: ProxyPlayerSessionRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer { ProxyPlayerAiViewModel(repository) }
        }
    }
}
