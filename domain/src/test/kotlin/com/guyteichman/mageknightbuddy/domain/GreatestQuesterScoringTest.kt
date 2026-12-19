package com.guyteichman.mageknightbuddy.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Cross-scenario tests for the Greatest Quester line (issue #420): Quest cards may be added to any
 * scenario (Apocalypse Dragon rulebook p.12), and the Greatest Quester variant scores 1 Fame per
 * quest point (p.43). Every scenario with a Fame-based score takes the count; For the Council's
 * score already *is* quest points, so it has no separate Greatest Quester line.
 */
class GreatestQuesterScoringTest {

    private val emptyAchievements = StandardAchievements(
        spellsInDeck = 0,
        advancedActionsInDeck = 0,
        units = emptyList(),
        shieldsOnAdventureSites = 0,
        artifacts = 0,
        crystalsInInventory = 0,
        shieldsOnConquerSites = 0,
        woundsInDeck = 0,
    )

    /**
     * One all-zero input for each of the 11 scenarios that gained the field in issue #420, built
     * *without* naming questPoints (so it must default to 0), paired with the same input holding
     * [questPoints] quest points.
     */
    private fun newlyCoveredInputs(questPoints: Int): List<Pair<ScoringInput, ScoringInput>> {
        val firstRecon = FirstReconnaissanceScoringInput(10, emptyAchievements, false, 0, 0, true)
        val hiddenValley = HiddenValleyScoringInput(10, emptyAchievements, false, 0, 0, true)
        val realmOfTheDead = RealmOfTheDeadScoringInput(10, emptyAchievements, 0, false, 0, 0, true)
        val againstTheDragon = AgainstTheDragonScoringInput(10, emptyAchievements, 0, 0, 0, true)
        val againstTheHorsemen = AgainstTheHorsemenScoringInput(10, emptyAchievements, 0, 0, 0, true)
        val apocalypseIsHere = ApocalypseIsHereScoringInput(10, emptyAchievements, 0, 0, 0, 0, true)
        val lifeAndDeath = LifeAndDeathScoringInput(10, emptyAchievements, false, false, 0, 0, true)
        val lostRelic = LostRelicScoringInput(10, emptyAchievements, 0, 0, true)
        val againstTheApocalypse = AgainstTheApocalypseScoringInput(10, emptyAchievements, 0, 0, 0, 0, 0, true)
        val volkaresQuest = VolkaresQuestScoringInput(
            10, emptyAchievements, 0, CombatLevel.entries.first(), RaceLevel.entries.first(), false, 0,
        )
        val volkaresReturn = VolkaresReturnScoringInput(
            10, emptyAchievements, false, false, CombatLevel.entries.first(), RaceLevel.entries.first(), 0,
        )
        return listOf(
            firstRecon to firstRecon.copy(questPoints = questPoints),
            hiddenValley to hiddenValley.copy(questPoints = questPoints),
            realmOfTheDead to realmOfTheDead.copy(questPoints = questPoints),
            againstTheDragon to againstTheDragon.copy(questPoints = questPoints),
            againstTheHorsemen to againstTheHorsemen.copy(questPoints = questPoints),
            apocalypseIsHere to apocalypseIsHere.copy(questPoints = questPoints),
            lifeAndDeath to lifeAndDeath.copy(questPoints = questPoints),
            lostRelic to lostRelic.copy(questPoints = questPoints),
            againstTheApocalypse to againstTheApocalypse.copy(questPoints = questPoints),
            volkaresQuest to volkaresQuest.copy(questPoints = questPoints),
            volkaresReturn to volkaresReturn.copy(questPoints = questPoints),
        )
    }

    /** The 4 scenarios that already took quest points before issue #420, each with [questPoints]. */
    private fun previouslyCoveredInputs(questPoints: Int): List<ScoringInput> = listOf(
        SoloConquestScoringInput(10, emptyAchievements, 0, 0, 0, true, questPoints),
        SoloBlitzScoringInput(10, emptyAchievements, 0, 0, 0, true, questPoints),
        FracturedLandsScoringInput(10, emptyAchievements, questPoints),
        SoloConquestChallengeScoringInput(Knight.TOVAK, 10, emptyAchievements, 0, 0, 0, true, questPoints),
    )

    @Test
    fun `Greatest Quester covers all 15 scenarios except For the Council`() {
        // Guards the lists above against a future scenario being added without the field.
        val covered = (newlyCoveredInputs(0).map { it.first } + previouslyCoveredInputs(0))
            .map { it::class }.toSet()
        assertEquals(15, covered.size)
        assertEquals(Scenario.entries.size - 1, covered.size)
    }

    @Test
    fun `quest points default to 0 and show as a 0 Greatest Quester line right after the Achievements`() {
        newlyCoveredInputs(0).forEach { (withoutField, _) ->
            val breakdown = withoutField.breakdown()
            // Hand-derived order: Fame, Unused Faction Tokens, the six Standard Achievements
            // (indices 2-7), then Greatest Quester at index 8 - the same place Solo Conquest has it.
            assertEquals("Greatest Beating", breakdown[7].label, "$withoutField")
            assertEquals(ScoreLineItem("Greatest Quester", 0), breakdown[8], "$withoutField")
        }
    }

    @Test
    fun `every scenario puts Greatest Quester in the same place`() {
        previouslyCoveredInputs(0).forEach { input ->
            assertEquals(ScoreLineItem("Greatest Quester", 0), input.breakdown()[8], "$input")
        }
    }

    @Test
    fun `each quest point adds exactly 1 Fame to the total`() {
        newlyCoveredInputs(4).forEach { (zeroPoints, fourPoints) ->
            // Hand-derived: 4 quest points x 1 Fame each = +4, nothing else changes.
            assertEquals(zeroPoints.score() + 4, fourPoints.score(), "$fourPoints")
            assertEquals(4, fourPoints.breakdown().single { it.label == "Greatest Quester" }.value)
        }
    }

    @Test
    fun `quest points never change the Won or Lost outcome`() {
        newlyCoveredInputs(7).forEach { (zeroPoints, sevenPoints) ->
            assertEquals(zeroPoints.outcome(), sevenPoints.outcome(), "$sevenPoints")
        }
    }

    @Test
    fun `Volkare's Return totals Fame, Achievements, quest points and the Volkare bonus`() {
        val input = VolkaresReturnScoringInput(
            fame = 40,
            standardAchievements = emptyAchievements.copy(spellsInDeck = 2, woundsInDeck = 1),
            cityConquered = true,
            volkareDefeated = false,
            combatLevel = CombatLevel.entries.first(),
            raceLevel = RaceLevel.entries.first(),
            cardsRemainingInVolkareDeck = 0,
            questPoints = 5,
        )

        // Hand-derived: 40 Fame + Greatest Knowledge 2x2=4 + Greatest Beating -2x1=-2
        // + 5 quest points + 20 city conquered + 0 Volkare bonus (not defeated) = 67.
        assertEquals(67, input.score())
    }

    @Test
    fun `The Lost Relic totals Fame, quest points and its relic bonuses`() {
        val input = LostRelicScoringInput(
            fame = 30,
            standardAchievements = emptyAchievements,
            relicPiecesFound = 2,
            cardsRemainingInDummyDeck = 3,
            endOfRoundAnnounced = false,
            questPoints = 6,
        )

        // Hand-derived: 30 Fame + 6 quest points + 2 pieces x5=10 + all pieces 10 + 3 Dummy cards
        // + 5 End of Round = 64.
        assertEquals(64, input.score())
    }

    @Test
    fun `For the Council keeps quest points as its base and has no Greatest Quester line`() {
        val input = ForTheCouncilScoringInput(questPoints = 10, reputationTrackSpace = ReputationTrackSpace.CENTER)

        assertTrue(input.breakdown().none { it.label == "Greatest Quester" })
        assertEquals(ScoreLineItem("Quest Points", 10), input.breakdown().first())
    }
}
