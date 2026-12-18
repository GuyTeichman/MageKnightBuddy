package com.guyteichman.mageknightbuddy.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class FracturedLandsScoringTest {

    @Test
    fun `score sums Fame, Standard Achievements, and Greatest Quester`() {
        val input = FracturedLandsScoringInput(
            fame = 20,
            standardAchievements = StandardAchievements(
                spellsInDeck = 2,
                advancedActionsInDeck = 1,
                units = emptyList(),
                shieldsOnAdventureSites = 0,
                artifacts = 0,
                crystalsInInventory = 0,
                shieldsOnConquerSites = 0,
                woundsInDeck = 0,
            ),
            questPoints = 6,
        )

        // 20 fame + 5 achievements (2*2 + 1) + 6 quest points = 31
        assertEquals(31, FracturedLandsScoring.score(input))
    }

    @Test
    fun `breakdown lists all 9 scoring rules and sums to the same total as score`() {
        val input = FracturedLandsScoringInput(
            fame = 20,
            standardAchievements = StandardAchievements(
                spellsInDeck = 2,
                advancedActionsInDeck = 1,
                units = emptyList(),
                shieldsOnAdventureSites = 0,
                artifacts = 0,
                crystalsInInventory = 0,
                shieldsOnConquerSites = 0,
                woundsInDeck = 0,
            ),
            questPoints = 6,
        )

        val breakdown = FracturedLandsScoring.breakdown(input)

        assertEquals(9, breakdown.size)
        // Issue #377: the Unused Faction Tokens line is always present (0 when none are held).
        assertEquals(0, breakdown.single { it.label == "Unused Faction Tokens" }.value)
        assertEquals(31, breakdown.sumOf { it.value })
        assertEquals(20, breakdown.single { it.label == "Fame" }.value)
        assertEquals(5, breakdown.single { it.label == "Greatest Knowledge" }.value)
        assertEquals(6, breakdown.single { it.label == "Greatest Quester" }.value)
    }

    @Test
    fun `Greatest Beating subtracts 2 Fame per Wound in deck, same as every other scenario`() {
        val input = minimalInput(
            fame = 10,
            standardAchievements = StandardAchievements(
                spellsInDeck = 0,
                advancedActionsInDeck = 0,
                units = emptyList(),
                shieldsOnAdventureSites = 0,
                artifacts = 0,
                crystalsInInventory = 0,
                shieldsOnConquerSites = 0,
                woundsInDeck = 3,
            ),
        )

        // 10 fame - 6 (2 * 3 wounds) = 4
        assertEquals(4, FracturedLandsScoring.score(input))
    }

    @Test
    fun `outcome is always Won, since The Fractured Lands has no lose condition`() {
        val wellScoredInput = minimalInput(fame = 100, questPoints = 20)
        val poorlyScoredInput = minimalInput(fame = 0, questPoints = 0)

        // Unlike every other scenario in this app's scope, the rulebook defines no lose
        // condition at all for The Fractured Lands - every session that's played through counts
        // as a Won, regardless of how well it scored.
        assertEquals(Outcome.WON, FracturedLandsScoring.outcome(wellScoredInput))
        assertEquals(Outcome.WON, FracturedLandsScoring.outcome(poorlyScoredInput))
    }

    private fun minimalInput(
        fame: Int = 0,
        standardAchievements: StandardAchievements = StandardAchievements(
            spellsInDeck = 0,
            advancedActionsInDeck = 0,
            units = emptyList(),
            shieldsOnAdventureSites = 0,
            artifacts = 0,
            crystalsInInventory = 0,
            shieldsOnConquerSites = 0,
            woundsInDeck = 0,
        ),
        questPoints: Int = 0,
    ) = FracturedLandsScoringInput(
        fame = fame,
        standardAchievements = standardAchievements,
        questPoints = questPoints,
    )
}
