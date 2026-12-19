package com.guyteichman.mageknightbuddy.ui.dummyplayer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.guyteichman.mageknightbuddy.data.TutorialProgressRepository
import com.guyteichman.mageknightbuddy.data.VolkareSessionRepository
import com.guyteichman.mageknightbuddy.domain.CardColor
import com.guyteichman.mageknightbuddy.domain.ManaColor
import com.guyteichman.mageknightbuddy.domain.RaceLevel
import com.guyteichman.mageknightbuddy.domain.Scenario
import com.guyteichman.mageknightbuddy.domain.VolkareCard
import com.guyteichman.mageknightbuddy.domain.VolkareEvent
import com.guyteichman.mageknightbuddy.domain.VolkareSession
import com.guyteichman.mageknightbuddy.ui.components.CardColorMarker
import com.guyteichman.mageknightbuddy.ui.components.CardMarkerInlinePlaceholder
import com.guyteichman.mageknightbuddy.ui.components.LabelPillPicker
import com.guyteichman.mageknightbuddy.ui.components.LabeledSwitch
import com.guyteichman.mageknightbuddy.ui.components.ManaDieMarker
import com.guyteichman.mageknightbuddy.ui.components.NumberField
import com.guyteichman.mageknightbuddy.ui.components.difficultyPillColor
import com.guyteichman.mageknightbuddy.ui.components.label
import com.guyteichman.mageknightbuddy.ui.components.swatch
import com.guyteichman.mageknightbuddy.ui.scenarioart.ScenarioPickerField
import com.guyteichman.mageknightbuddy.ui.tutorial.Tutorial
import com.guyteichman.mageknightbuddy.ui.tutorial.TutorialDialog
import com.guyteichman.mageknightbuddy.ui.tutorial.TutorialKeys
import com.guyteichman.mageknightbuddy.ui.tutorial.rememberScreenTutorialState
import kotlinx.coroutines.launch

/**
 * Volkare mode's setup fields: which Volkare scenario, Race Level, and how many Wounds go in his
 * deck - shown on the shared setup screen (`DummyPlayerScreen.kt`'s `DummyPlayerSetupScreen`)
 * instead of nothing further once "Volkare" is picked in place of a Knight. [woundCountIsCustom]
 * comes straight from [VolkareSetupViewModel] - it only affects the field's label, since
 * [LabelPillPicker] itself has no notion of "no pill selected".
 */
@Composable
fun VolkareSetupFields(
    scenario: Scenario,
    raceLevel: RaceLevel,
    woundCount: Int,
    woundCountIsCustom: Boolean,
    onScenarioSelected: (Scenario) -> Unit,
    onRaceLevelSelected: (RaceLevel) -> Unit,
    onWoundCountChanged: (Int) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        // Art-forward Scenario picker (issue #287) - the same widget the Score Calculator Setup page
        // uses, fed just Volkare's two scenarios. The old flat-pill treatment deliberately used no
        // colour so as not to imply Return vs. Quest is an ordinal difficulty axis; an art banner
        // carries no such ordering either, so that intent is preserved while surfacing each
        // scenario's background.
        ScenarioPickerField(
            selected = scenario,
            onSelected = onScenarioSelected,
            options = listOf(Scenario.VolkaresReturn, Scenario.VolkaresQuest),
        )
        LabelPillPicker(
            label = "Race Level",
            options = RaceLevel.entries,
            selected = raceLevel,
            displayName = { it.name.lowercase().replaceFirstChar(Char::uppercase) },
            color = { difficultyPillColor(it.ordinal, RaceLevel.entries.size) },
            onSelect = onRaceLevelSelected,
        )
        NumberField(
            label = if (woundCountIsCustom) "Wounds in Volkare's deck (custom)" else "Wounds in Volkare's deck",
            value = woundCount.toString(),
            onValueChange = { text -> text.toIntOrNull()?.let(onWoundCountChanged) },
        )
    }
}

/**
 * Volkare mode's AI (turn/round) screen: shows his deck composition and event log, and drives
 * [VolkareAiViewModel.playTurn]/[endRound][VolkareAiViewModel.endRound] -
 * [toggleCityRevealed][VolkareAiViewModel.toggleCityRevealed] - the Volkare counterpart to
 * `DummyPlayerScreen.kt`'s `DummyPlayerAiScreen`, minus any crystal display (Volkare has none) and
 * with an End Round that applies immediately rather than opening a dialog (there's no round-prep
 * offer input to collect - see `CONTEXT.md`'s "Volkare Session" entry, "ending round is purely a
 * player convenience for tracking, not a game mechanic").
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VolkareAiScreen(
    repository: VolkareSessionRepository,
    tutorials: Map<String, Tutorial>,
    tutorialProgress: TutorialProgressRepository,
    onBack: () -> Unit,
) {
    val viewModel: VolkareAiViewModel = viewModel(factory = VolkareAiViewModel.factory(repository))
    val scope = rememberCoroutineScope()
    val session = viewModel.session

    // Volkare AI screen's tutorial (issue #161): auto-shows first visit, re-openable via the top bar.
    val tutorial = rememberScreenTutorialState(TutorialKeys.VOLKARE, tutorials, tutorialProgress)
    if (tutorial.isVisible) tutorial.tutorial?.let { TutorialDialog(it, onDismiss = tutorial::dismiss) }

    // Mirrors DummyPlayerScreen.kt's DummyPlayerAiScreen/ProxyPlayerScreen.kt's ProxyPlayerAiScreen
    // - see their own comments. Volkare's the one mode where tacticPickOrder(isVolkare = true, ...)
    // is always PLAYER_FIRST, solo or coop alike (see TacticRules.kt's doc comment) - written the
    // same way as the other two screens anyway, rather than hardcoding that here, so this keeps
    // working unchanged if that rule ever grows an exception.
    val tacticState = session?.tacticState
    val needsTacticPick = tacticState != null && (tacticState.playerPick == null || tacticState.dummyPick == null)

    if (session != null) {
        AutoPickDummyTactic(
            tacticState = session.tacticState,
            isVolkare = true,
            isSolo = session.isSolo,
            onPick = { scope.launch { viewModel.pickDummyTactic() } },
        )
    }

    // Log rows most-recent-first, matching DummyPlayerAiScreen. Turn numbers (issue #270) are
    // computed over the chronological log, then zipped on so each row keeps its own turn through
    // the reverse. remember(session.log) keeps this off every recomposition - it only re-runs when
    // the log itself changes. Computed here rather than inside AiTurnScaffold's trailing content
    // lambda: that lambda's type is LazyListScope.() -> Unit, which is *not* a @Composable context
    // (only the item {...}/items {...} blocks inside it are), so `remember` can't be called there
    // directly.
    val rows = session?.let { s -> remember(s.log) { s.log.zip(volkareTurnNumbers(s.log)).asReversed() } } ?: emptyList()

    // AiTurnScaffold (issue #319) is the shared Scaffold shell all 3 AI screens use - see its own
    // doc comment in AiTurnScaffold.kt. Volkare's End Round applies immediately (onEndRound calls
    // viewModel.endRound() directly) rather than opening a dialog like Dummy/Proxy Player's, since
    // there's no round-prep offer input to collect here (see this function's own doc comment).
    AiTurnScaffold(
        title = "Volkare",
        onBack = onBack,
        roundChip = if (session != null) {
            // Shares `DummyPlayerScreen.kt`'s `RoundChip` (issue #180) instead of the
            // Volkare-local copy this used to have, so all 3 modes' chips - including their
            // day/night indicator - stay identical by construction.
            { RoundChip(round = session.round, turn = session.turnInRound, isDay = session.isDay) }
        } else {
            null
        },
        tutorial = tutorial,
        isLoading = session == null,
        canUndo = viewModel.canUndo,
        isBusy = viewModel.isBusy,
        onUndo = { scope.launch { viewModel.undo() } },
        // Volkare's Return has no equivalent guard - Frenzy keeps him playable forever once his
        // deck is empty; only Volkare's Quest can set `lost`.
        playTurnEnabled = session != null && !session.lost && !needsTacticPick,
        onPlayTurn = { scope.launch { viewModel.playTurn() } },
        endRoundEnabled = !needsTacticPick,
        onEndRound = { scope.launch { viewModel.endRound() } },
        // Held back while the tutorial is open (issue #161) so a first-time player can read it
        // before being made to pick a Tactic - otherwise the picker stacks on top and blocks the
        // tutorial.
        tacticPicker = {
            if (session != null && needsTacticPick && !tutorial.isVisible) {
                TacticPickerDialog(
                    isDay = session.isDay,
                    tacticState = session.tacticState,
                    aiLabel = "Volkare",
                    enabled = !viewModel.isBusy && session.tacticState.playerPick == null,
                    onPickPlayer = { card -> scope.launch { viewModel.pickPlayerTactic(card) } },
                )
            }
        },
    ) {
        // This lambda body only ever runs while isLoading is false above (i.e. session != null),
        // but Kotlin can't infer that across the two separate composable calls - the explicit
        // null check keeps the compiler happy without an unsafe !! anywhere.
        if (session != null) {
            item { VolkareHeaderRow(session = session) }
            // Only Volkare's Return ever reads cityRevealed - see CONTEXT.md's "City Revealed" entry.
            if (session.scenario == Scenario.VolkaresReturn) {
                item {
                    LabeledSwitch(
                        label = "City Revealed",
                        checked = session.cityRevealed,
                        onCheckedChange = { scope.launch { viewModel.toggleCityRevealed() } },
                    )
                }
            }
            if (session.lost) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                        Text(
                            "Volkare reached the portal - you lost this scenario.",
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                        )
                    }
                }
            }
            item { VolkareTableauCard(session = session) }
            item {
                Text("Log", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            items(rows) { (event, turnInRound) ->
                VolkareLogRow(event = event, scenario = session.scenario, turnInRound = turnInRound)
            }
        }
    }
}

/** Volkare's shield icon, the active scenario's name, and a Race Level badge. The Volkare-mode counterpart to `DummyPlayerScreen.kt`'s `HeroRow`. */
@Composable
private fun VolkareHeaderRow(session: VolkareSession) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        VolkareShieldIcon(size = 32.dp)
        Text(session.scenario.displayName, style = MaterialTheme.typography.titleMedium)
        Surface(shape = RoundedCornerShape(percent = 50), color = MaterialTheme.colorScheme.primaryContainer) {
            Text(
                session.raceLevel.name,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

/**
 * How many cards are left in Volkare's deck, grouped by kind/color (not his deck's actual draw
 * order - like `DummyPlayerScreen.kt`'s `TableauCard`, showing the real order would leak which
 * card comes up next, information a real player wouldn't have either). No crystal section - see
 * `CONTEXT.md`'s "Volkare Session" entry: Volkare has none.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VolkareTableauCard(session: VolkareSession) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(session.deckOrder.size.toString(), style = MaterialTheme.typography.headlineMedium)
                Text("cards left in deck", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            FlowRow(
                modifier = Modifier.heightIn(min = 61.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                session.deckOrder.sortedBy { it.tableauSortKey }.forEach { card -> VolkareMiniCard(card = card) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    "${session.deckOrder.count { it is VolkareCard.BasicAction }} Actions",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "${session.deckOrder.count { it is VolkareCard.CompetitiveSpell }} Spells",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "${session.deckOrder.count { it is VolkareCard.Wound }} Wounds",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Groups [VolkareTableauCard]'s pile by color, Spell right after that color's 4 Basic Actions -
 * not by [VolkareSession.deckOrder]'s actual (order-revealing) position. Wounds carry no color, so
 * they sort last, after every color's group.
 */
private val VolkareCard.tableauSortKey: Int
    get() = when (this) {
        is VolkareCard.BasicAction -> color.ordinal * 2
        is VolkareCard.CompetitiveSpell -> color.ordinal * 2 + 1
        VolkareCard.Wound -> 100
    }

/** Wound mini-cards' burgundy fill and near-black border - deliberately distinct from every [CardColor] swatch, since a Wound carries no color of its own. */
private val WoundSwatch = Color(0xFF5C1220)
private val WoundBorder = Color(0xFF2A0A10)

/** Competitive Spell mini-cards' trim - a light gold, echoing [ManaColor.GOLD]'s swatch, to read as "magical" against any of the 4 [CardColor] fills a Spell can have. */
private val SpellTrim = Color(0xFFF6D667)

/**
 * One card-shaped tile in [VolkareTableauCard]'s pile - a Volkare-mode copy of `DummyPlayerScreen.kt`'s
 * `MiniCard`, extended for the 3-kind [VolkareCard] shape instead of a plain [CardColor]: a Wound
 * gets its own [WoundSwatch]/[WoundBorder] and a blood-drop glyph, and a Spell gets a gold [SpellTrim]
 * border and a small sparkle glyph (the same "✦" used for Spell reveals in the log) on top of its
 * color's own fill, so the two card kinds read apart from a same-color Basic Action at a glance.
 */
@Composable
private fun VolkareMiniCard(card: VolkareCard) {
    val background = when (card) {
        is VolkareCard.BasicAction -> card.color.swatch
        is VolkareCard.CompetitiveSpell -> card.color.swatch
        VolkareCard.Wound -> WoundSwatch
    }
    val border = when {
        card is VolkareCard.CompetitiveSpell -> Modifier.border(2.dp, SpellTrim, RoundedCornerShape(4.dp))
        card is VolkareCard.Wound -> Modifier.border(1.5.dp, WoundBorder, RoundedCornerShape(4.dp))
        card is VolkareCard.BasicAction && card.color == CardColor.WHITE -> Modifier.border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(4.dp))
        else -> Modifier
    }
    Box(
        modifier = Modifier
            .size(width = 20.dp, height = 28.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(background)
            .then(border),
        contentAlignment = Alignment.Center,
    ) {
        when (card) {
            VolkareCard.Wound -> Text("🩸", fontSize = 11.sp)
            is VolkareCard.CompetitiveSpell -> Text("✦", fontSize = 11.sp, color = SpellTrim)
            is VolkareCard.BasicAction -> {}
        }
    }
}

/** One row of the event log - a Volkare-mode copy of `DummyPlayerScreen.kt`'s `LogRow`. [turnInRound] is this entry's turn number (issue #270), null except on a turn-start. */
@Composable
private fun VolkareLogRow(event: VolkareEvent, scenario: Scenario, turnInRound: Int?) {
    val (icon, title, meta, description) = event.describe(scenario, turnInRound)
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Text(icon)
        }
        Column {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.labelLarge)
                Text(meta, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                text = buildAnnotatedString {
                    description.forEach { span ->
                        when (span) {
                            is VolkareDescriptionSpan.Words -> append(span.text)
                            is VolkareDescriptionSpan.ColorDot -> appendInlineContent(volkareColorDotInlineContentId(span.color), span.color.label)
                            is VolkareDescriptionSpan.ManaDot -> appendInlineContent(volkareManaDotInlineContentId(span.color), span.color.label)
                        }
                    }
                },
                inlineContent = volkareColorDotInlineContent + volkareManaDotInlineContent,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/** The four pieces of text/icon a [VolkareLogRow] needs - a Volkare-mode copy of `DummyPlayerScreen.kt`'s `LogEntryText`. */
// internal, not private: VolkareEventDescribeTest exercises describe() directly, since it's
// pure, deterministic, rulebook-derived logic worth covering on its own (same module, so
// internal is visible from app/src/test without exposing any of this outside the app module).
internal data class VolkareLogEntryText(val icon: String, val title: String, val meta: String, val description: List<VolkareDescriptionSpan>)

/** One chunk of a [VolkareLogEntryText.description] - words, a [CardColor] dot, or a [ManaColor] dot (a Wound reveal's mana roll - see `VolkareSession.playTurn`). */
internal sealed interface VolkareDescriptionSpan {
    /** Plain text. */
    data class Words(val text: String) : VolkareDescriptionSpan

    /** A card-color marker, for a card of [color]. */
    data class ColorDot(val color: CardColor) : VolkareDescriptionSpan

    /** A mana-die color dot, for a mana roll of [color]. */
    data class ManaDot(val color: ManaColor) : VolkareDescriptionSpan
}

private fun volkareColorDotInlineContentId(color: CardColor) = "volkare_color_dot_${color.name}"
private fun volkareManaDotInlineContentId(color: ManaColor) = "volkare_mana_dot_${color.name}"

private val volkareColorDotInlineContent: Map<String, InlineTextContent> = CardColor.entries.associate { color ->
    volkareColorDotInlineContentId(color) to InlineTextContent(
        placeholder = CardMarkerInlinePlaceholder,
    ) {
        CardColorMarker(color = color, size = 12.dp)
    }
}

private val volkareManaDotInlineContent: Map<String, InlineTextContent> = ManaColor.entries.associate { color ->
    volkareManaDotInlineContentId(color) to InlineTextContent(
        placeholder = Placeholder(width = 12.sp, height = 12.sp, placeholderVerticalAlign = PlaceholderVerticalAlign.TextCenter),
    ) {
        ManaDieMarker(color = color)
    }
}

/**
 * Turns one [VolkareEvent] into log text, per the "Course of the Game" procedures in
 * `docs/rules/volkares-return.md`/`volkares-quest.md`. Like `DummyPlayerScreen.kt`'s `describe()`,
 * this only narrates what a card *means procedurally* - see ADR-0004 - it never claims to know
 * Volkare's actual board position, so every "if adjacent"/"if this brings him into the city" clause
 * below is a reminder for the player to check by hand, not a computed condition.
 *
 * [turnInRound] is this entry's value from [volkareTurnNumbers] (non-null on a turn-start -
 * [VolkareEvent.CardRevealed] or [VolkareEvent.Frenzy]), passed to [roundTurnMeta] so a turn row
 * reads "Round N · Turn M" and everything else reads "Round N" (issue #270).
 */
internal fun VolkareEvent.describe(scenario: Scenario, turnInRound: Int?): VolkareLogEntryText = when (this) {
    is VolkareEvent.RoundStarted -> VolkareLogEntryText(
        icon = "◆",
        title = "Round started",
        meta = roundTurnMeta(round, turnInRound),
        description = listOf(VolkareDescriptionSpan.Words("Volkare's deck is drawn once and never reshuffled.")),
    )
    is VolkareEvent.CardRevealed -> describeCardRevealed(this, scenario, turnInRound)
    is VolkareEvent.Frenzy -> VolkareLogEntryText(
        icon = "⚡",
        title = "Frenzy",
        meta = roundTurnMeta(round, turnInRound),
        // Frenzy plays as a Spell (two moves; he attacks a Knight whose space he enters, like any
        // move) but never rerolls a die (docs/rules/volkares-return.md's "Frenzy"). Before City
        // Revealed the Spell counts as blue for direction; after it, every Spell heads for the city
        // whatever its color, so the line reads like the other City Revealed lines instead.
        description = if (cityRevealed) {
            listOf(VolkareDescriptionSpan.Words("Deck empty: move twice toward the city. No dice are rerolled. $BATTLE_FOR_THE_CITY_REMINDER"))
        } else {
            listOf(
                VolkareDescriptionSpan.Words("Deck empty: move twice in the "),
                VolkareDescriptionSpan.ColorDot(CardColor.BLUE),
                VolkareDescriptionSpan.Words(" ${CardColor.BLUE.label} direction. No dice are rerolled."),
            )
        },
    )
    is VolkareEvent.RoundEnded -> VolkareLogEntryText(
        icon = "⚑",
        title = "Round ended",
        meta = roundTurnMeta(round, turnInRound),
        // Not "tracking convenience only" any more - VolkareSession.endRound() also applies this
        // Round's Tactic removal and clears both picks for the next draft (see that method's
        // updated KDoc), so this description shouldn't claim nothing changes.
        description = listOf(
            VolkareDescriptionSpan.Words("Volkare's deck doesn't reshuffle, but this Round's Tactic picks are now resolved for the next draft."),
        ),
    )
    is VolkareEvent.QuestLost -> VolkareLogEntryText(
        icon = "☠",
        title = "Volkare reached the portal",
        meta = roundTurnMeta(round, turnInRound),
        description = listOf(
            VolkareDescriptionSpan.Words(
                "That was the last card that could still move Volkare toward the portal, so his final move takes him into the portal. You lost this scenario.",
            ),
        ),
    )
    is VolkareEvent.TacticPicked -> VolkareLogEntryText(
        icon = "◇",
        title = "Tactic picked",
        meta = roundTurnMeta(round, turnInRound),
        // Mirrors DummyPlayerEvent.TacticPicked's describe() branch: both picks get their own
        // entry, so the log's ordering shows which one picked first that Round.
        description = listOf(
            VolkareDescriptionSpan.Words(
                "${if (pickedByPlayer) "You" else "Volkare"} picked ${if (isDay) "Day" else "Night"} Tactic $card.",
            ),
        ),
    )
}

private fun describeCardRevealed(event: VolkareEvent.CardRevealed, scenario: Scenario, turnInRound: Int?): VolkareLogEntryText = when (val card = event.card) {
    VolkareCard.Wound -> describeWound(event, scenario, turnInRound)
    is VolkareCard.BasicAction -> describeMove(event.round, card.color, isSpell = false, scenario = scenario, cityRevealed = event.cityRevealed, turnInRound = turnInRound)
    is VolkareCard.CompetitiveSpell -> describeMove(event.round, card.color, isSpell = true, scenario = scenario, cityRevealed = event.cityRevealed, turnInRound = turnInRound)
}

private fun describeWound(event: VolkareEvent.CardRevealed, scenario: Scenario, turnInRound: Int?): VolkareLogEntryText {
    val manaRoll = event.manaRoll ?: error("A Wound reveal always carries a mana roll - see VolkareSession.playTurn")
    // Return adds a gray army token when the roll finds a Unit; Quest just scares that Unit off -
    // see CONTEXT.md's "Wound"-adjacent rules and docs/rules/volkares-quest.md's "Volkare's turn".
    val verb = if (scenario == Scenario.VolkaresReturn) "recruits" else "scares off"
    return VolkareLogEntryText(
        icon = "✚",
        title = "Wound revealed",
        meta = roundTurnMeta(event.round, turnInRound),
        description = listOf(
            VolkareDescriptionSpan.Words("Volkare rests and $verb the "),
            VolkareDescriptionSpan.ManaDot(manaRoll),
            VolkareDescriptionSpan.Words(" ${manaRoll.label} unit."),
        ),
    )
}

private fun describeMove(round: Int, color: CardColor, isSpell: Boolean, scenario: Scenario, cityRevealed: Boolean, turnInRound: Int?): VolkareLogEntryText {
    val title = if (isSpell) "Spell revealed" else "Action revealed"
    val icon = if (isSpell) "✦" else "▶"
    val description = buildList {
        add(VolkareDescriptionSpan.Words("Revealed "))
        // Marker plus color word (owner decision): a lone White marker read as an empty checkbox,
        // and the Wound lines already pair their die marker with the word the same way.
        add(VolkareDescriptionSpan.ColorDot(color))
        add(VolkareDescriptionSpan.Words(" ${color.label} - "))
        addAll(movementClause(color, isSpell, scenario, cityRevealed))
    }
    return VolkareLogEntryText(icon = icon, title = title, meta = roundTurnMeta(round, turnInRound), description = description)
}

private fun movementClause(color: CardColor, isSpell: Boolean, scenario: Scenario, cityRevealed: Boolean): List<VolkareDescriptionSpan> {
    // City Revealed collapses the rulebook's separate Race-for-the-City/Battle-for-the-City phases
    // into this one flag (see CONTEXT.md's "City Revealed" entry) - once set, every color (red
    // included) advances him toward the city instead of red triggering an attack.
    if (scenario == Scenario.VolkaresReturn && cityRevealed) {
        return advanceTowardCityClause(color, isSpell)
    }
    if (color == CardColor.RED) {
        val text = if (isSpell) {
            // A red Spell widens the search to two spaces only when no one is adjacent, and he steps
            // back to his own space after the fight - identical in both scenarios (Expansion Rule
            // Books p.13 for Return, p.16 for Quest; docs/rules/volkares-return.md/volkares-quest.md).
            "no move; attack top-Fame Knight adjacent, else 2 away, then return; "
        } else {
            "no move; attack top-Fame adjacent Knight; "
        }
        // Not moving doesn't skip the reroll: both scenarios reroll a Source die on *every*
        // non-Wound card, red included (Expansion Rule Books p.13 / p.16; issue #380).
        // listOf(...) + list concatenates the two span lists into one.
        return listOf(VolkareDescriptionSpan.Words(text)) + sourceDieReroll(color) + VolkareDescriptionSpan.Words(".")
    }
    return if (scenario == Scenario.VolkaresReturn) exploringClause(color, isSpell) else questClause(color, isSpell)
}

/**
 * Volkare's Return narration once City Revealed: the [sourceDieReroll] for the card's [color] (red
 * included - it now moves him too), then one move (two for a Spell) toward the city. If he's already
 * next to the city, the move becomes the Battle for the City (docs/rules/volkares-return.md's "Race
 * for the City" / "Battle for the City"); the app shows that nowhere else, so the line keeps a
 * short reminder.
 */
private fun advanceTowardCityClause(color: CardColor, isSpell: Boolean): List<VolkareDescriptionSpan> {
    val moves = if (isSpell) 2 else 1
    return sourceDieReroll(color) +
        VolkareDescriptionSpan.Words("; move $moves toward the city. $BATTLE_FOR_THE_CITY_REMINDER")
}

/**
 * Volkare's Return Exploring-phase narration for a green/blue/white card: the [sourceDieReroll],
 * then one move (two for a Spell) in this color's direction (docs/rules/volkares-return.md's
 * "Movement - Exploring phase"). Same shape as [questClause].
 */
private fun exploringClause(color: CardColor, isSpell: Boolean): List<VolkareDescriptionSpan> {
    val moves = if (isSpell) 2 else 1
    return sourceDieReroll(color) + VolkareDescriptionSpan.Words("; move $moves this way.")
}

/**
 * The Source-die reroll every non-Wound card triggers, read as "reroll [die] Blue/[die] Gold die":
 * one die of the card's [color], or the gold die if no die of that color is in the Source (the
 * rule says gold only by day; owner decision keeps the line short and leaves that to the rules
 * doc). Uses the *die* marker ([VolkareDescriptionSpan.ManaDot]), not the card marker, since it's a
 * die being rerolled. A Spell rerolls only one die even though it acts twice, so Action and Spell
 * share this text (Expansion Rule Books p.13 / p.16, docs/rules/volkares-return.md/
 * volkares-quest.md's "Volkare's turn").
 */
private fun sourceDieReroll(color: CardColor): List<VolkareDescriptionSpan> {
    val die = color.manaDie()
    // "\u00A0" is a non-breaking space: it keeps each die marker on the same line as its color
    // word, so a wrap can't strand "[gold marker]" at a line end with "Gold die" on the next line.
    return listOf(
        VolkareDescriptionSpan.Words("reroll "),
        VolkareDescriptionSpan.ManaDot(die),
        VolkareDescriptionSpan.Words("\u00A0${die.label}/"),
        VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
        VolkareDescriptionSpan.Words("\u00A0${ManaColor.GOLD.label} die"),
    )
}

/** The mana die face matching a card [CardColor] - the four card colors are all basic mana colors. */
private fun CardColor.manaDie(): ManaColor = when (this) {
    CardColor.RED -> ManaColor.RED
    CardColor.GREEN -> ManaColor.GREEN
    CardColor.BLUE -> ManaColor.BLUE
    CardColor.WHITE -> ManaColor.WHITE
}

/**
 * Appended to every City Revealed move line (card reveals and Frenzy): the app can't see whether he's
 * already next to the city, so this reminds the player that the move then becomes the Battle for the
 * City (docs/rules/volkares-return.md's "Race for the City" / "Battle for the City").
 */
private const val BATTLE_FOR_THE_CITY_REMINDER = "Next to it: Battle for the City."

/**
 * Volkare's Quest narration for a green/blue/white card: the [sourceDieReroll], then one move (two
 * for a Spell) in the direction printed on the scenario card for this color - not "toward the
 * portal" (docs/rules/volkares-quest.md's "Volkare's turn", Expansion Rule Books p.16). The
 * off-map and portal edge cases are deliberately left out of every line (owner feedback: terse
 * narration): the Volkare tutorial in tutorials.json states the off-map rule once, and the rules
 * doc covers the rest.
 */
private fun questClause(color: CardColor, isSpell: Boolean): List<VolkareDescriptionSpan> {
    val moves = if (isSpell) 2 else 1
    return sourceDieReroll(color) + VolkareDescriptionSpan.Words("; move $moves this way.")
}
