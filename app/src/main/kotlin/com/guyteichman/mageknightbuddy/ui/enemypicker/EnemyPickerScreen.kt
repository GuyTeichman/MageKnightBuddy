package com.guyteichman.mageknightbuddy.ui.enemypicker

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guyteichman.mageknightbuddy.data.EnemyPickerSessionRepository
import com.guyteichman.mageknightbuddy.domain.DrawLogEntry
import com.guyteichman.mageknightbuddy.domain.EnemyPickerSession
import com.guyteichman.mageknightbuddy.domain.EnemyToken
import com.guyteichman.mageknightbuddy.domain.Expansion
import com.guyteichman.mageknightbuddy.domain.FactionRewardToken
import com.guyteichman.mageknightbuddy.domain.FactionRewardTokenCatalogue
import com.guyteichman.mageknightbuddy.domain.PossessedEnemy
import com.guyteichman.mageknightbuddy.domain.PossessedEnemyStats
import com.guyteichman.mageknightbuddy.domain.PossessedToken
import com.guyteichman.mageknightbuddy.domain.PossessedTokenCatalogue
import com.guyteichman.mageknightbuddy.domain.RuinToken
import com.guyteichman.mageknightbuddy.domain.RuinTokenCatalogue
import com.guyteichman.mageknightbuddy.domain.TokenCatalogue
import com.guyteichman.mageknightbuddy.domain.TokenPile
import com.guyteichman.mageknightbuddy.domain.TokenPileId
import com.guyteichman.mageknightbuddy.data.TutorialProgressRepository
import com.guyteichman.mageknightbuddy.ui.settings.SettingsAction
import com.guyteichman.mageknightbuddy.ui.components.LabeledCheckbox
import com.guyteichman.mageknightbuddy.ui.components.LabeledSwitch
import com.guyteichman.mageknightbuddy.ui.tutorial.Tutorial
import com.guyteichman.mageknightbuddy.ui.tutorial.TutorialAction
import com.guyteichman.mageknightbuddy.ui.tutorial.TutorialDialog
import com.guyteichman.mageknightbuddy.ui.tutorial.TutorialKeys
import com.guyteichman.mageknightbuddy.ui.tutorial.rememberScreenTutorialState
import kotlinx.coroutines.launch

/**
 * The Enemy Picker tab (issue #178): the app-side replacement for the physical face-down token
 * piles. Resolves its [EnemyPickerViewModel] (which auto-starts a default session when nothing is
 * saved), holds all screen-local UI state (which token is zoomed, which log entry's flag dialog is
 * open, the staged config edits), and renders [EnemyPickerContent].
 *
 * A drawn token is shown zoomed immediately, recorded in the Draw Log, and discarded straight away
 * - the picker models no map (ADR-0006), so the log is the memory of what's still on the board.
 */
@Composable
fun EnemyPickerTab(
    repository: EnemyPickerSessionRepository,
    tutorials: Map<String, Tutorial>,
    tutorialProgress: TutorialProgressRepository,
    onOpenSettings: () -> Unit,
) {
    val viewModel: EnemyPickerViewModel = viewModel(factory = EnemyPickerViewModel.factory(repository))
    val scope = rememberCoroutineScope()

    // This tab's tutorial (issue #161): auto-shows on first visit, re-openable via the top-bar
    // graduation-cap action. Created before the session-null early return below so its auto-show
    // effect isn't skipped while the first session is still loading.
    val tutorial = rememberScreenTutorialState(TutorialKeys.ENEMIES, tutorials, tutorialProgress)

    val session = viewModel.session
    // Tokens currently shown zoomed (a whole draw batch, one grid cell, or one tapped log entry),
    // plus which index of the batch is on screen for the "x of y" swipe. Holds Draw Log indices
    // (not token ids) so the zoom dialog's Defeat button can call setDefeated on the right entry -
    // token id alone can't disambiguate two copies of the same token drawn in one batch.
    var zoom by remember { mutableStateOf<ZoomState?>(null) }
    // The grid overview for a multi-token draw (N > 1, #197); zoom above nests inside it when a
    // cell is tapped, so dismissing zoom alone falls back to the grid instead of closing everything.
    var gridState by remember { mutableStateOf<GridState?>(null) }
    // Summon Draw (issue #191): the result of tapping Summon/Re-summon on whichever entry `zoom` is
    // currently showing - always nested one (or two) layers under that `zoom`, never under the
    // top-level `gridState` directly. `summonGrid` holds 2+ children (a token with several Summon
    // attacks, drawn together); `summonZoom` is either the lone child (1-child case) or a cell
    // drilled into from `summonGrid`. Both are reset whenever `zoom` itself changes or closes, since
    // they only make sense relative to whichever entry `zoom` is currently on.
    var summonGrid by remember { mutableStateOf<GridState?>(null) }
    var summonZoom by remember { mutableStateOf<ZoomState?>(null) }
    // A token whose full ability info window ("?") is open.
    var infoToken by remember { mutableStateOf<EnemyToken?>(null) }
    // A ruin whose read-only detail window is open - the RUIN pile's counterpart to `infoToken`,
    // opened by tapping a ruin cell in the pile-contents dialog (issue #231).
    var infoRuin by remember { mutableStateOf<RuinToken?>(null) }
    // A faction reward token whose read-only detail is open, opened by tapping a reward cell in the
    // pile-contents dialog (issue #252) - the reward piles' counterpart to `infoRuin`.
    var infoReward by remember { mutableStateOf<FactionRewardToken?>(null) }
    // The pile whose "view draw pile" contents dialog is open (issue #231), or null.
    var contentsPileId by remember { mutableStateOf<TokenPileId?>(null) }
    // The Draw Log index whose Defeat dialog is open, or null.
    var defeatDialogIndex by remember { mutableStateOf<Int?>(null) }
    // A pending destructive reset (Reset piles / Apply & Reset), held until the user confirms.
    var pendingReset by remember { mutableStateOf<(() -> Unit)?>(null) }
    // Whether the held-faction-rewards grid (issue #252) is open - the pinned Draw Log entry's target.
    var heldRewardsOpen by remember { mutableStateOf(false) }
    // Set when an un-defeat was blocked (issue #251): the token has been reshuffled out of the discard
    // and re-drawn (issue #345 counts copies), so returning it to the board would duplicate it.
    var undefeatBlocked by remember { mutableStateOf(false) }
    // The same guard for taking back a *discard* (issue #379): set when that token was reshuffled out
    // of the discard and re-drawn, so returning it to the board would duplicate it.
    var undiscardBlocked by remember { mutableStateOf(false) }
    // Whether the setup bottom sheet (issue #199) is open. Hoisted here (rather than inside
    // EnemyPickerContent) so a *confirmed* Apply & Reset / Reset piles can close it as part of the
    // confirmed action, while cancelling the confirm leaves it open with the user's staged edits.
    var showSetupSheet by remember { mutableStateOf(false) }

    if (session == null) {
        // Still restoring / creating the first session.
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    // Every Defeat / Spend toggle funnels through here so the one un-defeat guard lives in a single
    // place (issue #251): un-defeating a token that's been reshuffled out of the discard and re-drawn
    // (its copy is on the board again) would duplicate it, so instead of silently no-opping we warn. Defeats
    // (and any un-defeat that can be honoured) go straight through to the ViewModel. A null note
    // keeps the entry's current one (issue #399): only the log-row dialog edits notes.
    val requestSetDefeated: (Int, Boolean, String?) -> Unit = { index, defeated, note ->
        if (!defeated && !session.canUndefeat(index)) {
            undefeatBlocked = true
        } else {
            scope.launch { viewModel.setDefeated(index, defeated, note) }
        }
    }

    // The Discard-undefeated counterpart (issue #379): every "discard without defeating" / "return
    // to board" goes through here, so the one un-discard guard (canUndiscard) lives in one place.
    // A null note keeps the entry's current one.
    val requestSetDiscarded: (Int, Boolean, String?) -> Unit = { index, discarded, note ->
        if (!discarded && !session.canUndiscard(index)) {
            undiscardBlocked = true
        } else {
            scope.launch { viewModel.setDiscarded(index, discarded, note) }
        }
    }

    // Shared by the DrawBar's staged multi-pile draw and #198's per-card tap-to-draw-1 shortcut -
    // both just fire a `draws` map through the same viewModel.draw() call and open the same
    // zoom/grid result, so there is exactly one place that decides what a draw's result opens.
    // [possessed] (the Apocalypse Dragon toggle) pairs each drawn circular with a possessed token;
    // it's false for the per-card tap shortcut, which is always an ordinary single enemy.
    val onDraw: (Map<TokenPileId, Int>, Boolean) -> Unit = { draws, possessed ->
        scope.launch {
            viewModel.draw(draws, possessed)
            // mutate() has published the new session by the time draw() returns, so the last
            // `total` log entries (draws only ever append) are exactly what was just drawn,
            // across every pile in `draws` (#192's TokenPileId.entries order).
            val log = viewModel.session?.drawLog ?: return@launch
            val total = draws.values.sum()
            val newIndices = (log.size - total until log.size).toList()
            // #197: a single draw skips the grid and goes straight to its detail, same as today;
            // only a batch of more than one - whether from one pile or several (#192) - opens
            // the grid overview.
            if (total == 1) {
                zoom = ZoomState(newIndices, 0)
            } else {
                gridState = GridState(newIndices)
            }
        }
    }

    // Where a Summon Draw's children open, nested under whichever `zoom` entry they belong to - a
    // single child goes straight to `summonZoom`; 2+ children (a token with several Summon attacks,
    // drawn together) open `summonGrid` first (Option B), same "N > 1 opens a grid" convention
    // `onDraw` already follows. Shared by [onSummon] (after drawing a fresh set) and [onViewSummoned]
    // (re-opening the *current* set without drawing again).
    val openSummonResult: (List<Int>) -> Unit = { children ->
        if (children.size > 1) {
            summonZoom = null
            summonGrid = GridState(children)
        } else {
            summonGrid = null
            summonZoom = children.singleOrNull()?.let { ZoomState(children, 0) }
        }
    }
    val onSummon: (Int) -> Unit = { parentIndex ->
        scope.launch {
            viewModel.summon(parentIndex)
            val children = viewModel.session?.currentChildrenOf(parentIndex) ?: return@launch
            openSummonResult(children)
        }
    }
    // Re-opens the already-summoned child(ren) of whichever entry `zoom` is on, without drawing
    // again - the "Summoned: X" line's own tap target, distinct from the Summon/Re-summon button
    // (which always draws a fresh set). A no-op if there's nothing to view (shouldn't happen - the
    // line and its tap target only render once `currentChildrenOf` is non-empty).
    val onViewSummoned: (List<Int>) -> Unit = { children -> openSummonResult(children) }

    // An Enemies-With-Treasure ruin's drawn enemies (issue #201) are real enemies fought in full, so
    // - unlike a Summon Draw's children - they open in the *normal* top-level zoom/grid (full stats,
    // per-enemy Defeat), not the reduced summon dialogs. This closes the ruin's own zoom and shows
    // the enemies, exactly as `onDraw` opens a fresh draw's result.
    val openRuinEnemies: (List<Int>) -> Unit = { children ->
        summonGrid = null; summonZoom = null
        if (children.size == 1) {
            gridState = null; zoom = ZoomState(children, 0)
        } else {
            zoom = null; gridState = GridState(children)
        }
    }
    // Draws the ruin's prescribed enemies (attaching them under it via the shared summon machinery),
    // then opens them. Used by the ruin zoom's "Draw its enemies" button.
    val onDrawRuinEnemies: (Int) -> Unit = { parentIndex ->
        scope.launch {
            viewModel.drawRuinEnemies(parentIndex)
            val children = viewModel.session?.currentChildrenOf(parentIndex) ?: return@launch
            if (children.isNotEmpty()) openRuinEnemies(children)
        }
    }

    // The current summoned child of a summoner entry (first one, if a token ever has several
    // Summon attacks) - used to superimpose a small thumbnail of it wherever that summoner is shown
    // at a glance (issue #191). Null for an entry that was never summoned from.
    val currentChildOf: (Int) -> DrawLogEntry? = { index ->
        session.currentChildrenOf(index).firstOrNull()?.let { session.drawLog[it] }
    }

    // Render the tutorial pop-up over the content when open (auto on first visit, or on demand).
    if (tutorial.isVisible) tutorial.tutorial?.let { TutorialDialog(it, onDismiss = tutorial::dismiss) }

    EnemyPickerContent(
        session = session,
        isBusy = viewModel.isBusy,
        onOpenSettings = onOpenSettings,
        onShowTutorial = tutorial::show,
        onDraw = onDraw,
        onOpenToken = { index -> zoom = ZoomState(listOf(index), 0); summonGrid = null; summonZoom = null },
        // Reopening a batch from the Draw Log (#203) is fully identical to the grid a fresh
        // draw opens - same GridState, same TokenGridDialog, same #197 checkboxes and dismiss - so
        // this just sets the same `gridState` `onDraw`'s N>1 branch does.
        onOpenBatch = { indices -> gridState = GridState(indices); zoom = null; summonGrid = null; summonZoom = null },
        onOpenDefeatDialog = { index -> defeatDialogIndex = index },
        onOpenContents = { pileId -> contentsPileId = pileId },
        onOpenHeldRewards = { heldRewardsOpen = true },
        currentChildOf = currentChildOf,
        // Both fire only once the user confirms (pendingReset -> the "Reset piles?" AlertDialog).
        // Closing the sheet is part of that confirmed action, so a cancelled confirm leaves the sheet
        // and its staged edits in place rather than silently discarding them.
        onRequestReset = {
            pendingReset = { scope.launch { viewModel.reset() }; showSetupSheet = false }
        },
        onRequestApplyConfig = { tokenSet, replacement ->
            pendingReset = {
                scope.launch { viewModel.applyConfig(tokenSet, replacement) }
                showSetupSheet = false
            }
        },
        showSetupSheet = showSetupSheet,
        onSetShowSetupSheet = { showSetupSheet = it },
    )

    // --- Dialogs, driven by the state above ---

    // Composed before `zoom` below so, when a grid cell opens a detail, the zoom dialog's window
    // is added after the grid's and stacks on top of it.
    gridState?.let { grid ->
        TokenGridDialog(
            state = grid,
            log = session.drawLog,
            title = "${grid.logIndices.size} tokens drawn",
            showDefeatToggle = true,
            currentChildOf = currentChildOf,
            onOpenDetail = { position -> zoom = ZoomState(grid.logIndices, position); summonGrid = null; summonZoom = null },
            onToggleDefeated = { index, defeated -> requestSetDefeated(index, defeated, null) },
            // Tapping a discarded cell's bin icon returns it to the board (issue #379), the mirror
            // of tapping a defeated cell's filled checkmark to un-defeat it.
            onReturnDiscarded = { index -> requestSetDiscarded(index, false, null) },
            onDismiss = { gridState = null; zoom = null; summonGrid = null; summonZoom = null },
        )
    }

    // The held-faction-rewards grid (issue #252), opened from the pinned Draw Log entry. Composed
    // before `zoom` below so a reward's effect zoom (opened by tapping a cell) stacks on top of it,
    // and dismissing that zoom falls back to this grid - the same before/after trick the enemy
    // grid/zoom pair uses. `heldRewardIndices` is derived live from the session, so spending a token
    // (which flips its defeated flag) drops it out of the grid on the next recomposition.
    val heldRewardIndices = session.drawLog.indices.filter {
        session.drawLog[it].pile.isFactionReward && !session.drawLog[it].defeated
    }
    // If the grid is open but the last held token was just spent, close it - as a side effect
    // (LaunchedEffect) rather than a state write during composition.
    LaunchedEffect(heldRewardsOpen, heldRewardIndices.isEmpty()) {
        if (heldRewardsOpen && heldRewardIndices.isEmpty()) heldRewardsOpen = false
    }
    if (heldRewardsOpen && heldRewardIndices.isNotEmpty()) {
        HeldRewardsDialog(
            heldIndices = heldRewardIndices,
            log = session.drawLog,
            onOpenDetail = { index -> zoom = ZoomState(listOf(index), 0); summonGrid = null; summonZoom = null },
            onSpend = { index -> requestSetDefeated(index, true, null) },
            onDismiss = { heldRewardsOpen = false },
        )
    }

    zoom?.let { state ->
        val entry = session.drawLog[state.logIndices[state.index]]
        // A drawn faction reward token gets its own dialog (name + effect text + spend), never the
        // enemy or ruin zoom - it prints no armor/attack/fame and no altar/enemy-draw prompt.
        val reward = FactionRewardTokenCatalogue.byId(entry.tokenId)
        // A drawn RUIN token gets its own dialog (altar prompt / enemy-draw), never the
        // armor/attack/fame enemy zoom - the two components print entirely different things.
        val ruin = RuinTokenCatalogue.byId(entry.tokenId)
        if (reward != null) {
            FactionRewardZoomDialog(
                token = reward,
                entry = entry,
                logIndex = state.logIndices[state.index],
                onToggleSpent = { index, spent -> requestSetDefeated(index, spent, null) },
                onDismiss = { zoom = null; summonGrid = null; summonZoom = null },
            )
        } else if (ruin != null) {
            RuinZoomDialog(
                ruin = ruin,
                entry = entry,
                logIndex = state.logIndices[state.index],
                currentEnemies = session.currentChildrenOf(state.logIndices[state.index]),
                enemyName = { childIndex -> TokenCatalogue.byId(session.drawLog[childIndex].tokenId)?.name ?: session.drawLog[childIndex].tokenId },
                onDrawEnemies = onDrawRuinEnemies,
                onViewEnemies = openRuinEnemies,
                onToggleDefeated = { index, defeated -> requestSetDefeated(index, defeated, null) },
                onDismiss = { zoom = null; summonGrid = null; summonZoom = null },
            )
        } else {
            TokenZoomDialog(
                state = state,
                log = session.drawLog,
                onNavigate = { newIndex -> zoom = state.copy(index = newIndex); summonGrid = null; summonZoom = null },
                onShowInfo = { token -> infoToken = token },
                onToggleDefeated = { index, defeated -> requestSetDefeated(index, defeated, null) },
                canDiscard = { index -> session.canDiscard(index) },
                onSetDiscarded = { index, discarded -> requestSetDiscarded(index, discarded, null) },
                onSummon = onSummon,
                onViewSummoned = onViewSummoned,
                currentChildrenOf = { index -> session.currentChildrenOf(index) },
                // Only clears the detail dialog - if it was opened from the grid, the grid (still set
                // above) reappears underneath; a top-level zoom (gridState null) just closes. Also
                // clears any Summon Draw nested under this entry - it only makes sense while this
                // entry's own zoom is open.
                onDismiss = { zoom = null; summonGrid = null; summonZoom = null },
            )
        }
    }

    // Summon Draw result (nested under `zoom` above, not under `gridState`) - same before/after
    // composition-order trick as the top-level grid/zoom pair, so window stacking is correct.
    summonGrid?.let { grid ->
        TokenGridDialog(
            state = grid,
            log = session.drawLog,
            title = "${grid.logIndices.size} tokens summoned",
            // A Summon Draw child is never independently marked defeated - the summoner's own
            // Defeat flag resolves the whole encounter (see `CONTEXT.md`'s "Summon Draw").
            showDefeatToggle = false,
            onOpenDetail = { position -> summonZoom = ZoomState(grid.logIndices, position) },
            onToggleDefeated = { _, _ -> },
            onDismiss = { summonGrid = null; summonZoom = null },
        )
    }

    summonZoom?.let { state ->
        SummonedChildZoomDialog(
            state = state,
            log = session.drawLog,
            onNavigate = { newIndex -> summonZoom = state.copy(index = newIndex) },
            onShowInfo = { token -> infoToken = token },
            onDismiss = { summonZoom = null },
        )
    }

    // Drop a stale open-contents selection if its pile disappears - e.g. an Apply & Reset that
    // changes the Token Set so this pile no longer exists. Without this, `contentsPileId` would
    // linger (the guard below just skips rendering) and could re-open the dialog unbidden if that
    // same pile id later returned.
    LaunchedEffect(session.piles.keys, contentsPileId) {
        if (contentsPileId != null && contentsPileId !in session.piles) contentsPileId = null
    }

    // The "view draw pile" contents dialog (issue #231). Composed before the info dialogs below so
    // that tapping a cell (which opens infoToken/infoRuin) stacks that detail window on top of it.
    contentsPileId?.let { pileId ->
        // The pile may vanish if the token set changes while this is open; guard with a null-safe let.
        session.piles[pileId]?.let { pile ->
            PileContentsDialog(
                pileId = pileId,
                pile = pile,
                withReplacement = session.drawWithReplacement,
                onOpenEnemyInfo = { token -> infoToken = token },
                onOpenRuinInfo = { ruin -> infoRuin = ruin },
                onOpenRewardInfo = { reward -> infoReward = reward },
                onDismiss = { contentsPileId = null },
            )
        }
    }

    infoToken?.let { token ->
        TokenInfoDialog(token = token, onDismiss = { infoToken = null })
    }

    infoRuin?.let { ruin ->
        RuinInfoDialog(ruin = ruin, onDismiss = { infoRuin = null })
    }

    infoReward?.let { reward ->
        RewardInfoDialog(token = reward, onDismiss = { infoReward = null })
    }

    defeatDialogIndex?.let { index ->
        val entry = session.drawLog[index]
        DefeatDialog(
            entry = entry,
            canDiscard = session.canDiscard(index),
            onSave = { defeated, discarded, note ->
                // The dialog's two switches are mutually exclusive; routeDefeatDialogSave picks the
                // one session call that state needs (see its doc), and `when` on the sealed result
                // dispatches it.
                when (val save = routeDefeatDialogSave(entry, defeated, discarded)) {
                    is DefeatDialogSave.SetDiscarded -> requestSetDiscarded(index, save.discarded, note)
                    is DefeatDialogSave.SetDefeated -> requestSetDefeated(index, save.defeated, note)
                }
                defeatDialogIndex = null
            },
            onDismiss = { defeatDialogIndex = null },
        )
    }

    pendingReset?.let { action ->
        AlertDialog(
            onDismissRequest = { pendingReset = null },
            title = { Text("Reset piles?") },
            text = { Text("This shuffles every pile back to full and clears the Draw Log. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = { action(); pendingReset = null }) { Text("Reset") }
            },
            dismissButton = { TextButton(onClick = { pendingReset = null }) { Text("Cancel") } },
        )
    }

    // Shown when an un-defeat was blocked (issue #251) - see [requestSetDefeated]. Rare: the token has
    // already cycled back into the pile and been re-drawn, so it can't be returned to the board.
    if (undefeatBlocked) {
        AlertDialog(
            onDismissRequest = { undefeatBlocked = false },
            title = { Text("Can't undo this defeat") },
            text = { Text("This token has already been reshuffled back into its pile and drawn again, so it can no longer be returned to the board. A pile Reset clears this up.") },
            confirmButton = { TextButton(onClick = { undefeatBlocked = false }) { Text("OK") } },
        )
    }

    if (undiscardBlocked) {
        AlertDialog(
            onDismissRequest = { undiscardBlocked = false },
            title = { Text("Can't undo this discard") },
            text = { Text("This token has already been reshuffled back into its pile and drawn again, so it can no longer be returned to the board. A pile Reset clears this up.") },
            confirmButton = { TextButton(onClick = { undiscardBlocked = false }) { Text("OK") } },
        )
    }
}

/**
 * Immutable UI state for the zoom dialog: the Draw Log indices of the batch being viewed (chronological
 * indices into [EnemyPickerSession.drawLog], not token ids - two entries can share a token id) and
 * which position in that batch is on screen for the "x of y" swipe.
 */
internal data class ZoomState(val logIndices: List<Int>, val index: Int)

/** Immutable UI state for the multi-draw grid overview (#197): the Draw Log indices of one batch. */
internal data class GridState(val logIndices: List<Int>)

/**
 * The scrollable body of the Enemy Picker: a card per [TokenPile], two per row (#192), the Draw
 * Log, and the staged config section - plus a bottom [DrawBar] that fires a draw across every pile
 * with a nonzero stepper (#192). Stateless apart from the staged per-pile quantities and the staged
 * config edits, which it owns because neither belongs in the persisted session.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnemyPickerContent(
    session: EnemyPickerSession,
    isBusy: Boolean,
    onOpenSettings: () -> Unit,
    onShowTutorial: () -> Unit,
    onDraw: (Map<TokenPileId, Int>, Boolean) -> Unit,
    onOpenToken: (Int) -> Unit,
    onOpenBatch: (List<Int>) -> Unit,
    onOpenDefeatDialog: (Int) -> Unit,
    onOpenContents: (TokenPileId) -> Unit,
    onOpenHeldRewards: () -> Unit,
    currentChildOf: (Int) -> DrawLogEntry?,
    onRequestReset: () -> Unit,
    onRequestApplyConfig: (Set<Expansion>, Boolean) -> Unit,
    // Setup-sheet visibility is hoisted to the caller (issue #199) so a *confirmed* Apply & Reset /
    // Reset piles can close the sheet, while a cancelled confirm leaves it open with staged edits.
    showSetupSheet: Boolean,
    onSetShowSetupSheet: (Boolean) -> Unit,
) {
    // Staged draw quantities, keyed by pile (#192): 0/absent means "not part of the next draw."
    // Lives here rather than inside each PileCard so the bottom DrawBar can see every pile's total
    // and reset them all at once after firing - a plain `remember`, like ConfigSection's staging
    // below, since losing this on rotation is a minor inconvenience, not lost game state.
    var quantities by remember { mutableStateOf<Map<TokenPileId, Int>>(emptyMap()) }
    val totalQuantity = quantities.values.sum()
    // The Apocalypse Dragon "possess this draw" toggle: only meaningful when the POSSESSED pile
    // exists (AD in the Token Set). Staged like `quantities` - a plain remember, since losing it on
    // rotation is a minor inconvenience, not game state.
    var possess by remember { mutableStateOf(false) }
    val possessedAvailable = TokenPileId.POSSESSED in session.piles
    // Fold availability in here (rather than writing state mid-compose) so a stale `true` left over
    // after AD is removed from the set never actually possesses a draw.
    val effectivePossess = possess && possessedAvailable

    Scaffold(
        topBar = { EnemyPickerTopBar(onOpenSettings = onOpenSettings, onShowTutorial = onShowTutorial) },
        bottomBar = {
            DrawBar(
                total = totalQuantity,
                possessed = effectivePossess,
                enabled = !isBusy && totalQuantity > 0,
                onDraw = {
                    onDraw(quantities.filterValues { it > 0 }, effectivePossess)
                    quantities = emptyMap()
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Setup entry point (issue #199): the token-set summary strip, the first item above the
            // pile cards. Tapping it opens the setup bottom sheet - the piles, Draw Log and Draw bar
            // are all that remain in the scrolling column, so the growing log never buries setup off
            // the bottom. It's an ordinary list item, so it scrolls with the content (not a sticky
            // header); since it's above everything, scrolling back to the top always brings it back.
            item(key = "setup-strip") {
                TokenSetStrip(tokenSet = session.tokenSet, onClick = { onSetShowSetupSheet(true) })
            }

            // One card per pile that exists in this token set, in a stable enum order, two per row.
            val pileIds = TokenPileId.entries.filter { it in session.piles }
            items(pileIds.chunked(2), key = { row -> row.first().name }) { row ->
                // height(IntrinsicSize.Max) sizes the row to its tallest card, so the two cards below
                // (each fillMaxHeight) become equal height even when one pile's count line wraps to two
                // lines ("N to draw · X discarded · Y on board") and its neighbour's doesn't - without
                // this the shorter card was left top-aligned and its stepper floated up out of line
                // with the taller card's (issue #305). Caveat: IntrinsicSize.Max measures each card's
                // intrinsic height, so every composable inside PileCard must support intrinsic
                // measurement - all current ones (Image, Text, IconButton, Spacer) do; a future card
                // child that can't (e.g. a raw drawBehind-sized box) would need a different equal-height
                // approach here.
                Row(
                    Modifier.fillMaxWidth().height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Each card gets equal weight, so a full row (2 cards) splits evenly in half and
                    // a trailing lone card (#192 - today, Ruin) fills the whole row's width instead;
                    // fillMaxHeight then stretches each to the shared row height set above.
                    row.forEach { pileId ->
                        val pile = session.piles.getValue(pileId)
                        // The POSSESSED pile is never drawn on its own (it's consumed by a possessed
                        // draw of circular enemies), so its card is display-only: no stepper, no
                        // tap-to-draw-1.
                        val displayOnly = pileId == TokenPileId.POSSESSED
                        PileCard(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            pileId = pileId,
                            pile = pile,
                            // Tokens drawn from this pile that are still on the board (issue #251) -
                            // derived from the Draw Log, shown alongside the remaining-to-draw count.
                            // For POSSESSED: tokens standing under on-board possessed enemies (#419).
                            onBoard = session.onBoardCount(pileId),
                            withReplacement = session.drawWithReplacement,
                            quantity = quantities[pileId] ?: 0,
                            onQuantityChange = { quantities = quantities + (pileId to it) },
                            // Tap-to-draw-1 (#198): independent of the staged stepper above -
                            // doesn't read or reset `quantities`, just fires its own one-entry draw.
                            // Same "anything left to draw" check the stepper's own `max` already
                            // makes: with replacement a pile never runs out; without, only disabled
                            // once the pile is entirely empty (draw + discard both zero). Never for
                            // the display-only POSSESSED pile.
                            canDrawOne = !isBusy && !displayOnly &&
                                (session.drawWithReplacement || pile.drawPile.size + pile.discardPile.size > 0),
                            onDrawOne = { onDraw(mapOf(pileId to 1), false) },
                            onViewContents = { onOpenContents(pileId) },
                            // Ruins and faction reward tokens are revealed one at a time (one ruin
                            // site / one earned reward), so both drop the batch stepper (issue #252).
                            tapToDrawOnly = pileId == TokenPileId.RUIN || pileId.isFactionReward,
                            displayOnly = displayOnly,
                        )
                    }
                }
            }

            // The Apocalypse Dragon possess toggle (issue #189): shown only when the POSSESSED pile
            // exists. When on, the next Draw pairs every staged circular enemy with a possessed token
            // to form composite possessed enemies (docs/rules/apocalypse-dragon.md).
            if (possessedAvailable) {
                item(key = "possess-toggle") {
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            LabeledSwitch(
                                label = "Possess this draw",
                                checked = possess,
                                onCheckedChange = { possess = it },
                            )
                            Text(
                                "Each enemy in the next draw is paired with a possessed token (Apocalypse Dragon).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item(key = "draw-log") {
                DrawLogSection(
                    log = session.drawLog,
                    onOpenToken = onOpenToken,
                    onOpenBatch = onOpenBatch,
                    onOpenDefeatDialog = onOpenDefeatDialog,
                    onOpenHeldRewards = onOpenHeldRewards,
                    currentChildOf = currentChildOf,
                )
            }

        }

        // The setup bottom sheet (issue #199): holds the former ConfigSection, opened from the
        // token-set strip above. Only composed while open, so its staged edits reseed from the live
        // session each time it opens.
        if (showSetupSheet) {
            // skipPartiallyExpanded: open fully (it's a form to fill, not a peek). verticalScroll on
            // the content below: the checkboxes + switch + button row can be taller than a short or
            // landscape screen, and a plain Column wouldn't scroll - so Apply & Reset stays reachable.
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { onSetShowSetupSheet(false) },
                sheetState = sheetState,
            ) {
                ConfigSection(
                    currentTokenSet = session.tokenSet,
                    currentReplacement = session.drawWithReplacement,
                    isBusy = isBusy,
                    // Just fire the request: the caller shows the destructive-confirm dialog and closes
                    // this sheet only once the reset is *confirmed*, so cancelling the confirm leaves
                    // the sheet open with the user's staged edits intact (not silently discarded).
                    onRequestReset = onRequestReset,
                    onRequestApplyConfig = onRequestApplyConfig,
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 24.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EnemyPickerTopBar(onOpenSettings: () -> Unit, onShowTutorial: () -> Unit) {
    // The tutorial (graduation-cap) action sits before the shared settings gear, which is present on
    // every tab's top bar so Settings is reachable from anywhere without its own bottom-nav tab.
    TopAppBar(
        title = { Text("Enemies") },
        actions = {
            TutorialAction(onClick = onShowTutorial)
            SettingsAction(onClick = onOpenSettings)
        },
    )
}

/**
 * The bottom bar's single global draw action (#192): always visible, disabled while nothing is
 * staged (`total == 0`) rather than hidden, so the bar's presence never jumps around as steppers
 * change.
 */
@Composable
private fun DrawBar(total: Int, possessed: Boolean, enabled: Boolean, onDraw: () -> Unit) {
    BottomAppBar {
        Button(
            onClick = onDraw,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        ) {
            // The label reflects the possess toggle so it's clear the whole batch will be possessed.
            Text(
                when {
                    total == 0 -> "Draw"
                    possessed -> "Draw $total possessed"
                    else -> "Draw $total"
                },
            )
        }
    }
}

/**
 * One pile: its face-down back art (#198 - tapping it draws exactly 1, same shortcut as setting
 * the stepper to 1 and firing "Draw"), name, how many tokens are left / drawn, and a 0..N quantity
 * stepper. Fully "controlled" (no local state of its own) - [quantity] and [onQuantityChange] are
 * hoisted to [EnemyPickerContent] so its bottom [DrawBar] can read every card's total and reset
 * them all at once (#192); there is no per-card Draw button any more, only the art's tap shortcut.
 */
@Composable
private fun PileCard(
    modifier: Modifier = Modifier,
    pileId: TokenPileId,
    pile: TokenPile,
    // How many tokens drawn from this pile are still on the board (undefeated); see [onBoardCount].
    onBoard: Int,
    withReplacement: Boolean,
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    canDrawOne: Boolean,
    onDrawOne: () -> Unit,
    onViewContents: () -> Unit,
    // The RUIN pile is revealed one token at a time (you enter one ruin site), never batched, so it
    // drops the quantity stepper and keeps only the tap-to-draw-1 shortcut (issue #201).
    tapToDrawOnly: Boolean = false,
    // The POSSESSED pile is never drawn on its own - it's consumed alongside a possessed circular
    // draw (the possess toggle), so its card is a pure display: count + composition, no draw control.
    displayOnly: Boolean = false,
) {
    // The three states are shown as three separate counts (issue #251), never folded together: the
    // face-down draw pile ([toDraw]), the [discarded] pile (defeated tokens that only re-enter the
    // draw pile on a Replenish - NOT drawable now, so kept out of [toDraw] so defeating a token no
    // longer makes the "to draw" count jump back up), and on-board tokens (held out of both piles).
    // A draw can still pull more than [toDraw] because an empty draw pile replenishes from the
    // discard mid-draw - that larger capacity drives the stepper/tap-to-draw below, not this label.
    val toDraw = pile.drawPile.size
    val discarded = pile.discardPile.size

    ElevatedCard(modifier = modifier) {
        Column(
            // fillMaxWidth so horizontalAlignment centers each child across the card's full width.
            // fillMaxHeight so this Column fills the card, which the row stretched to the tallest
            // card's height - that's what lets the weighted Spacer below push the control to the
            // bottom edge (issue #305). No verticalArrangement on this outer Column: the top block
            // (inner Column) owns the 6.dp inter-item spacing, and the control keeps a fixed 6.dp gap
            // above it, so the card is spaced exactly as before the fix (just taller when a row-mate
            // is). Bottom padding trimmed - the control needs less breathing room below it than above.
            Modifier.fillMaxWidth().fillMaxHeight().padding(start = 12.dp, top = 12.dp, end = 12.dp, bottom = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top block: pile face, name, and count line, keeping the original 6.dp spacing between them.
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // clickable + enabled gates the tap-to-draw-1 shortcut on canDrawOne (busy / pile
                // empty), same conditions the stepper's own max already enforces below.
                Box(modifier = Modifier.clickable(enabled = canDrawOne, onClick = onDrawOne)) {
                    PileBackFace(pileId = pileId, size = 72.dp)
                }
                Text(pileId.displayName(), style = MaterialTheme.typography.titleMedium)
                // The count line doubles as the "view draw pile" trigger (issue #231): primary-colored
                // and underlined so it reads as tappable, opening the pile-composition dialog. With
                // replacement nothing depletes, so the counts are meaningless - hide them and say so.
                // Otherwise it shows what's left to draw and, when any, how many are still on the board.
                Text(
                    text = if (withReplacement) {
                        "View pile · never depletes"
                    } else {
                        buildString {
                            // Three distinct states, each only shown when non-zero; "Nothing to draw"
                            // stands in for a zero draw pile *and* zero discard (all tokens on the board).
                            if (toDraw == 0 && discarded == 0) append("Nothing to draw")
                            else append("$toDraw to draw")
                            if (discarded > 0) append(" · $discarded discarded")
                            if (onBoard > 0) append(" · $onBoard on board")
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(textDecoration = TextDecoration.Underline),
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.clickable(onClick = onViewContents),
                )
            }
            // weight(1f) eats the card's spare height so the control sits at the bottom edge, aligned
            // across a row no matter how many lines the count above wrapped to (issue #305). The fixed
            // 6.dp below it keeps the same count->control gap the top block uses. Every card ends in
            // exactly one control - a stepper, or a "Tap to reveal" / "Drawn with enemies" hint - so
            // this bottom-aligns them uniformly.
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.height(6.dp))
            if (displayOnly) {
                // POSSESSED: not drawn on its own, so a hint stands in for the missing control.
                Text(
                    "Drawn with enemies",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (tapToDrawOnly) {
                // No stepper for the RUIN pile - a subtle hint that its face is the whole control.
                Text(
                    "Tap to reveal",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                QuantityStepper(
                    quantity = quantity,
                    onQuantityChange = onQuantityChange,
                    // The batch cap is the full drawable capacity - draw pile *plus* discard, since an
                    // empty draw pile replenishes from the discard mid-draw - not just [toDraw] (which
                    // is now the face-down draw pile alone). Without replacement only; with it, no cap.
                    max = if (withReplacement) MAX_BATCH else (toDraw + discarded).coerceAtMost(MAX_BATCH),
                )
            }
        }
    }
}

/** A compact "− N +" stepper clamped to 0..[max] (#192 - 0 means "not part of the next draw"). */
@Composable
private fun QuantityStepper(quantity: Int, onQuantityChange: (Int) -> Unit, max: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        // Shrunk below IconButton's default 48.dp touch target - the pile cards are dense,
        // repeated controls rather than a one-off action, so the extra tap padding just added
        // unused height to every card.
        IconButton(
            onClick = { onQuantityChange((quantity - 1).coerceAtLeast(0)) },
            enabled = quantity > 0,
            modifier = Modifier.size(32.dp),
        ) {
            Icon(Icons.Filled.Remove, contentDescription = "One fewer")
        }
        Text("$quantity", style = MaterialTheme.typography.titleMedium)
        IconButton(
            onClick = { onQuantityChange((quantity + 1).coerceAtMost(max)) },
            enabled = quantity < max,
            modifier = Modifier.size(32.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "One more")
        }
    }
}

/**
 * The Draw Log (see `CONTEXT.md`'s "Draw Log"): newest-first, split into the batches still **on the
 * board** (top) and the **defeated** ones (dimmed, below). Since #203, one row is one *batch*
 * (a shared [DrawLogEntry.batchId]), not one token - a size-1 batch renders exactly like the old
 * one-row-per-token model ([DrawLogRow], tapping opens that token zoomed), while a size>1 batch
 * collapses into [DrawLogBatchRow] and tapping it reopens the same grid overview a fresh draw would
 * (#203's "fully identical" call - no separate read-only mode). A batch stays "on the board" until
 * every member is defeated (#203), so it moves exactly once rather than flapping between sections as
 * individual members get cleared.
 */
@Composable
private fun DrawLogSection(
    log: List<DrawLogEntry>,
    onOpenToken: (Int) -> Unit,
    onOpenBatch: (List<Int>) -> Unit,
    onOpenDefeatDialog: (Int) -> Unit,
    onOpenHeldRewards: () -> Unit,
    currentChildOf: (Int) -> DrawLogEntry?,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Draw Log", style = MaterialTheme.typography.titleLarge)
        if (log.isEmpty()) {
            Text("No tokens drawn yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            return@Column
        }

        // groupDrawLog already excludes Summon Draw children (parentIndex != null) and returns
        // newest-batch-first - see its own doc comment for why.
        val groups = groupDrawLog(log)
        // Faction reward groups (issue #252) are always single-token (earned one at a time), and get
        // special treatment: the *held* (un-spent) ones collapse into one pinned entry at the top,
        // while the *spent* ones drop into the Defeated section as ordinary dimmed rows.
        val (rewardGroups, normalGroups) = groups.partition { log[it.logIndices.first()].pile.isFactionReward }
        val heldRewardCount = rewardGroups.count { !log[it.logIndices.first()].defeated }
        val spentRewardGroups = rewardGroups.filter { log[it.logIndices.first()].defeated }

        // "Off the board" = defeated, or discarded without being defeated (issue #379).
        val onBoard = normalGroups.filter { !it.allOffBoard(log) }
        val defeated = normalGroups.filter { it.allOffBoard(log) }
        // Name the lower section for what's in it: plain "Defeated" unless a discarded-undefeated
        // token sits there too.
        val anyDiscarded = defeated.any { group -> group.logIndices.any { log[it].discarded } }

        // The single pinned "Faction rewards held: N" entry, always at the very top of the log.
        if (heldRewardCount > 0) {
            PinnedHeldRewardsRow(count = heldRewardCount, onClick = onOpenHeldRewards)
        }

        val hasDefeated = defeated.isNotEmpty() || spentRewardGroups.isNotEmpty()
        // Only show the section headers once there's actually a split to label; a fresh log with
        // nothing defeated/spent yet is just a flat newest-first list.
        val showHeaders = onBoard.isNotEmpty() && hasDefeated

        if (onBoard.isNotEmpty()) {
            if (showHeaders) Text("On the board", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            onBoard.forEach { group ->
                DrawLogGroupRow(group, log, onOpenToken, onOpenBatch, onOpenDefeatDialog, currentChildOf)
            }
        }
        if (hasDefeated) {
            Text(
                if (anyDiscarded) "Defeated or discarded" else "Defeated",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            defeated.forEach { group ->
                DrawLogGroupRow(group, log, onOpenToken, onOpenBatch, onOpenDefeatDialog, currentChildOf)
            }
            // Spent faction reward tokens sit here too, as ordinary dimmed rows (issue #252's
            // "spent -> dimmed history"), newest first like everything else.
            spentRewardGroups.forEach { group ->
                DrawLogGroupRow(group, log, onOpenToken, onOpenBatch, onOpenDefeatDialog, currentChildOf)
            }
        }
    }
}

/**
 * The single pinned Draw Log entry (issue #252) that collapses every currently-held faction reward
 * token into one row at the top of the log - tapping it opens the [HeldRewardsDialog] grid. Styled
 * like a [DrawLogRow] but with a distinct tinted background so it reads as a persistent summary
 * rather than one more drawn token.
 */
@Composable
private fun PinnedHeldRewardsRow(count: Int, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Faction rewards held: $count",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
                Text(
                    "Tap to view or spend",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            TextButton(onClick = onClick) { Text("View") }
        }
    }
}

/** Dispatches one [DrawLogGroup] to [DrawLogRow] (size 1, unchanged single-token row) or
 * [DrawLogBatchRow] (size > 1, collapsed batch row) - the one place that decides which of the two
 * a group renders as. */
@Composable
private fun DrawLogGroupRow(
    group: DrawLogGroup,
    log: List<DrawLogEntry>,
    onOpenToken: (Int) -> Unit,
    onOpenBatch: (List<Int>) -> Unit,
    onOpenDefeatDialog: (Int) -> Unit,
    currentChildOf: (Int) -> DrawLogEntry?,
) {
    if (group.logIndices.size == 1) {
        val index = group.logIndices.single()
        DrawLogRow(index, log[index], onOpenToken, onOpenDefeatDialog, currentChildOf(index))
    } else {
        DrawLogBatchRow(group, log, onOpenBatch)
    }
}

/**
 * One Draw Log row. [summonedChild] (issue #191) is the entry's current Summon Draw child, if any -
 * shown as a small circular thumbnail of its own art before the name, the row's lightweight version
 * of the grid cell's superimposed badge (the row has no full-size art of its own to superimpose onto).
 */
@Composable
private fun DrawLogRow(
    index: Int,
    entry: DrawLogEntry,
    onOpenToken: (Int) -> Unit,
    onOpenDefeatDialog: (Int) -> Unit,
    summonedChild: DrawLogEntry?,
) {
    val token = TokenCatalogue.byId(entry.tokenId)
    // A ruin id resolves in the ruin catalogue instead (a sibling type, not an EnemyToken); a
    // faction reward id in its own catalogue (issue #252) - the three id namespaces are disjoint.
    val ruin = if (token == null) RuinTokenCatalogue.byId(entry.tokenId) else null
    val reward = if (token == null && ruin == null) FactionRewardTokenCatalogue.byId(entry.tokenId) else null
    val summonedChildToken = summonedChild?.let { TokenCatalogue.byId(it.tokenId) }
    // A possessed enemy (Apocalypse Dragon) shows its composite face as the leading thumbnail.
    val possessed = entry.possessedToken()
    // Defeated/spent/discarded rows are de-emphasised (dimmed name), since the on-board enemies are
    // what still needs attention.
    val nameColor = if (entry.offBoard) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
    val hasLeadingFace = ruin != null || reward != null || summonedChildToken != null || (possessed != null && token != null)
    // A reward token's "defeated" flag means "spent", so its toggle reads differently.
    val doneDesc = when {
        reward != null -> if (entry.defeated) "Spent" else "Mark spent"
        entry.discarded -> "Discarded"
        else -> if (entry.defeated) "Defeated" else "Mark defeated"
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // A ruin shows its own hexagonal face; a reward shows its square tile face; an enemy row
            // instead shows its current Summon Draw child (if any) as the leading thumbnail.
            if (ruin != null) {
                RuinTokenFace(ruin = ruin, size = 32.dp)
            } else if (reward != null) {
                FactionRewardTokenFace(token = reward, size = 32.dp)
            } else if (possessed != null && token != null) {
                PossessedEnemyFace(circular = token, possessed = possessed, size = 32.dp)
            } else if (summonedChildToken != null) {
                EnemyTokenFace(token = summonedChildToken, size = 32.dp)
            }
            Column(Modifier.weight(1f).padding(start = if (hasLeadingFace) 8.dp else 0.dp)) {
                Text(
                    token?.name ?: ruin?.let { if (it.isAltar) "Ancient Altar" else "Enemies with Treasure" } ?: reward?.name ?: entry.tokenId,
                    style = MaterialTheme.typography.bodyLarge,
                    color = nameColor,
                )
                Text(
                    text = entry.pile.displayName() +
                        (if (possessed != null) " · Possessed" else "") +
                        // Labelled so a discarded row can't be mistaken for a defeated one (#379).
                        (if (entry.discarded) " · Discarded" else "") +
                        (if (entry.note.isNotBlank()) " · ${entry.note}" else ""),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = { onOpenToken(index) }) { Text("View") }
            IconButton(onClick = { onOpenDefeatDialog(index) }) {
                // A discarded entry (issue #379) gets the bin icon, not a checkmark, so it never reads
                // as defeated; tapping still opens the Defeat dialog, where it can be changed.
                Icon(
                    imageVector = when {
                        entry.discarded -> Icons.Filled.Delete
                        entry.defeated -> Icons.Filled.CheckCircle
                        else -> Icons.Outlined.CheckCircle
                    },
                    contentDescription = doneDesc,
                    tint = if (entry.defeated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * A collapsed Draw Log row for a batch of more than one token (#203): up to
 * [BATCH_ROW_THUMBNAIL_CAP] small art thumbnails (+N for the rest), an "N tokens drawn" title, and a
 * subtitle with the pile name - only when every member shares one, since #192 will eventually allow
 * a batch to span piles, and #192 already decided per-token pile labels aren't needed once art color
 * conveys it - plus on-board/defeated counts. No Defeat control of its own: defeating a batch member
 * only happens through the grid's own checkboxes ([TokenGridDialog]/#197), which [onOpenBatch] reopens
 * (tapping the row or its "View" button both fire it - either the whole card or just the button is a
 * fine tap target here, since there's nothing else on the row to conflict with).
 */
@Composable
private fun DrawLogBatchRow(group: DrawLogGroup, log: List<DrawLogEntry>, onOpenBatch: (List<Int>) -> Unit) {
    val entries = group.logIndices.map { log[it] }
    val onBoardCount = entries.count { !it.offBoard }
    val defeatedCount = entries.count { it.defeated }
    // Discarded-undefeated members (issue #379) are counted separately, and only mentioned if any.
    val discardedCount = entries.count { it.discarded }
    val counts = "$onBoardCount on board, $defeatedCount defeated" + (if (discardedCount > 0) ", $discardedCount discarded" else "")
    val pileLabel = entries.map { it.pile }.distinct().singleOrNull()?.displayName()
    val subtitle = listOfNotNull(pileLabel, counts).joinToString(" · ")

    Card(modifier = Modifier.fillMaxWidth().clickable { onOpenBatch(group.logIndices) }) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                entries.take(BATCH_ROW_THUMBNAIL_CAP).forEach { entry ->
                    val token = TokenCatalogue.byId(entry.tokenId)
                    val possessed = entry.possessedToken()
                    if (token != null) {
                        // A possessed batch member shows its composite face, matching the grid/zoom.
                        if (possessed != null) PossessedEnemyFace(circular = token, possessed = possessed, size = 32.dp)
                        else EnemyTokenFace(token = token, size = 32.dp)
                    }
                }
                if (entries.size > BATCH_ROW_THUMBNAIL_CAP) {
                    Text(
                        "+${entries.size - BATCH_ROW_THUMBNAIL_CAP}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text("${entries.size} tokens drawn", style = MaterialTheme.typography.bodyLarge)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = { onOpenBatch(group.logIndices) }) { Text("View") }
        }
    }
}

/**
 * The setup entry point (issue #199): a one-line strip at the top of the Enemy Picker's content,
 * above the pile cards (an ordinary list item, so it scrolls with the content rather than sticking),
 * that opens the setup [bottom sheet][ConfigSection] when tapped. It replaces the old bottom-of-screen
 * config section, which the ever-growing Draw Log used to bury.
 *
 * Kept deliberately quiet - a plain tinted row, not a loud button - because setup is a once-per-game
 * action: it should stay out of the way yet remain discoverable (it sits in the content, where the
 * eye lands, not in the low-attention top bar). Its label doubles as a "what's in play" readout via
 * [tokenSetSummary], which guarantees a single line for any combination of token sets.
 */
@Composable
private fun TokenSetStrip(tokenSet: Set<Expansion>, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = tokenSetSummary(tokenSet),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                // maxLines + ellipsis is the hard floor guaranteeing one line even if tokenSetSummary
                // ever produced something too long for the strip (issue #199).
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            // A "tune" (sliders) glyph, not a second gear - the top-bar gear is the app-wide Settings,
            // deliberately distinct from this per-game token-set setup.
            Icon(
                Icons.Filled.Tune,
                contentDescription = "Edit token sets",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

/**
 * The config section: staged [Token Set][Expansion] checkboxes and the Draw with Replacement toggle,
 * committed together by "Apply & Reset" (so editing two expansions doesn't prompt twice), plus a
 * standalone "Reset piles" button. Staging is local state, seeded once from the current session.
 */
@Composable
private fun ConfigSection(
    currentTokenSet: Set<Expansion>,
    currentReplacement: Boolean,
    isBusy: Boolean,
    onRequestReset: () -> Unit,
    onRequestApplyConfig: (Set<Expansion>, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Seeded once from the live session; thereafter the user's edits are independent of draws.
    var stagedSet by remember { mutableStateOf(currentTokenSet) }
    var stagedReplacement by remember { mutableStateOf(currentReplacement) }

    val dirty = stagedSet != currentTokenSet || stagedReplacement != currentReplacement

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Setup", style = MaterialTheme.typography.titleLarge)
        Text("Which expansions' tokens are in this game's piles.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)

        Expansion.entries.forEach { expansion ->
            LabeledCheckbox(
                label = expansion.displayName(),
                checked = expansion in stagedSet,
                onCheckedChange = { checked ->
                    stagedSet = if (checked) stagedSet + expansion else stagedSet - expansion
                },
            )
        }

        LabeledSwitch(
            label = "Draw with replacement",
            checked = stagedReplacement,
            onCheckedChange = { stagedReplacement = it },
        )

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = onRequestReset, enabled = !isBusy) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Text("Reset piles", modifier = Modifier.padding(start = 8.dp))
            }
            Button(
                onClick = { onRequestApplyConfig(stagedSet, stagedReplacement) },
                // Apply only makes sense with a non-empty set and pending changes.
                enabled = !isBusy && dirty && stagedSet.isNotEmpty(),
            ) {
                Text("Apply & Reset")
            }
        }
    }
}

/** Largest number of tokens a single stepper draw allows - a sanity cap, well above any real need. */
private const val MAX_BATCH = 20

/**
 * The line printed on **every** faction reward token (issue #252): it can always be cashed in instead
 * of used. Held once here rather than in each token's [FactionRewardToken.effectText] (it's identical
 * across all 24 token types / 48 tokens), and shown as a footer under whichever reward is on screen. Not
 * scored - the player takes the Fame/Influence themselves (ADR-0006).
 */
internal const val FACTION_REWARD_DISCARD_FOOTER = "Or discard during interactions for 1 Fame or 3 Influence."

/** Grid cell min width (#197): sized so the common 2-6 token batch reads as a comfortably large grid. */
internal val GRID_CELL_MIN_SIZE = 96.dp

/** Grid dialog max height (#197): a batch taller than this scrolls internally instead of growing the dialog. */
internal val GRID_MAX_HEIGHT = 400.dp

/** Size of a superimposed summoned-child thumbnail (issue #191), relative to the summoner's own art. */
internal const val SUMMON_BADGE_SCALE = 0.45f

/** Most thumbnails a collapsed Draw Log batch row shows before summarizing the rest as "+N" (#203). */
private const val BATCH_ROW_THUMBNAIL_CAP = 4

/**
 * Vertical spacing between stacked summoned-child badges (a two-summon token), relative to the art
 * size. **Negative on purpose**: the badges slightly overlap (the lower one drawn on top). A
 * summoned token is narrated only by its attacks/abilities, never its Armor/Fame, so overlapping
 * those printed numbers costs nothing and keeps the pair reading as one clustered "who's fighting" cue.
 */
internal const val SUMMON_STACK_GAP = -0.10f

/**
 * "Armor 3 · Fame 2" summary line for a token. Deliberately *excludes* the attack (#178): the
 * attack(s) are listed in full just below this line in the zoom, so repeating them here was
 * redundant. An Elusive token shows both Armor values as "3/6" (lower/higher) - the higher one is
 * what a player faces until they block all its attacks (Lost Legion, "Elusive"), so hiding it would
 * be misleading; the "Elusive" ability entry in the "?" window explains which value applies when.
 * A token with a printed Reputation change (Lost Legion Thugs/Heroes) appends it as "· Reputation
 * +1" / "-1"; the common `reputation == 0` case adds nothing. A Shades of Tezla token with the
 * Defend ability appends "· Defend N" beside its Armor (the value it adds to the first enemy
 * attacked); the "Defend N" entry in the "?" window explains the timing.
 */
internal fun EnemyToken.statLine(): String {
    val armorText = if (elusiveArmor != null) "$armor/$elusiveArmor" else "$armor"
    // Defend sits beside Armor since it's an Armor-boosting defensive trait (Shades of Tezla).
    val defendText = if (defend != null) " · Defend $defend" else ""
    // "%+d" formats with an explicit sign (+1 / -1), matching the token's own +/- Reputation icon.
    val reputationText = if (reputation != 0) " · Reputation %+d".format(reputation) else ""
    return "Armor $armorText$defendText · Fame $fame$reputationText"
}

/** The possessed token paired with this entry (an Apocalypse Dragon composite), or null for an ordinary draw. */
internal fun DrawLogEntry.possessedToken(): PossessedToken? = possessedTokenId?.let { PossessedTokenCatalogue.byId(it) }

/**
 * "Armor X · Fame Y" summary for a possessed enemy's *summed* stats (docs/rules/apocalypse-dragon.md)
 * - the composite counterpart to [EnemyToken.statLine]. Shows both Armor values as "lower/higher"
 * when the circular enemy is Elusive (its higher value is boosted by the same Armor delta). The
 * attack(s) and Psychic Attack are listed separately in the zoom, so - like [EnemyToken.statLine] -
 * they're left off this line.
 */
internal fun PossessedEnemyStats.statLine(): String {
    val armorText = if (elusiveArmor != null) "$armor/$elusiveArmor" else "$armor"
    // Defend / Reputation are carried through from the circular enemy (a possessed Shades or Lost
    // Legion enemy still prints them), mirroring EnemyToken.statLine().
    val defendText = if (defend != null) " · Defend $defend" else ""
    val reputationText = if (reputation != 0) " · Reputation %+d".format(reputation) else ""
    return "Armor $armorText$defendText · Fame $fame$reputationText"
}

/**
 * The possessed Attack delta a summoned child inherits from its summoner, or 0. When a **possessed
 * summoner**'s topmost attack is a Summon, its Attack delta modifies the *summoned* token's topmost
 * attack instead (rulebook p.7); this resolves that delta from the child's parent entry so the child
 * zoom can apply it via [PossessedEnemy.withTopmostAttackDelta]. Returns 0 for any child whose parent
 * isn't a possessed summoner.
 */
internal fun summonDeltaFor(entryIndex: Int, log: List<DrawLogEntry>): Int {
    val entry = log[entryIndex]
    val parentIndex = entry.parentIndex ?: return 0
    val parent = log.getOrNull(parentIndex) ?: return 0
    val parentToken = TokenCatalogue.byId(parent.tokenId) ?: return 0
    val possessed = parent.possessedToken() ?: return 0
    // Rulebook p.7: the possessed Attack delta modifies only the *topmost* summon's summoned token.
    // Children of one summon action share a batchId and are appended in summon-slot order, so the
    // topmost is the first (lowest index) among this child's batch siblings; a second Summon slot
    // (the Lost Legion Dragon Summoner) gets nothing.
    val topmostChild = log.indices.firstOrNull { log[it].parentIndex == parentIndex && log[it].batchId == entry.batchId }
    if (topmostChild != entryIndex) return 0
    return PossessedEnemy.combine(parentToken, possessed).summonAttackDelta
}

/** Player-facing name of a summoned pile, e.g. "Brown enemy" (used in the zoom's "Summons a …" line). */
internal fun TokenPileId.summonName(): String = when (this) {
    TokenPileId.BROWN -> "Brown enemy"
    else -> displayName()
}

/** Player-facing pile name. */
internal fun TokenPileId.displayName(): String = when (this) {
    TokenPileId.GREEN -> "Green enemies"
    TokenPileId.GREY -> "Grey enemies"
    TokenPileId.VIOLET -> "Violet enemies"
    TokenPileId.BROWN -> "Brown enemies"
    TokenPileId.RED -> "Red enemies"
    TokenPileId.WHITE -> "White enemies"
    TokenPileId.RUIN -> "Ruins"
    TokenPileId.POSSESSED -> "Possessed"
    TokenPileId.ELEMENTALIST_REWARDS -> "Elementalist rewards"
    TokenPileId.DARK_CRUSADER_REWARDS -> "Dark Crusader rewards"
    TokenPileId.APOCALYPSE_CULT_REWARDS -> "Apocalypse Cult rewards"
    TokenPileId.COUNCIL_OF_VOID_REWARDS -> "Council of the Void rewards"
}

/**
 * Cap on the whole "Token sets: …" label before the setup strip degrades to a count (issue #199).
 * Measured against the *full* rendered string (the "Token sets: " prefix included), so the number
 * means what the strip actually shows; the Text's maxLines + ellipsis is the ultimate one-line floor.
 */
private const val MAX_TOKEN_SET_SUMMARY_CHARS = 40

/**
 * The one-line label the setup summary strip shows (issue #199): the current [Token Set][Expansion]
 * as text. Names are shown while the whole label fits; once it would overflow one phone line it falls
 * back to "{count} selected", so the strip never wraps for any combination of sets. Iterates
 * [Expansion.entries] so the order is stable regardless of how the set was built. `internal` so its
 * one-line-guarantee contract can be unit-tested (see `TokenSetSummaryTest`).
 */
internal fun tokenSetSummary(sets: Set<Expansion>): String {
    if (sets.isEmpty()) return "Token sets: none"
    val names = Expansion.entries.filter { it in sets }.joinToString(" · ") { it.displayName() }
    val label = "Token sets: $names"
    return if (label.length <= MAX_TOKEN_SET_SUMMARY_CHARS) label else "Token sets: ${sets.size} selected"
}

/** Player-facing expansion name for the Token Set checkboxes. */
private fun Expansion.displayName(): String = when (this) {
    Expansion.BASE -> "Base game"
    Expansion.LOST_LEGION -> "The Lost Legion"
    // Shades of Tezla's enemies come in two factions; each is a separately-selectable token set
    // that mixes into the piles (see Expansion's doc comment), so it gets its own checkbox.
    Expansion.SHADES_OF_TEZLA_ELEMENTALIST -> "Shades of Tezla: Elementalist"
    Expansion.SHADES_OF_TEZLA_DARK_CRUSADER -> "Shades of Tezla: Dark Crusader"
    Expansion.APOCALYPSE_DRAGON -> "The Apocalypse Dragon"
}
