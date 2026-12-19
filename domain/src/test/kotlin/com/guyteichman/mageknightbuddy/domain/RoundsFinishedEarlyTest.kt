package com.guyteichman.mageknightbuddy.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Issue #393: each scenario's "Rounds finished early" input is bounded by that scenario's own
 * Round limit, not a blanket 6. Every expected limit below is read by hand off the Solo "Length"
 * line of the matching rules doc under docs/rules (cited per row), not off the code.
 */
class RoundsFinishedEarlyTest {

    private val noAchievements = StandardAchievements(
        spellsInDeck = 0,
        advancedActionsInDeck = 0,
        units = emptyList(),
        shieldsOnAdventureSites = 0,
        artifacts = 0,
        crystalsInInventory = 0,
        shieldsOnConquerSites = 0,
        woundsInDeck = 0,
    )

    /** One row per scenario that scores Rounds finished early: its hand-derived limit, and a way to build its input. */
    private data class Row(val scenario: Scenario, val expectedLimit: Int, val build: (Int) -> ScoringInput)

    private val rows = listOf(
        // solo-conquest.md, Overview: "Six rounds (3 days and 3 nights)" (rulebook p.19).
        Row(Scenario.SoloConquest, 6) { r ->
            SoloConquestScoringInput(0, noAchievements, 0, r, 0, true, 0)
        },
        // solo-blitz.md, Overview: "four Rounds (2 days and 2 nights)" (AD p.24).
        Row(Scenario.SoloBlitz, 4) { r ->
            SoloBlitzScoringInput(0, noAchievements, 0, r, 0, true, 0)
        },
        // first-reconnaissance.md, Setup > Solo: "Four rounds (2 days and 2 nights)" (AD p.23).
        // The Cooperative variant is 3 Rounds, but the Score Calculator only scores Solo.
        Row(Scenario.FirstReconnaissance, 4) { r ->
            FirstReconnaissanceScoringInput(0, noAchievements, false, r, 0, true)
        },
        // hidden-valley.md, Overview: "Four Rounds (2 days and 2 nights)" (all variants).
        Row(Scenario.HiddenValley, 4) { r ->
            HiddenValleyScoringInput(0, noAchievements, false, r, 0, true)
        },
        // realm-of-the-dead.md, Overview: "Four Rounds (2 days and 2 nights)".
        Row(Scenario.RealmOfTheDead, 4) { r ->
            RealmOfTheDeadScoringInput(0, noAchievements, 0, false, r, 0, true)
        },
        // against-the-dragon.md, Overview: "Four rounds (2 days and 2 nights)".
        Row(Scenario.AgainstTheDragon, 4) { r ->
            AgainstTheDragonScoringInput(0, noAchievements, 0, r, 0, true)
        },
        // against-the-horsemen.md, Overview: "Four rounds (2 days and 2 nights)".
        Row(Scenario.AgainstTheHorsemen, 4) { r ->
            AgainstTheHorsemenScoringInput(0, noAchievements, 0, r, 0, true)
        },
        // apocalypse-is-here.md, Overview: "Six rounds (3 days and 3 nights)".
        Row(Scenario.ApocalypseIsHere, 6) { r ->
            ApocalypseIsHereScoringInput(0, noAchievements, 0, 0, r, 0, true)
        },
        // life-and-death.md, Overview: "Six rounds (3 days and 3 nights)".
        Row(Scenario.LifeAndDeath, 6) { r ->
            LifeAndDeathScoringInput(0, noAchievements, false, false, r, 0, true)
        },
        // against-the-apocalypse.md, Overview: "Three rounds (2 days and 1 night)".
        Row(Scenario.AgainstTheApocalypse, 3) { r ->
            AgainstTheApocalypseScoringInput(0, noAchievements, 0, 0, 0, r, 0, true)
        },
        // solo-conquest-challenge.md, Overview: "Six rounds (3 days and 3 nights)".
        Row(Scenario.SoloConquestChallenge, 6) { r ->
            SoloConquestChallengeScoringInput(Knight.TOVAK, 0, noAchievements, 0, r, 0, true, 0)
        },
    )

    @Test
    fun `each scenario's Round limit matches its rules doc`() {
        rows.forEach { row ->
            val scenario = row.scenario as ScoresRoundsFinishedEarly
            assertEquals(row.expectedLimit, scenario.roundLimit, "Round limit of ${row.scenario.displayName}")
        }
    }

    @Test
    fun `rounds finished early range runs from 0 to one below the Round limit`() {
        // The game can end at the earliest during Round 1, which is (limit - 1) Rounds early.
        assertEquals(0..5, Scenario.SoloConquest.roundsFinishedEarlyRange)
        assertEquals(0..3, Scenario.HiddenValley.roundsFinishedEarlyRange)
        assertEquals(0..2, Scenario.AgainstTheApocalypse.roundsFinishedEarlyRange)
    }

    @Test
    fun `only scenarios that score Rounds finished early carry a Round limit`() {
        // For the Council, The Fractured Lands, The Lost Relic and both Volkare scenarios have no
        // "+30 per Round finished early" line in their Scoring sections.
        val withLimit = Scenario.entries.filter { it is ScoresRoundsFinishedEarly }.toSet()
        assertEquals(rows.map { it.scenario }.toSet(), withLimit)
    }

    @Test
    fun `every input accepts 0 and one below its Round limit`() {
        rows.forEach { row ->
            assertEquals(0, row.build(0).roundsEarlyLine(), row.scenario.displayName)
            // 30 Fame per Round (ROUNDS_EARLY_FAME, rulebook p.19 and each scenario's Scoring section).
            assertEquals((row.expectedLimit - 1) * 30, row.build(row.expectedLimit - 1).roundsEarlyLine(), row.scenario.displayName)
        }
    }

    @Test
    fun `every input rejects the Round limit itself`() {
        rows.forEach { row ->
            val error = assertFailsWith<IllegalArgumentException>(row.scenario.displayName) { row.build(row.expectedLimit) }
            assertTrue("roundsFinishedEarly" in error.message.orEmpty(), error.message)
        }
    }

    @Test
    fun `every input rejects a negative count`() {
        rows.forEach { row ->
            assertFailsWith<IllegalArgumentException>(row.scenario.displayName) { row.build(-1) }
        }
    }

    private fun ScoringInput.roundsEarlyLine(): Int = breakdown().single { it.label == "Rounds Finished Early" }.value
}
