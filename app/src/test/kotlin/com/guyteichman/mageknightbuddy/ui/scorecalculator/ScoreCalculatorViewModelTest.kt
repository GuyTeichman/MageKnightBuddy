package com.guyteichman.mageknightbuddy.ui.scorecalculator

import androidx.lifecycle.SavedStateHandle
import com.guyteichman.mageknightbuddy.data.ScoreCalculatorDraftEntity
import com.guyteichman.mageknightbuddy.data.ScoreCalculatorDraftRepository
import com.guyteichman.mageknightbuddy.data.ScoringSessionRepository
import com.guyteichman.mageknightbuddy.data.toDomain
import com.guyteichman.mageknightbuddy.data.toEntity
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
import com.guyteichman.mageknightbuddy.domain.SoloBlitzScoringInput
import com.guyteichman.mageknightbuddy.domain.SoloConquestChallengeScoringInput
import com.guyteichman.mageknightbuddy.domain.SoloConquestScoringInput
import com.guyteichman.mageknightbuddy.domain.VolkaresQuestScoringInput
import com.guyteichman.mageknightbuddy.domain.VolkaresReturnScoringInput
import com.guyteichman.mageknightbuddy.domain.breakdown
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ScoreCalculatorViewModelTest {

    // Every field write autosaves the draft via `viewModelScope.launch` (issue #174), which
    // dispatches through Dispatchers.Main - a test dispatcher needs to be installed for plain JVM
    // unit tests, same as DummyPlayerAiViewModelTest.
    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `save persists a ScoringSession built from the current field values`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.knight = Knight.WOLFHAWK
        viewModel.playerName = "Guy"
        viewModel.fame = "50"
        viewModel.spellsInDeck = "2"
        viewModel.advancedActionsInDeck = "1"
        viewModel.city1Conquered = true
        viewModel.city2Conquered = true
        viewModel.roundsFinishedEarly = "1"
        viewModel.cardsRemainingInDummyDeck = "4"
        viewModel.endOfRoundAnnounced = false

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.SoloConquest, saved.scenario)
        assertEquals(Knight.WOLFHAWK, saved.knight)
        assertEquals("Guy", saved.playerName)
        // 50 fame + 5 achievements (2*2+1) + (2*10 + 15 all-cities) cities
        // + 1*30 rounds + 4 dummy cards + 5 end-of-round-not-announced = 129
        assertEquals(129, saved.score)
        assertEquals(Outcome.WON, saved.outcome)
        val input = assertIs<SoloConquestScoringInput>(saved.input)
        assertEquals(2, input.citiesConquered)
    }

    @Test
    fun `save maps a blank Player name to null`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.save()

        assertEquals(null, fakeDao.inserted.single().toDomain().playerName)
    }

    @Test
    fun `save builds a SoloBlitzScoringInput from the single-city checkbox when Solo Blitz is selected`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.SoloBlitz.id
        viewModel.fame = "30"
        viewModel.unusedFactionTokens = "2"
        viewModel.spellsInDeck = "1"
        viewModel.questPoints = "2"
        viewModel.city1Conquered = true
        viewModel.roundsFinishedEarly = "2"
        viewModel.cardsRemainingInDummyDeck = "4"
        viewModel.endOfRoundAnnounced = true

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.SoloBlitz, saved.scenario)
        // docs/rules/solo-blitz.md: 30 Fame + 2 unused faction tokens (1 Fame each) + Greatest
        // Knowledge (2*1) + 2 quest points + 10 (city) + 15 (all cities - Solo Blitz has just the
        // one) + 2*30 Rounds early + 4 Dummy cards + 0 (End of the Round announced) = 125
        assertEquals(125, saved.score)
        assertEquals(Outcome.WON, saved.outcome)
        val input = assertIs<SoloBlitzScoringInput>(saved.input)
        assertEquals(1, input.citiesConquered)
        assertEquals(2, input.roundsFinishedEarly)
        assertEquals(2, input.questPoints)
        assertEquals(2, input.unusedFactionTokens)
    }

    @Test
    fun `Solo Blitz ignores a stale second-city tick and clamps stale Rounds-early to its 4-Round limit`() = runTest {
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        // Values left over from a Solo Conquest entry before switching scenario: Solo Conquest's
        // second city and 5 Rounds early (possible with its 6-Round limit) can't exist in Solo
        // Blitz, and SoloBlitzScoringInput rejects them - so the wizard must not pass them through.
        viewModel.city1Conquered = false
        viewModel.city2Conquered = true
        viewModel.roundsFinishedEarly = "5"
        viewModel.scenarioId = Scenario.SoloBlitz.id

        val input = assertIs<SoloBlitzScoringInput>(viewModel.input)
        assertEquals(0, input.citiesConquered)
        assertEquals(3, input.roundsFinishedEarly)
        assertEquals(Outcome.LOST, viewModel.outcome)
    }

    @Test
    fun `save builds a FirstReconnaissanceScoringInput when First Reconnaissance is selected`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.FirstReconnaissance.id
        viewModel.fame = "20"
        viewModel.cityRevealed = true
        viewModel.roundsFinishedEarly = "1"
        viewModel.cardsRemainingInDummyDeck = "3"
        viewModel.endOfRoundAnnounced = false

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.FirstReconnaissance, saved.scenario)
        assertEquals(Outcome.WON, saved.outcome)
        // 20 fame + 10 city revealed + 30 rounds + 3 dummy cards + 5 end-of-round-not-announced = 68
        assertEquals(68, saved.score)
        val input = assertIs<FirstReconnaissanceScoringInput>(saved.input)
        assertEquals(true, input.cityRevealed)
    }

    @Test
    fun `save builds a HiddenValleyScoringInput when The Hidden Valley is selected`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.HiddenValley.id
        viewModel.fame = "5"
        viewModel.highPriestessDefeated = true

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.HiddenValley, saved.scenario)
        assertEquals(Outcome.WON, saved.outcome)
        // 5 fame + 20 High Priestess defeated + 5 end-of-round-not-announced (default true, so 0) = 25
        assertEquals(25, saved.score)
        val input = assertIs<HiddenValleyScoringInput>(saved.input)
        assertEquals(true, input.highPriestessDefeated)
    }

    @Test
    fun `save builds a RealmOfTheDeadScoringInput when The Realm of the Dead is selected`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.RealmOfTheDead.id
        viewModel.fame = "5"
        viewModel.graveyardsSealed = 2
        viewModel.necromancerDefeated = true

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.RealmOfTheDead, saved.scenario)
        assertEquals(Outcome.WON, saved.outcome)
        // 5 fame + 2*5 graveyards + 10 necromancer + 10 both achieved = 35
        assertEquals(35, saved.score)
        val input = assertIs<RealmOfTheDeadScoringInput>(saved.input)
        assertEquals(2, input.graveyardsSealed)
        assertEquals(true, input.necromancerDefeated)
    }

    @Test
    fun `save builds a ForTheCouncilScoringInput from the selected Reputation track space, negative modifier included`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.ForTheCouncil.id
        viewModel.questPoints = "12"
        viewModel.reputationTrackSpaceName = ReputationTrackSpace.MINUS_3.name

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.ForTheCouncil, saved.scenario)
        assertEquals(Outcome.LOST, saved.outcome)
        // 12 quest points - 3 reputation modifier = 9
        assertEquals(9, saved.score)
        val input = assertIs<ForTheCouncilScoringInput>(saved.input)
        assertEquals(ReputationTrackSpace.MINUS_3, input.reputationTrackSpace)
    }

    @Test
    fun `save builds an AgainstTheDragonScoringInput when Against the Dragon is selected`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.AgainstTheDragon.id
        viewModel.fame = "30"
        viewModel.headsDefeated = 4
        viewModel.roundsFinishedEarly = "1"
        viewModel.cardsRemainingInDummyDeck = "4"
        viewModel.endOfRoundAnnounced = false

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.AgainstTheDragon, saved.scenario)
        assertEquals(Outcome.WON, saved.outcome)
        // 30 fame + 4*5 heads + 15 all-heads + 30 rounds + 4 dummy cards + 5 end-of-round-not-announced = 104
        assertEquals(104, saved.score)
        val input = assertIs<AgainstTheDragonScoringInput>(saved.input)
        assertEquals(4, input.headsDefeated)
    }

    @Test
    fun `save builds an AgainstTheHorsemenScoringInput when Against the Horsemen is selected`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.AgainstTheHorsemen.id
        viewModel.fame = "20"
        viewModel.horsemenDefeated = 3
        viewModel.cardsRemainingInDummyDeck = "2"

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.AgainstTheHorsemen, saved.scenario)
        assertEquals(Outcome.LOST, saved.outcome)
        // 20 fame + 3*4 horsemen (no all-four bonus) + 2 dummy cards = 34
        assertEquals(34, saved.score)
        val input = assertIs<AgainstTheHorsemenScoringInput>(saved.input)
        assertEquals(3, input.horsemenDefeated)
    }

    @Test
    fun `save builds an ApocalypseIsHereScoringInput when Apocalypse is Here is selected`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.ApocalypseIsHere.id
        viewModel.fame = "40"
        viewModel.horsemenDefeated = 2
        viewModel.headsDefeated = 4
        viewModel.roundsFinishedEarly = "1"
        viewModel.cardsRemainingInDummyDeck = "3"
        viewModel.endOfRoundAnnounced = false

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.ApocalypseIsHere, saved.scenario)
        assertEquals(Outcome.WON, saved.outcome)
        // 40 fame + 2*3 horsemen + 4*5 heads + 15 all-heads + 30 rounds + 3 dummy cards + 5 end-of-round = 119
        assertEquals(119, saved.score)
        val input = assertIs<ApocalypseIsHereScoringInput>(saved.input)
        assertEquals(2, input.horsemenDefeated)
        assertEquals(4, input.headsDefeated)
    }

    @Test
    fun `save builds a FracturedLandsScoringInput when The Fractured Lands is selected`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.FracturedLands.id
        viewModel.fame = "12"
        viewModel.questPoints = "5"

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.FracturedLands, saved.scenario)
        // The Fractured Lands has no lose condition - always Won.
        assertEquals(Outcome.WON, saved.outcome)
        // 12 fame + 5 quest points (Greatest Quester) = 17
        assertEquals(17, saved.score)
        val input = assertIs<FracturedLandsScoringInput>(saved.input)
        assertEquals(5, input.questPoints)
    }

    @Test
    fun `quest points reach the Greatest Quester line in every scenario except For the Council`() = runTest {
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))
        viewModel.questPoints = "3"

        // Issue #420: Quest cards can be added to any scenario, so all 15 Fame-based ones take them.
        Scenario.entries.filter { it != Scenario.ForTheCouncil }.forEach { scenario ->
            viewModel.scenarioId = scenario.id

            assertEquals(3, viewModel.input.breakdown().single { it.label == "Greatest Quester" }.value, scenario.id)
        }
    }

    @Test
    fun `save carries quest points into a Volkare's Return session`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.VolkaresReturn.id
        viewModel.fame = "30"
        viewModel.questPoints = "4"

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        // 30 fame + 4 quest points; city not conquered, Volkare not defeated = 34
        assertEquals(34, saved.score)
        assertEquals(4, assertIs<VolkaresReturnScoringInput>(saved.input).questPoints)
    }

    @Test
    fun `save builds a LifeAndDeathScoringInput when Life and Death is selected`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.LifeAndDeath.id
        viewModel.fame = "25"
        viewModel.tezlaSpiritDefeated = true
        viewModel.darkTezlaDefeated = true
        viewModel.roundsFinishedEarly = "1"
        viewModel.cardsRemainingInDummyDeck = "2"
        viewModel.endOfRoundAnnounced = false

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.LifeAndDeath, saved.scenario)
        assertEquals(Outcome.WON, saved.outcome)
        // 25 fame + 2*10 avatars + 15 both-avatars + 30 rounds + 2 dummy cards + 5 end-of-round = 97
        assertEquals(97, saved.score)
        val input = assertIs<LifeAndDeathScoringInput>(saved.input)
        assertEquals(true, input.tezlaSpiritDefeated)
        assertEquals(true, input.darkTezlaDefeated)
    }

    @Test
    fun `save builds a LostRelicScoringInput when The Lost Relic is selected`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.LostRelic.id
        viewModel.fame = "18"
        viewModel.relicPiecesFound = 2
        viewModel.cardsRemainingInDummyDeck = "4"
        viewModel.endOfRoundAnnounced = false

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.LostRelic, saved.scenario)
        assertEquals(Outcome.WON, saved.outcome)
        // 18 fame + 2*5 relic pieces + 10 all-pieces + 4 dummy cards + 5 end-of-round = 47
        assertEquals(47, saved.score)
        val input = assertIs<LostRelicScoringInput>(saved.input)
        assertEquals(2, input.relicPiecesFound)
    }

    @Test
    fun `save builds an AgainstTheApocalypseScoringInput mapping the ziggurat and pyramid switches to 1 or 0`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.AgainstTheApocalypse.id
        viewModel.fame = "35"
        viewModel.destroyedSiteTokens = "2"
        viewModel.zigguratFloorConquered = true
        viewModel.pyramidFloorConquered = true
        viewModel.roundsFinishedEarly = "1"
        viewModel.cardsRemainingInDummyDeck = "3"
        viewModel.endOfRoundAnnounced = false

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.AgainstTheApocalypse, saved.scenario)
        assertEquals(Outcome.WON, saved.outcome)
        // 35 fame + 2*3 destroyed sites + 2*5 sites conquered (flat, not tiered by floor) + 15 victorious
        // + 30 rounds + 3 dummy cards + 5 end-of-round = 104
        assertEquals(104, saved.score)
        val input = assertIs<AgainstTheApocalypseScoringInput>(saved.input)
        assertEquals(1, input.zigguratFloorsConquered)
        assertEquals(1, input.pyramidFloorsConquered)
    }

    @Test
    fun `save builds a SoloConquestChallengeScoringInput for Tovak, a Knight with no extra fields`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.SoloConquestChallenge.id
        viewModel.knight = Knight.TOVAK
        viewModel.fame = "50"
        viewModel.shieldsOnConquerSites = "4"
        viewModel.city1Conquered = true
        viewModel.city2Conquered = true

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.SoloConquestChallenge, saved.scenario)
        assertEquals(Outcome.WON, saved.outcome)
        // 50 fame + 16 Greatest Conqueror (Tovak: 4 Fame/Shield, so 4*4) + (2*10 + 15 all-cities) cities = 101
        assertEquals(101, saved.score)
        val input = assertIs<SoloConquestChallengeScoringInput>(saved.input)
        assertEquals(Knight.TOVAK, input.knight)
        assertEquals(2, input.citiesConquered)
    }

    @Test
    fun `save builds a SoloConquestChallengeScoringInput for Arythea, combining wounds in deck and on Units`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.SoloConquestChallenge.id
        viewModel.knight = Knight.ARYTHEA
        viewModel.fame = "10"
        viewModel.woundsInDeck = "7"
        viewModel.woundCardsOnUnits = "3"
        viewModel.city1Conquered = true
        viewModel.city2Conquered = true

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Outcome.WON, saved.outcome)
        // 10 fame + 0 Greatest Beating (Arythea: Wounds cost no Fame) + (2*10 + 15 all-cities) cities = 45
        assertEquals(45, saved.score)
        val input = assertIs<SoloConquestChallengeScoringInput>(saved.input)
        assertEquals(3, input.woundCardsOnUnits)
    }

    @Test
    fun `save builds a SoloConquestChallengeScoringInput for Goldyx, deriving distinctCrystalColorsInInventory from 4 color checkboxes`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.SoloConquestChallenge.id
        viewModel.knight = Knight.GOLDYX
        viewModel.fame = "20"
        viewModel.spellsInDeck = "4"
        viewModel.goldyxRedCrystal = true
        viewModel.goldyxGreenCrystal = true
        viewModel.goldyxBlueCrystal = true
        viewModel.goldyxWhiteCrystal = true
        viewModel.city1Conquered = true
        viewModel.city2Conquered = true

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Outcome.WON, saved.outcome)
        // 20 fame + 12 Greatest Knowledge (Goldyx: 3 Fame/Spell, so 3*4) + (2*10 + 15 all-cities) cities = 67
        assertEquals(67, saved.score)
        val input = assertIs<SoloConquestChallengeScoringInput>(saved.input)
        assertEquals(4, input.distinctCrystalColorsInInventory)
    }

    @Test
    fun `save builds a SoloConquestChallengeScoringInput for Krang, adding the Puppet Master line on top of the Standard Achievements`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.SoloConquestChallenge.id
        viewModel.knight = Knight.KRANG
        viewModel.fame = "30"
        viewModel.spellsInDeck = "5"
        viewModel.puppetMasterHighestFameValue = "7"
        viewModel.puppetMasterDistinctFameValues = "4"
        viewModel.city1Conquered = true
        viewModel.city2Conquered = true

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Outcome.WON, saved.outcome)
        // 30 fame + 10 Greatest Knowledge (standard 2 Fame/Spell, so 2*5 - Krang keeps the
        // Standard Achievements) + 15 Puppet Master (7 highest + 2*4 distinct)
        // + (2*10 + 15 all-cities) cities = 90
        assertEquals(90, saved.score)
        val input = assertIs<SoloConquestChallengeScoringInput>(saved.input)
        assertEquals(7, input.puppetMasterHighestFameValue)
        assertEquals(4, input.puppetMasterDistinctFameValues)
    }

    @Test
    fun `save builds a SoloConquestChallengeScoringInput for Braevalar, combining the deck switch, 4 color checkboxes, and the Move-cost pill picker`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.SoloConquestChallenge.id
        viewModel.knight = Knight.BRAEVALAR
        viewModel.fame = "15"
        viewModel.spellsInDeck = "1"
        viewModel.advancedActionsInDeck = "2"
        viewModel.allBasicActionsInDeck = true
        viewModel.braevalarRedAdvancedAction = true
        viewModel.braevalarGreenAdvancedAction = true
        viewModel.braevalarBlueAdvancedAction = true
        viewModel.braevalarWhiteAdvancedAction = true
        viewModel.finalSpaceMoveCostAtNight = 5
        viewModel.city1Conquered = true
        viewModel.city2Conquered = true

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Outcome.WON, saved.outcome)
        // 15 fame + 6 Greatest Knowledge (Braevalar: 2*1 spell + 2*2 advanced actions)
        // + 5 Final Space Move Cost + (2*10 + 15 all-cities) cities = 61
        assertEquals(61, saved.score)
        val input = assertIs<SoloConquestChallengeScoringInput>(saved.input)
        assertEquals(true, input.allBasicActionsInDeck)
        assertEquals(4, input.distinctAdvancedActionColorsInDeck)
        assertEquals(5, input.finalSpaceMoveCostAtNight)
    }

    @Test
    fun `save builds a VolkaresQuestScoringInput when Volkare's Quest is selected`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.VolkaresQuest.id
        viewModel.fame = "32"
        viewModel.volkareCitiesConquered = 2
        viewModel.combatLevel = CombatLevel.HEROIC
        viewModel.raceLevel = RaceLevel.TIGHT
        viewModel.volkareDefeated = true
        viewModel.cardsRemainingInVolkaresDeck = "5"

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.VolkaresQuest, saved.scenario)
        assertEquals(Outcome.WON, saved.outcome)
        // 32 fame + 2*5 cities + Volkare combat bonus: (40 Heroic base + 2*5 cards) * 3/2 Tight = 75
        // total = 32 + 10 + 75 = 117
        assertEquals(117, saved.score)
        val input = assertIs<VolkaresQuestScoringInput>(saved.input)
        assertEquals(2, input.citiesConquered)
        assertEquals(CombatLevel.HEROIC, input.combatLevel)
        assertEquals(RaceLevel.TIGHT, input.raceLevel)
    }

    @Test
    fun `save builds a VolkaresReturnScoringInput when Volkare's Return is selected`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.VolkaresReturn.id
        viewModel.fame = "27"
        viewModel.cityConquered = true
        viewModel.volkareDefeated = false
        viewModel.combatLevel = CombatLevel.LEGENDARY
        viewModel.raceLevel = RaceLevel.THRILLING
        viewModel.cardsRemainingInVolkaresDeck = "8"

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.VolkaresReturn, saved.scenario)
        assertEquals(Outcome.LOST, saved.outcome)
        // 27 fame + 20 city conquered + 0 Volkare combat bonus (not defeated) = 47
        assertEquals(47, saved.score)
        val input = assertIs<VolkaresReturnScoringInput>(saved.input)
        assertEquals(true, input.cityConquered)
        assertEquals(false, input.volkareDefeated)
    }

    @Test
    fun `save resets the wizard back to its defaults after persisting`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))
        viewModel.pageIndex = 5
        viewModel.scenarioId = Scenario.ForTheCouncil.id
        viewModel.knight = Knight.WOLFHAWK
        viewModel.playerName = "Guy"
        viewModel.fame = "50"
        viewModel.city1Conquered = true
        viewModel.endOfRoundAnnounced = false

        viewModel.save()

        // The just-saved session must reflect the pre-reset field values, not the defaults below.
        val saved = fakeDao.inserted.single().toDomain()
        assertEquals(Scenario.ForTheCouncil, saved.scenario)
        assertEquals("Guy", saved.playerName)

        // The wizard itself must already be back to a blank first page - otherwise the player is
        // dropped back onto the just-submitted Result page next time they open this tab (issue #87).
        assertEquals(0, viewModel.pageIndex)
        assertEquals(Scenario.SoloConquest, viewModel.scenario)
        assertEquals(Knight.ARYTHEA, viewModel.knight)
        assertEquals("", viewModel.playerName)
        assertEquals("0", viewModel.fame)
        assertEquals(false, viewModel.city1Conquered)
        assertEquals(true, viewModel.endOfRoundAnnounced)
    }

    @Test
    fun `reset clears all fields back to their defaults`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))
        viewModel.pageIndex = 5
        viewModel.knight = Knight.WOLFHAWK
        viewModel.playerName = "Guy"
        viewModel.fame = "50"
        viewModel.city1Conquered = true
        viewModel.endOfRoundAnnounced = false
        viewModel.scenarioId = Scenario.ForTheCouncil.id
        viewModel.cityRevealed = true
        viewModel.highPriestessDefeated = true
        viewModel.graveyardsSealed = 2
        viewModel.necromancerDefeated = true
        viewModel.reputationTrackSpaceName = ReputationTrackSpace.NEGATIVE_X.name

        viewModel.reset()

        assertEquals(0, viewModel.pageIndex)
        assertEquals(Scenario.SoloConquest, viewModel.scenario)
        assertEquals(Knight.ARYTHEA, viewModel.knight)
        assertEquals("", viewModel.playerName)
        assertEquals("0", viewModel.fame)
        assertEquals(false, viewModel.city1Conquered)
        assertEquals(true, viewModel.endOfRoundAnnounced)
        assertEquals(false, viewModel.cityRevealed)
        assertEquals(false, viewModel.highPriestessDefeated)
        assertEquals(0, viewModel.graveyardsSealed)
        assertEquals(false, viewModel.necromancerDefeated)
        assertEquals(ReputationTrackSpace.CENTER.name, viewModel.reputationTrackSpaceName)
    }

    // Issue #174: SavedStateHandle's Bundle doesn't survive the app being killed while
    // backgrounded (e.g. swiped away from Recents), so every field write is also mirrored to a
    // Room-backed draft repository as a durable fallback, restored on the next genuinely fresh
    // start. The tests below exercise that autosave/restore path directly against a fake Dao,
    // mirroring DummyPlayerAiViewModelTest's approach for the same kind of Room-backed autosave.

    @Test
    fun `every field write autosaves the draft`() = runTest {
        val draftDao = FakeScoreCalculatorDraftDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(draftDao))

        viewModel.fame = "37"
        advanceUntilIdle()

        assertEquals("37", draftDao.saved?.toDomain()?.get("fame"))
    }

    @Test
    fun `a fresh ViewModel with an empty SavedStateHandle restores its fields from the autosaved draft`() = runTest {
        val draftDao = FakeScoreCalculatorDraftDao()
        val firstRun = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(draftDao))
        firstRun.knight = Knight.WOLFHAWK
        firstRun.fame = "42"
        firstRun.city1Conquered = true
        advanceUntilIdle()

        // A brand new SavedStateHandle simulates the app being killed while backgrounded and
        // restarted from scratch - no Bundle to restore from, only the Room draft above.
        val restarted = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(draftDao))
        advanceUntilIdle()

        assertEquals(Knight.WOLFHAWK, restarted.knight)
        assertEquals("42", restarted.fame)
        assertEquals(true, restarted.city1Conquered)
    }

    // Note: there's no unit test here for "a ViewModel whose SavedStateHandle already has data
    // doesn't get overwritten by an older Room draft" (the other branch of
    // `startedWithoutSavedState`) - `saveable()` stores each field in a Compose-Saver-specific
    // Bundle format only its own registered provider can produce, so a plain JVM test has no way
    // to fabricate a "pre-restored" SavedStateHandle without a real save/restore cycle through the
    // Android framework. The guard itself (`savedStateHandle.keys().isEmpty()`, checked before any
    // `resettable()` call adds its own key) is exercised structurally by the "restores from the
    // autosaved draft" test below, which relies on it evaluating `true` for a fresh handle.

    @Test
    fun `reset also clears the autosaved draft, so a later restart doesn't restore the finished session's values`() = runTest {
        val draftDao = FakeScoreCalculatorDraftDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(draftDao))
        viewModel.fame = "50"
        advanceUntilIdle()

        viewModel.reset()
        advanceUntilIdle()

        assertEquals("0", draftDao.saved?.toDomain()?.get("fame"))
    }

    @Test
    fun `save clears the autosaved draft after persisting the session`() = runTest {
        val draftDao = FakeScoreCalculatorDraftDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(draftDao))
        viewModel.fame = "50"
        advanceUntilIdle()

        viewModel.save()
        advanceUntilIdle()

        assertEquals("0", draftDao.saved?.toDomain()?.get("fame"))
    }

    @Test
    fun `restore returns null when nothing has been saved yet, leaving a fresh ViewModel at its defaults`() = runTest {
        val draftDao = FakeScoreCalculatorDraftDao()

        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(draftDao))
        advanceUntilIdle()

        assertNull(draftDao.saved)
        assertEquals("0", viewModel.fame)
    }

    @Test
    fun `restoring a draft with an unrecognized enum value leaves that field at its default instead of crashing`() = runTest {
        val draftDao = FakeScoreCalculatorDraftDao()
        // Simulates a stale draft saved by an older build whose Knight enum constant was since
        // renamed/removed - the field should just fall back to its default, not throw.
        draftDao.saved = mapOf("knight" to "NOT_A_REAL_KNIGHT", "fame" to "77").toEntity()

        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(draftDao))
        advanceUntilIdle()

        assertEquals(Knight.ARYTHEA, viewModel.knight)
        assertEquals("77", viewModel.fame)
    }

    @Test
    fun `restoring an undecodable draft leaves every field at its default instead of crashing`() = runTest {
        val draftDao = FakeScoreCalculatorDraftDao()
        draftDao.saved = ScoreCalculatorDraftEntity(fieldsJson = "not valid json", updatedAt = 0L)

        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(draftDao))
        advanceUntilIdle()

        assertEquals("0", viewModel.fame)
        assertEquals(Knight.ARYTHEA, viewModel.knight)
    }

    // Issue #377: unused faction tokens (1 Fame each) are entered on the Fame page of every
    // scenario that has Fame.

    @Test
    fun `save passes unused faction tokens into a Life and Death input and adds 1 Fame each`() = runTest {
        val fakeDao = FakeScoringSessionDao()
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(fakeDao), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))

        viewModel.scenarioId = Scenario.LifeAndDeath.id
        viewModel.fame = "25"
        viewModel.unusedFactionTokens = "3"

        viewModel.save()

        val saved = fakeDao.inserted.single().toDomain()
        // Hand-derived: 25 Fame + 3 unused faction tokens x 1 Fame = 28 (no Avatars, End of Round
        // announced by default, nothing else scored).
        assertEquals(28, saved.score)
        assertEquals(3, assertIs<LifeAndDeathScoringInput>(saved.input).unusedFactionTokens)
    }

    @Test
    fun `save passes unused faction tokens into every Fame-bearing scenario's input`() = runTest {
        Scenario.entries.filter { it != Scenario.ForTheCouncil }.forEach { scenario ->
            val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))
            viewModel.scenarioId = scenario.id
            val withoutTokens = viewModel.score

            viewModel.unusedFactionTokens = "4"

            // Hand-derived: 4 tokens x 1 Fame each, whatever the scenario.
            assertEquals(withoutTokens + 4, viewModel.score, scenario.id)
        }
    }

    @Test
    fun `unused faction tokens default to 0 and reset back to 0`() = runTest {
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))
        assertEquals("0", viewModel.unusedFactionTokens)

        viewModel.unusedFactionTokens = "6"
        viewModel.reset()

        assertEquals("0", viewModel.unusedFactionTokens)
    }

    @Test
    fun `restoring a draft saved before unusedFactionTokens existed leaves it at 0`() = runTest {
        val draftDao = FakeScoreCalculatorDraftDao()
        // A draft autosaved by a build without the field: no "unusedFactionTokens" key at all.
        draftDao.saved = mapOf("scenarioId" to Scenario.HiddenValley.id, "fame" to "31").toEntity()

        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(draftDao))
        advanceUntilIdle()

        assertEquals("31", viewModel.fame)
        assertEquals("0", viewModel.unusedFactionTokens)
    }

    @Test
    fun `a Rounds-finished-early count above the scenario's Round limit is clamped instead of crashing`() = runTest {
        val viewModel = ScoreCalculatorViewModel(SavedStateHandle(), ScoringSessionRepository(FakeScoringSessionDao()), ScoreCalculatorDraftRepository(FakeScoreCalculatorDraftDao()))
        // e.g. typed into the old unbounded box, or left over from a 6-Round scenario before
        // switching to a shorter one (issue #393).
        viewModel.roundsFinishedEarly = "5"

        // Hidden Valley lasts 4 Rounds (docs/rules/hidden-valley.md), so at most 3 Rounds early.
        viewModel.scenarioId = Scenario.HiddenValley.id
        assertEquals(3, assertIs<HiddenValleyScoringInput>(viewModel.input).roundsFinishedEarly)

        // Against the Apocalypse lasts 3 Rounds (docs/rules/against-the-apocalypse.md): at most 2.
        viewModel.scenarioId = Scenario.AgainstTheApocalypse.id
        assertEquals(2, assertIs<AgainstTheApocalypseScoringInput>(viewModel.input).roundsFinishedEarly)

        // Conquest lasts 6 Rounds (docs/rules/solo-conquest.md): 5 is legal and kept as-is.
        viewModel.scenarioId = Scenario.SoloConquest.id
        assertEquals(5, assertIs<SoloConquestScoringInput>(viewModel.input).roundsFinishedEarly)
    }
}
