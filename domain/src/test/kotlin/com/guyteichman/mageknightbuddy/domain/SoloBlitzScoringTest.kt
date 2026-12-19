package com.guyteichman.mageknightbuddy.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * Expected values below are worked out by hand from docs/rules/solo-blitz.md's "Scoring" and
 * "Outcome" sections (Apocalypse Dragon rulebook p.24), not read off the implementation.
 */
class SoloBlitzScoringTest {

    @Test
    fun `score sums Fame, Standard Achievements, Greatest Quester, and every Solo Blitz bonus`() {
        val input = SoloBlitzScoringInput(
            fame = 40,
            standardAchievements = achievements(spellsInDeck = 1, advancedActionsInDeck = 2, woundsInDeck = 1),
            citiesConquered = 1,
            roundsFinishedEarly = 1,
            cardsRemainingInDummyDeck = 3,
            endOfRoundAnnounced = false,
            questPoints = 2,
        )

        // 40 Fame + Greatest Knowledge (2*1 + 2 = 4) + Greatest Beating (-2*1 = -2)
        // + 2 quest points + 10 (the one city) + 15 (all cities = the one city)
        // + 1*30 (finished in Round 3 of 4) + 3 Dummy cards + 5 (End of Round not announced) = 107
        assertEquals(107, SoloBlitzScoring.score(input))
    }

    @Test
    fun `breakdown has the same 14 lines as Solo Conquest and sums to score`() {
        val input = SoloBlitzScoringInput(
            fame = 40,
            standardAchievements = achievements(spellsInDeck = 1, advancedActionsInDeck = 2, woundsInDeck = 1),
            citiesConquered = 1,
            roundsFinishedEarly = 1,
            cardsRemainingInDummyDeck = 3,
            endOfRoundAnnounced = false,
            questPoints = 2,
            unusedFactionTokens = 2,
        )

        val breakdown = SoloBlitzScoring.breakdown(input)

        assertEquals(
            listOf(
                ScoreLineItem("Fame", 40),
                // 2 unused faction tokens x 1 Fame each (docs/rules/faction-reward-tokens.md).
                ScoreLineItem("Unused Faction Tokens", 2),
                ScoreLineItem("Greatest Knowledge", 4),
                ScoreLineItem("Greatest Leader", 0),
                ScoreLineItem("Greatest Adventurer", 0),
                ScoreLineItem("Greatest Loot", 0),
                ScoreLineItem("Greatest Conqueror", 0),
                ScoreLineItem("Greatest Beating", -2),
                ScoreLineItem("Greatest Quester", 2),
                ScoreLineItem("Cities Conquered", 10),
                ScoreLineItem("All Cities Conquered", 15),
                ScoreLineItem("Rounds Finished Early", 30),
                ScoreLineItem("Dummy Player's Deck", 3),
                ScoreLineItem("End of Round", 5),
            ),
            breakdown,
        )
        assertEquals(SoloBlitzScoring.score(input), breakdown.sumOf { it.value })
        // Same tallies as the 107-point test above, plus the 2 faction tokens.
        assertEquals(109, SoloBlitzScoring.score(input))
    }

    @Test
    fun `unused faction tokens default to 0 so a pre-#377 input scores as before`() {
        val input = minimalInput(citiesConquered = 1)
        assertEquals(0, input.unusedFactionTokens)
        assertEquals(ScoreLineItem("Unused Faction Tokens", 0), SoloBlitzScoring.breakdown(input)[1])
    }

    @Test
    fun `the all-cities bonus needs only the one city, unlike Solo Conquest's two`() {
        // Same tallies, one city conquered: Solo Blitz has a single city, so 1 = all of them (+15),
        // where Solo Conquest's 2-city setup would withhold the +15.
        val blitz = minimalInput(citiesConquered = 1)
        assertEquals(25, SoloBlitzScoring.score(blitz))
    }

    @Test
    fun `finishing in Round 1 scores the maximum 3 Rounds early`() {
        // Round limit is 4, so the earliest possible finish (during Round 1) is 3 Rounds early: +90.
        val input = minimalInput(citiesConquered = 1, roundsFinishedEarly = 3)
        assertEquals(10 + 15 + 90, SoloBlitzScoring.score(input))
    }

    @Test
    fun `outcome is Won when the city was conquered`() {
        assertEquals(Outcome.WON, SoloBlitzScoring.outcome(minimalInput(citiesConquered = 1)))
    }

    @Test
    fun `outcome is Lost when the city was not conquered, and a score is still produced`() {
        val input = minimalInput(citiesConquered = 0, fame = 12)
        assertEquals(Outcome.LOST, SoloBlitzScoring.outcome(input))
        // No city bonuses, End of Round already announced (minimalInput), so just the Fame.
        assertEquals(12, SoloBlitzScoring.score(input))
    }

    @Test
    fun `citiesConquered is bounded to the single city`() {
        assertFailsWith<IllegalArgumentException> { minimalInput(citiesConquered = 2) }
        assertFailsWith<IllegalArgumentException> { minimalInput(citiesConquered = -1) }
    }

    @Test
    fun `roundsFinishedEarly is bounded to 0-3 by the 4-Round limit`() {
        assertFailsWith<IllegalArgumentException> { minimalInput(citiesConquered = 1, roundsFinishedEarly = 4) }
        assertFailsWith<IllegalArgumentException> { minimalInput(citiesConquered = 1, roundsFinishedEarly = -1) }
        assertEquals(0..3, Scenario.SoloBlitz.roundsFinishedEarlyRange)
    }

    private fun minimalInput(citiesConquered: Int, roundsFinishedEarly: Int = 0, fame: Int = 0) =
        SoloBlitzScoringInput(
            fame = fame,
            standardAchievements = achievements(),
            citiesConquered = citiesConquered,
            roundsFinishedEarly = roundsFinishedEarly,
            cardsRemainingInDummyDeck = 0,
            endOfRoundAnnounced = true,
            questPoints = 0,
        )

    private fun achievements(spellsInDeck: Int = 0, advancedActionsInDeck: Int = 0, woundsInDeck: Int = 0) =
        StandardAchievements(
            spellsInDeck = spellsInDeck,
            advancedActionsInDeck = advancedActionsInDeck,
            units = emptyList(),
            shieldsOnAdventureSites = 0,
            artifacts = 0,
            crystalsInInventory = 0,
            shieldsOnConquerSites = 0,
            woundsInDeck = woundsInDeck,
        )
}
