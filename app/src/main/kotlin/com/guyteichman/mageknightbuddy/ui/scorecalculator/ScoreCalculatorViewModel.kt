package com.guyteichman.mageknightbuddy.ui.scorecalculator

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.SavedStateHandleSaveableApi
import androidx.lifecycle.viewmodel.compose.saveable
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.guyteichman.mageknightbuddy.data.ScoreCalculatorDraftRepository
import com.guyteichman.mageknightbuddy.data.ScoringSessionRepository
import com.guyteichman.mageknightbuddy.domain.AgainstTheApocalypseScoringInput
import com.guyteichman.mageknightbuddy.domain.AgainstTheDragonScoringInput
import com.guyteichman.mageknightbuddy.domain.AgainstTheHorsemenScoringInput
import com.guyteichman.mageknightbuddy.domain.ApocalypseIsHereScoringInput
import com.guyteichman.mageknightbuddy.domain.CombatLevel
import com.guyteichman.mageknightbuddy.domain.FirstReconnaissanceScoringInput
import com.guyteichman.mageknightbuddy.domain.ForTheCouncilScoringInput
import com.guyteichman.mageknightbuddy.domain.FracturedLandsScoringInput
import com.guyteichman.mageknightbuddy.domain.HiddenValleyScoringInput
import com.guyteichman.mageknightbuddy.domain.Knight
import com.guyteichman.mageknightbuddy.domain.LifeAndDeathScoringInput
import com.guyteichman.mageknightbuddy.domain.LostRelicScoringInput
import com.guyteichman.mageknightbuddy.domain.Outcome
import com.guyteichman.mageknightbuddy.domain.RaceLevel
import com.guyteichman.mageknightbuddy.domain.RealmOfTheDeadScoringInput
import com.guyteichman.mageknightbuddy.domain.ReputationTrackSpace
import com.guyteichman.mageknightbuddy.domain.Scenario
import com.guyteichman.mageknightbuddy.domain.ScoresRoundsFinishedEarly
import com.guyteichman.mageknightbuddy.domain.ScoringInput
import com.guyteichman.mageknightbuddy.domain.ScoringSession
import com.guyteichman.mageknightbuddy.domain.SoloConquestChallengeScoringInput
import com.guyteichman.mageknightbuddy.domain.SoloBlitzScoringInput
import com.guyteichman.mageknightbuddy.domain.SoloConquestScoringInput
import com.guyteichman.mageknightbuddy.domain.StandardAchievements
import com.guyteichman.mageknightbuddy.domain.UnitTally
import com.guyteichman.mageknightbuddy.domain.VolkaresQuestScoringInput
import com.guyteichman.mageknightbuddy.domain.VolkaresReturnScoringInput
import com.guyteichman.mageknightbuddy.domain.outcome
import com.guyteichman.mageknightbuddy.domain.score
import java.time.Instant
import kotlinx.coroutines.launch

/** Kotlin extension function on `String`: treats a blank/non-numeric text field as 0 rather than crashing or nulling out. */
private fun String.toIntOrZero() = toIntOrNull() ?: 0

/**
 * Owns every field of the Score Calculator wizard (one property per scoring input, plus which
 * page the wizard is on) and knows how to turn them into a saved [ScoringSession].
 *
 * State lives here instead of Compose `remember` specifically so it survives the player switching
 * tabs and back - see docs/adr/0002-viewmodel-backed-wizard-state.md for why a `ViewModel` was
 * chosen over the smaller `rememberSaveable` fix, and why it also owns the final `save()` step.
 */
@OptIn(SavedStateHandleSaveableApi::class) // saveable() is still an experimental Compose+ViewModel API.
class ScoreCalculatorViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val repository: ScoringSessionRepository,
    private val draftRepository: ScoreCalculatorDraftRepository,
) : ViewModel() {

    // Whether this instance's SavedStateHandle already carried real data forward - either a
    // config change/tab switch (this same ViewModel instance survives those, per ADR-0002) or
    // Android successfully restoring a saved-instance-state Bundle. Checked here, before any
    // `resettable()` call below adds its own key, so an empty result means a genuinely fresh start:
    // either the very first launch ever (nothing to restore anyway), or a full app/task kill that
    // discarded the Bundle - e.g. swiping the app away from Recents, which Android treats as an
    // intentional close and does not retain saved instance state for (see GitHub issue #174). Only
    // in that second case does the init block below need to overlay the autosaved Room draft; in
    // every other case the SavedStateHandle already has the correct, most current values, so
    // applying a (possibly slightly older) Room draft on top would risk *regressing* a field.
    private val startedWithoutSavedState = savedStateHandle.keys().isEmpty()

    // `by resettable("key", default)` is a Kotlin *property delegate*: reading/writing `pageIndex`
    // actually reads/writes a Compose `MutableState` that is mirrored into the ViewModel's
    // SavedStateHandle under "pageIndex", so the value survives both tab switches (ViewModel
    // outlives the composition) and process death (SavedStateHandle is backed by a Bundle) - see
    // [resettable]'s own doc comment below for how it also wires the field into [reset] and into
    // the Room-backed draft autosave (issue #174). Every property below follows this same pattern,
    // one per wizard field, each with its own string key and default value.

    /**
     * Reset closures, one per field, collected as each field is declared below via [resettable].
     * Must be declared before the first `by resettable(...)` property in this class - property
     * initializers run top-to-bottom during construction, so this list has to already exist by
     * the time the first field's initializer tries to add to it.
     */
    private val resettables = mutableListOf<() -> Unit>()

    /**
     * One entry per wizard field, collected as each field is declared via [resettable] - the
     * generic hook that lets [autosaveDraft]/[restoreDraft] read or write every field without
     * hand-listing all ~50 of them, the same way [resettables] already does for [reset].
     */
    private val fields = mutableListOf<FieldEntry<*>>()

    /**
     * Declares one wizard field: still backed by [SavedStateHandle] exactly as before (see
     * docs/adr/0002-viewmodel-backed-wizard-state.md) - the only additions are remembering
     * [default] so [reset] can restore it later without a hand-written line, registering the field
     * in [fields] so [autosaveDraft]/[restoreDraft] can find it generically, and wrapping the
     * returned state so every write also triggers [autosaveDraft] (issue #174: SavedStateHandle's
     * Bundle doesn't survive the app being killed while backgrounded, e.g. swiped away from
     * Recents, so every field write is also mirrored to Room as a durable fallback). `var x by
     * resettable(key, default)` is still a drop-in replacement for `var x by
     * savedStateHandle.saveable(key) { mutableStateOf(default) }`.
     */
    private fun <T : Any> resettable(key: String, default: T): MutableState<T> {
        val state = savedStateHandle.saveable(key) { mutableStateOf(default) }
        resettables += { state.value = default }
        fields += FieldEntry(key = key, default = default, get = { state.value }, set = { state.value = it })
        return AutosavingState(state) { autosaveDraft() }
    }

    /** Index of the wizard page currently shown. */
    var pageIndex: Int by resettable("pageIndex", 0)

    /**
     * The [Scenario.id] of the scenario being scored. Stored as the id, not the Scenario itself,
     * because a `data object` can't go into SavedStateHandle (issue #212).
     */
    var scenarioId: String by resettable("scenarioId", Scenario.SoloConquest.id)

    /**
     * The scenario being scored. Computed property (no backing field): re-derives the Scenario
     * object from the stored id every time it's read, instead of storing the Scenario itself.
     */
    val scenario: Scenario get() = Scenario.fromId(scenarioId)

    /**
     * The Knight the player played, saved with the score. Knight.default is the top row of the
     * alphabetical Knight picker (issue #122).
     */
    var knight: Knight by resettable("knight", Knight.default)
    var playerName: String by resettable("playerName", "")

    var fame: String by resettable("fame", "0")
    /**
     * Faction tokens still unused at game end, 1 Fame each (issue #377). Asked on the Fame page of
     * every scenario that has Fame; a String like the other free-text number fields. A draft saved
     * before this field existed simply has no such key, so it stays at "0" (see [restoreDraft]).
     */
    var unusedFactionTokens: String by resettable("unusedFactionTokens", "0")

    var spellsInDeck: String by resettable("spellsInDeck", "0")
    var advancedActionsInDeck: String by resettable("advancedActionsInDeck", "0")
    var unitLevel1Healthy: String by resettable("unitLevel1Healthy", "0")
    var unitLevel1Wounded: String by resettable("unitLevel1Wounded", "0")
    var unitLevel2Healthy: String by resettable("unitLevel2Healthy", "0")
    var unitLevel2Wounded: String by resettable("unitLevel2Wounded", "0")
    var unitLevel3Healthy: String by resettable("unitLevel3Healthy", "0")
    var unitLevel3Wounded: String by resettable("unitLevel3Wounded", "0")
    var unitLevel4Healthy: String by resettable("unitLevel4Healthy", "0")
    var unitLevel4Wounded: String by resettable("unitLevel4Wounded", "0")
    var shieldsOnAdventureSites: String by resettable("shieldsOnAdventureSites", "0")
    var artifacts: String by resettable("artifacts", "0")
    var crystalsInInventory: String by resettable("crystalsInInventory", "0")
    var shieldsOnConquerSites: String by resettable("shieldsOnConquerSites", "0")
    var woundsInDeck: String by resettable("woundsInDeck", "0")
    var questPoints: String by resettable("questPoints", "0")

    var city1Conquered: Boolean by resettable("city1Conquered", false)
    var city2Conquered: Boolean by resettable("city2Conquered", false)
    var roundsFinishedEarly: String by resettable("roundsFinishedEarly", "0")
    var cardsRemainingInDummyDeck: String by resettable("cardsRemainingInDummyDeck", "0")
    var endOfRoundAnnounced: Boolean by resettable("endOfRoundAnnounced", true)

    // Scenario-specific fields below: each is only read by the input(s) that actually use it
    // (see the `when` in [input]), so leaving the others at their defaults for an unused
    // scenario is harmless.
    var cityRevealed: Boolean by resettable("cityRevealed", false)
    var highPriestessDefeated: Boolean by resettable("highPriestessDefeated", false)
    /**
     * Graveyards sealed (The Realm of the Dead). An Int (not a String like most other Int-backed
     * fields above), since it's driven entirely by the NumberPillPicker widget (a fixed set of
     * taps, no free-text typing) - same rationale as the Boolean fields below being stored as
     * Boolean rather than "true"/"false" strings.
     */
    var graveyardsSealed: Int by resettable("graveyardsSealed", 0)
    var necromancerDefeated: Boolean by resettable("necromancerDefeated", false)

    // Heads Defeated is shared by Against the Dragon and Apocalypse is Here (same field
    // semantics, 0-4 non-Control heads); Horsemen Defeated is shared by Against the Horsemen and
    // Apocalypse is Here - each scenario's `input` branch below just reads the one(s) it needs.
    var headsDefeated: Int by resettable("headsDefeated", 0)
    var horsemenDefeated: Int by resettable("horsemenDefeated", 0)
    var tezlaSpiritDefeated: Boolean by resettable("tezlaSpiritDefeated", false)
    var darkTezlaDefeated: Boolean by resettable("darkTezlaDefeated", false)
    var relicPiecesFound: Int by resettable("relicPiecesFound", 0)
    var destroyedSiteTokens: String by resettable("destroyedSiteTokens", "0")
    // Booleans, not the 0-3 floor number domain actually stores - since issue #100's fix, Solo
    // scoring only ever checks whether a floor was conquered, never which one, so the wizard maps
    // true/false to 1/0 in [input] below rather than asking the player to recall an irrelevant
    // floor number.
    var zigguratFloorConquered: Boolean by resettable("zigguratFloorConquered", false)
    var pyramidFloorConquered: Boolean by resettable("pyramidFloorConquered", false)

    // Solo Conquest Challenge's Knight-specific fields below - only one Knight's block is ever
    // read for a given session (see the `when (knight)` in [input]'s SoloConquestChallenge
    // branch), so leaving the others at their defaults for a different Knight is harmless.
    var woundCardsOnUnits: String by resettable("woundCardsOnUnits", "0")
    // Goldyx: one checkbox per CardColor, deriving distinctCrystalColorsInInventory the same way
    // Solo Conquest's city1Conquered/city2Conquered derive citiesConquered.
    var goldyxRedCrystal: Boolean by resettable("goldyxRedCrystal", false)
    var goldyxGreenCrystal: Boolean by resettable("goldyxGreenCrystal", false)
    var goldyxBlueCrystal: Boolean by resettable("goldyxBlueCrystal", false)
    var goldyxWhiteCrystal: Boolean by resettable("goldyxWhiteCrystal", false)
    var puppetMasterHighestFameValue: String by resettable("puppetMasterHighestFameValue", "0")
    var puppetMasterDistinctFameValues: String by resettable("puppetMasterDistinctFameValues", "0")
    var allBasicActionsInDeck: Boolean by resettable("allBasicActionsInDeck", false)
    // Braevalar: one checkbox per CardColor, deriving distinctAdvancedActionColorsInDeck.
    var braevalarRedAdvancedAction: Boolean by resettable("braevalarRedAdvancedAction", false)
    var braevalarGreenAdvancedAction: Boolean by resettable("braevalarGreenAdvancedAction", false)
    var braevalarBlueAdvancedAction: Boolean by resettable("braevalarBlueAdvancedAction", false)
    var braevalarWhiteAdvancedAction: Boolean by resettable("braevalarWhiteAdvancedAction", false)
    /**
     * Braevalar's objective: Night Move cost of the space the game ended on. An Int (not String),
     * driven by NumberPillPicker(2..5) - same rationale as graveyardsSealed. Defaults to 2 (the
     * range's minimum), matching the domain field's own non-zero default - see
     * SoloConquestChallengeScoringInput.finalSpaceMoveCostAtNight's KDoc for why 0 can't be used as
     * the usual "not this Knight" sentinel here.
     */
    var finalSpaceMoveCostAtNight: Int by resettable("finalSpaceMoveCostAtNight", 2)

    // Combat/Race Level are shared by both Volkare scenarios (same two enums, same
    // VOLKARE_DIFFICULTY page). cardsRemainingInVolkaresDeck is also shared, even though the two
    // domain input types name it slightly differently (cardsRemainingInVolkaresDeck vs
    // cardsRemainingInVolkareDeck) - see the `when` in [input] for the mapping.
    var combatLevel: CombatLevel by resettable("combatLevel", CombatLevel.entries.first())
    var raceLevel: RaceLevel by resettable("raceLevel", RaceLevel.entries.first())
    var volkareCitiesConquered: Int by resettable("volkareCitiesConquered", 0)
    var volkareDefeated: Boolean by resettable("volkareDefeated", false)
    var cardsRemainingInVolkaresDeck: String by resettable("cardsRemainingInVolkaresDeck", "0")
    var cityConquered: Boolean by resettable("cityConquered", false)

    /**
     * Which ReputationTrackSpace (printed value) the player's Shield token sits on, stored by enum
     * name - the player picks the number printed under their token (ScoreCalculatorScreen's
     * ReputationTrackPicker) and everything For the Council's scoring and Outcome need is derived
     * from it (see ReputationTrackSpace).
     */
    var reputationTrackSpaceName: String by resettable("reputationTrackSpaceName", ReputationTrackSpace.CENTER.name)

    // Only runs when this instance started with a genuinely empty SavedStateHandle (see
    // [startedWithoutSavedState]) - a normal tab switch or config change already has the correct
    // values in memory and shouldn't have an older Room draft overlaid on top of them.
    //
    // `runCatching` because a draft's `fieldsJson` is arbitrary previously-persisted data: a
    // future rename/reshape of a field (this app has a documented history of that - see
    // MageKnightBuddyDatabase.kt's version-bump comments) could leave it un-decodable. Silently
    // dropping an unreadable draft and falling back to defaults is strictly better than crashing
    // the wizard on launch, which would be a worse failure than the data loss issue #174 fixes.
    init {
        if (startedWithoutSavedState) {
            viewModelScope.launch {
                runCatching { draftRepository.restore() }.getOrNull()?.let { restoreDraft(it) }
            }
        }
    }

    /**
     * Persists the current value of every wizard field to [draftRepository], keyed by each
     * field's own SavedStateHandle key (see [FieldEntry]) - called after every field write (via
     * [AutosavingState]) and from [reset], so a full app kill that discards the in-memory
     * SavedStateHandle Bundle (e.g. swiping the app away from Recents - see GitHub issue #174)
     * still has somewhere durable to restore from. `viewModelScope.launch` because
     * [ScoreCalculatorDraftRepository.save][com.guyteichman.mageknightbuddy.data.SingleSlotAutosaveRepository.save]
     * goes through Room off the main thread.
     *
     * Runs on every field write, not just wizard-page (Next/Previous) transitions - deliberately
     * finer-grained than issue #174's literal "every step" wording, so a kill mid-page doesn't
     * lose that page's typing either. Each call is one small single-row Room upsert, so even a
     * fast typist triggering several of these per second is cheap on real hardware.
     */
    private fun autosaveDraft() {
        viewModelScope.launch { draftRepository.save(fields.associate { it.key to it.toStringValue() }) }
    }

    /** Applies a restored Room [draft] onto every matching field (see [FieldEntry.setFromString]); missing keys keep their current value. */
    private fun restoreDraft(draft: Map<String, String>) {
        fields.forEach { field -> draft[field.key]?.let(field::setFromString) }
    }

    /**
     * [roundsFinishedEarly] as a number, clamped (`coerceIn`) to what [scenario]'s Round limit allows
     * (issue #393). The wizard's picker can only pick legal values, but the text field can still
     * hold an out-of-range one - from a draft saved before the picker existed, or left over from a
     * longer scenario before switching - and the `*ScoringInput` would reject it.
     */
    fun roundsFinishedEarlyFor(scenario: ScoresRoundsFinishedEarly): Int =
        roundsFinishedEarly.toIntOrZero().coerceIn(scenario.roundsFinishedEarlyRange)

    // Shared by every scenario except For the Council (which has no Standard Achievements at
    // all - see the `when` in [input]), so it's factored out instead of repeated 4 times.
    private val standardAchievements: StandardAchievements
        get() = StandardAchievements(
            spellsInDeck = spellsInDeck.toIntOrZero(),
            advancedActionsInDeck = advancedActionsInDeck.toIntOrZero(),
            units = listOf(
                UnitTally(level = 1, healthyCount = unitLevel1Healthy.toIntOrZero(), woundedCount = unitLevel1Wounded.toIntOrZero()),
                UnitTally(level = 2, healthyCount = unitLevel2Healthy.toIntOrZero(), woundedCount = unitLevel2Wounded.toIntOrZero()),
                UnitTally(level = 3, healthyCount = unitLevel3Healthy.toIntOrZero(), woundedCount = unitLevel3Wounded.toIntOrZero()),
                UnitTally(level = 4, healthyCount = unitLevel4Healthy.toIntOrZero(), woundedCount = unitLevel4Wounded.toIntOrZero()),
            ),
            shieldsOnAdventureSites = shieldsOnAdventureSites.toIntOrZero(),
            artifacts = artifacts.toIntOrZero(),
            crystalsInInventory = crystalsInInventory.toIntOrZero(),
            shieldsOnConquerSites = shieldsOnConquerSites.toIntOrZero(),
            woundsInDeck = woundsInDeck.toIntOrZero(),
        )

    /**
     * Builds whichever `*ScoringInput` variant matches the currently selected [scenario], out of
     * the current field values - a `when` over [scenario] rather than one fixed shape, since each
     * scenario's input has a different set of fields (see each `*ScoringInput` data class in
     * `domain/`).
     */
    val input: ScoringInput
        get() = when (scenario) {
            Scenario.SoloConquest -> SoloConquestScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                citiesConquered = listOf(city1Conquered, city2Conquered).count { it },
                roundsFinishedEarly = roundsFinishedEarlyFor(Scenario.SoloConquest),
                cardsRemainingInDummyDeck = cardsRemainingInDummyDeck.toIntOrZero(),
                endOfRoundAnnounced = endOfRoundAnnounced,
                questPoints = questPoints.toIntOrZero(),
            )
            // Solo Blitz has one city, so only city1Conquered is read - a stale city2Conquered tick
            // left over from a Solo Conquest entry is ignored rather than counted. Rounds early is
            // clamped to 0-3 by its 4-Round limit, like every other scenario's (see roundsFinishedEarlyFor).
            Scenario.SoloBlitz -> SoloBlitzScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                citiesConquered = if (city1Conquered) 1 else 0,
                roundsFinishedEarly = roundsFinishedEarlyFor(Scenario.SoloBlitz),
                cardsRemainingInDummyDeck = cardsRemainingInDummyDeck.toIntOrZero(),
                endOfRoundAnnounced = endOfRoundAnnounced,
                questPoints = questPoints.toIntOrZero(),
            )
            Scenario.FirstReconnaissance -> FirstReconnaissanceScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                cityRevealed = cityRevealed,
                roundsFinishedEarly = roundsFinishedEarlyFor(Scenario.FirstReconnaissance),
                cardsRemainingInDummyDeck = cardsRemainingInDummyDeck.toIntOrZero(),
                endOfRoundAnnounced = endOfRoundAnnounced,
                questPoints = questPoints.toIntOrZero(),
            )
            Scenario.HiddenValley -> HiddenValleyScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                highPriestessDefeated = highPriestessDefeated,
                roundsFinishedEarly = roundsFinishedEarlyFor(Scenario.HiddenValley),
                cardsRemainingInDummyDeck = cardsRemainingInDummyDeck.toIntOrZero(),
                endOfRoundAnnounced = endOfRoundAnnounced,
                questPoints = questPoints.toIntOrZero(),
            )
            Scenario.RealmOfTheDead -> RealmOfTheDeadScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                graveyardsSealed = graveyardsSealed,
                necromancerDefeated = necromancerDefeated,
                roundsFinishedEarly = roundsFinishedEarlyFor(Scenario.RealmOfTheDead),
                cardsRemainingInDummyDeck = cardsRemainingInDummyDeck.toIntOrZero(),
                endOfRoundAnnounced = endOfRoundAnnounced,
                questPoints = questPoints.toIntOrZero(),
            )
            Scenario.ForTheCouncil -> ForTheCouncilScoringInput(
                questPoints = questPoints.toIntOrZero(),
                reputationTrackSpace = ReputationTrackSpace.valueOf(reputationTrackSpaceName),
            )
            Scenario.AgainstTheDragon -> AgainstTheDragonScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                headsDefeated = headsDefeated,
                roundsFinishedEarly = roundsFinishedEarlyFor(Scenario.AgainstTheDragon),
                cardsRemainingInDummyDeck = cardsRemainingInDummyDeck.toIntOrZero(),
                endOfRoundAnnounced = endOfRoundAnnounced,
                questPoints = questPoints.toIntOrZero(),
            )
            Scenario.AgainstTheHorsemen -> AgainstTheHorsemenScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                horsemenDefeated = horsemenDefeated,
                roundsFinishedEarly = roundsFinishedEarlyFor(Scenario.AgainstTheHorsemen),
                cardsRemainingInDummyDeck = cardsRemainingInDummyDeck.toIntOrZero(),
                endOfRoundAnnounced = endOfRoundAnnounced,
                questPoints = questPoints.toIntOrZero(),
            )
            Scenario.ApocalypseIsHere -> ApocalypseIsHereScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                horsemenDefeated = horsemenDefeated,
                headsDefeated = headsDefeated,
                roundsFinishedEarly = roundsFinishedEarlyFor(Scenario.ApocalypseIsHere),
                cardsRemainingInDummyDeck = cardsRemainingInDummyDeck.toIntOrZero(),
                endOfRoundAnnounced = endOfRoundAnnounced,
                questPoints = questPoints.toIntOrZero(),
            )
            Scenario.FracturedLands -> FracturedLandsScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                questPoints = questPoints.toIntOrZero(),
            )
            Scenario.LifeAndDeath -> LifeAndDeathScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                tezlaSpiritDefeated = tezlaSpiritDefeated,
                darkTezlaDefeated = darkTezlaDefeated,
                roundsFinishedEarly = roundsFinishedEarlyFor(Scenario.LifeAndDeath),
                cardsRemainingInDummyDeck = cardsRemainingInDummyDeck.toIntOrZero(),
                endOfRoundAnnounced = endOfRoundAnnounced,
                questPoints = questPoints.toIntOrZero(),
            )
            Scenario.LostRelic -> LostRelicScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                relicPiecesFound = relicPiecesFound,
                cardsRemainingInDummyDeck = cardsRemainingInDummyDeck.toIntOrZero(),
                endOfRoundAnnounced = endOfRoundAnnounced,
                questPoints = questPoints.toIntOrZero(),
            )
            Scenario.AgainstTheApocalypse -> AgainstTheApocalypseScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                destroyedSiteTokens = destroyedSiteTokens.toIntOrZero(),
                zigguratFloorsConquered = if (zigguratFloorConquered) 1 else 0,
                pyramidFloorsConquered = if (pyramidFloorConquered) 1 else 0,
                roundsFinishedEarly = roundsFinishedEarlyFor(Scenario.AgainstTheApocalypse),
                cardsRemainingInDummyDeck = cardsRemainingInDummyDeck.toIntOrZero(),
                endOfRoundAnnounced = endOfRoundAnnounced,
                questPoints = questPoints.toIntOrZero(),
            )
            Scenario.SoloConquestChallenge -> SoloConquestChallengeScoringInput(
                knight = knight,
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                citiesConquered = listOf(city1Conquered, city2Conquered).count { it },
                roundsFinishedEarly = roundsFinishedEarlyFor(Scenario.SoloConquestChallenge),
                cardsRemainingInDummyDeck = cardsRemainingInDummyDeck.toIntOrZero(),
                endOfRoundAnnounced = endOfRoundAnnounced,
                questPoints = questPoints.toIntOrZero(),
                woundCardsOnUnits = woundCardsOnUnits.toIntOrZero(),
                distinctCrystalColorsInInventory = listOf(
                    goldyxRedCrystal,
                    goldyxGreenCrystal,
                    goldyxBlueCrystal,
                    goldyxWhiteCrystal,
                ).count { it },
                puppetMasterHighestFameValue = puppetMasterHighestFameValue.toIntOrZero(),
                puppetMasterDistinctFameValues = puppetMasterDistinctFameValues.toIntOrZero(),
                allBasicActionsInDeck = allBasicActionsInDeck,
                distinctAdvancedActionColorsInDeck = listOf(
                    braevalarRedAdvancedAction,
                    braevalarGreenAdvancedAction,
                    braevalarBlueAdvancedAction,
                    braevalarWhiteAdvancedAction,
                ).count { it },
                finalSpaceMoveCostAtNight = finalSpaceMoveCostAtNight,
            )
            Scenario.VolkaresQuest -> VolkaresQuestScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                citiesConquered = volkareCitiesConquered,
                combatLevel = combatLevel,
                raceLevel = raceLevel,
                volkareDefeated = volkareDefeated,
                cardsRemainingInVolkaresDeck = cardsRemainingInVolkaresDeck.toIntOrZero(),
                questPoints = questPoints.toIntOrZero(),
            )
            Scenario.VolkaresReturn -> VolkaresReturnScoringInput(
                fame = fame.toIntOrZero(),
                unusedFactionTokens = unusedFactionTokens.toIntOrZero(),
                standardAchievements = standardAchievements,
                cityConquered = cityConquered,
                volkareDefeated = volkareDefeated,
                combatLevel = combatLevel,
                raceLevel = raceLevel,
                cardsRemainingInVolkareDeck = cardsRemainingInVolkaresDeck.toIntOrZero(),
                questPoints = questPoints.toIntOrZero(),
            )
        }

    /**
     * Clears every field back to its default, after a save or when the wizard is closed - the
     * ViewModel would otherwise keep showing a finished session's data indefinitely, since its
     * whole reason for existing (per ADR-0002) is to *not* reset itself on tab switches. Each
     * field's default lives next to its declaration (see [resettable]) rather than being
     * hand-listed here, so a new field can't be added without also wiring up its reset.
     *
     * Also re-autosaves the now-blank draft (see [autosaveDraft]), so the just-finished session's
     * field values don't linger in Room and get mistakenly restored the next time this ViewModel
     * is created from a fresh process (issue #174).
     */
    fun reset() {
        resettables.forEach { it() }
        autosaveDraft()
    }

    /**
     * Live total score for the Result page, computed from the current [input]. `input.score()`
     * dispatches to whichever scenario's `*Scoring` object matches the input's actual runtime
     * type - see the `ScoringInput` dispatcher functions in domain.
     */
    val score: Int get() = input.score()

    /** Live Won/Lost outcome for the Result page - derived from [input], never a separate manual field (see architecture.md). */
    val outcome: Outcome get() = input.outcome()

    /**
     * Builds the final [ScoringSession] from the wizard's current [input] and saves it via the
     * repository, so it shows up on the Scoreboard tab. `suspend` because the repository write
     * goes through Room, which requires calling off the main thread; callers launch this from a
     * coroutine (see `ScoreCalculatorScreen`'s "Done" button).
     *
     * Calls [reset] right after the save succeeds, so the wizard is already back to a blank first
     * page by the time the player returns to this tab, instead of staying parked on the
     * just-submitted Result page (issue #87) - which also let a player re-tap "Done" and submit
     * the same score again. The [ScoringSession] is built and persisted before [reset] runs, so
     * clearing the fields afterward can't affect what was just saved.
     */
    suspend fun save() {
        val session = ScoringSession.create(
            scenario = scenario,
            knight = knight,
            playerName = playerName.ifBlank { null },
            input = input,
            playedAt = Instant.now(),
        )
        repository.save(session)
        reset()
    }

    companion object {
        /**
         * Builds a [ViewModelProvider.Factory] for this ViewModel. A factory is needed because
         * this constructor takes a [ScoringSessionRepository]/[ScoreCalculatorDraftRepository] the
         * default Compose `viewModel()` lookup can't supply on its own; `initializer { }` wires in
         * `createSavedStateHandle()` so the ViewModel still gets its process-death-surviving
         * `SavedStateHandle` as usual.
         */
        fun factory(repository: ScoringSessionRepository, draftRepository: ScoreCalculatorDraftRepository): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                ScoreCalculatorViewModel(createSavedStateHandle(), repository, draftRepository)
            }
        }
    }
}

/**
 * One registered wizard field (see [ScoreCalculatorViewModel.resettable]): pairs its
 * [SavedStateHandle] [key] and [default] value with type-erased [get]/[set] closures, so
 * [ScoreCalculatorViewModel.autosaveDraft]/[ScoreCalculatorViewModel.restoreDraft] can snapshot or
 * restore every field generically without hand-listing all ~50 of them (mirroring how
 * [ScoreCalculatorViewModel.resettables] already does this for `reset()`). [default]'s runtime type
 * doubles as the type witness [setFromString] needs to parse a restored String back correctly.
 */
private class FieldEntry<T : Any>(
    val key: String,
    private val default: T,
    private val get: () -> T,
    private val set: (T) -> Unit,
) {
    /** The field's current value, stringified for Room storage - an enum's `.name`, everything else's `.toString()`. */
    fun toStringValue(): String = get().let { if (it is Enum<*>) it.name else it.toString() }

    /**
     * Parses [value] back into this field's type (inferred from [default]) and writes it via
     * [set] - a no-op (keeping the field at its current value) if [value] doesn't actually parse
     * as that type, e.g. a stale/foreign draft restored after a field was renamed or reshaped
     * (see the `init` block's [runCatching] for the analogous case of the whole draft being
     * undecodable). A field's *type* not being one of the branches below is a real programming
     * error instead (a new field type added to [ScoreCalculatorViewModel] without extending this
     * function), so that still fails loudly via [error].
     */
    fun setFromString(value: String) {
        @Suppress("UNCHECKED_CAST")
        val typed = when (default) {
            is Boolean -> value.toBooleanStrictOrNull() as T?
            is Int -> value.toIntOrNull() as T?
            is String -> value as T?
            is Enum<*> -> default.javaClass.enumConstants!!.firstOrNull { (it as Enum<*>).name == value } as T?
            else -> error("Unsupported ScoreCalculatorViewModel field type: ${default.javaClass}")
        }
        if (typed != null) set(typed)
    }
}

/**
 * Wraps [inner] so every write also calls [onChange] - used by [ScoreCalculatorViewModel.resettable]
 * to trigger a Room autosave (issue #174) on every field write, without changing how `by
 * resettable(...)` reads/writes the field elsewhere in the class.
 */
private class AutosavingState<T>(
    private val inner: MutableState<T>,
    private val onChange: () -> Unit,
) : MutableState<T> {
    override var value: T
        get() = inner.value
        set(newValue) {
            inner.value = newValue
            onChange()
        }

    override fun component1(): T = value
    override fun component2(): (T) -> Unit = { value = it }
}
