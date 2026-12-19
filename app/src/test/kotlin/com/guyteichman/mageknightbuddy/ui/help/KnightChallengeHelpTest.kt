package com.guyteichman.mageknightbuddy.ui.help

import com.guyteichman.mageknightbuddy.domain.Knight
import com.guyteichman.mageknightbuddy.domain.Scenario
import com.guyteichman.mageknightbuddy.domain.SoloConquestChallengeScoring
import com.guyteichman.mageknightbuddy.domain.SoloConquestChallengeScoringInput
import com.guyteichman.mageknightbuddy.domain.StandardAchievements
import com.guyteichman.mageknightbuddy.domain.UnitTally
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class KnightChallengeHelpTest {

    private val help = parseFieldHelp(File("src/main/assets/field_help.json").readText())

    private val achievementKeys = listOf(
        "Greatest Knowledge",
        "Greatest Leader",
        "Greatest Adventurer",
        "Greatest Loot",
        "Greatest Conqueror",
        "Greatest Beating",
    )

    private val cityKeys = listOf("Cities Conquered", "All Cities Conquered")

    // Hand-derived from docs/rules/solo-conquest-challenge.md's Scoring table (AD rulebook p.42):
    // which Standard Achievements each Knight's challenge changes. Krang only adds a bonus line.
    private val expectedOverrides: Map<Knight, Set<String>> = mapOf(
        Knight.ARYTHEA to setOf("Greatest Leader", "Greatest Beating"),
        Knight.GOLDYX to setOf("Greatest Knowledge", "Greatest Loot"),
        Knight.NOROWAS to setOf("Greatest Leader"),
        Knight.TOVAK to setOf("Greatest Conqueror"),
        Knight.WOLFHAWK to setOf("Greatest Adventurer"),
        Knight.KRANG to emptySet(),
        Knight.BRAEVALAR to setOf("Greatest Knowledge"),
        Knight.CORAL to setOf("Greatest Loot"),
    )

    // Hand-derived from the same doc: the phrases each Knight entry must state. The Scoring table
    // gives the values; the Outcome table gives the win condition, which goes on the entry for
    // the page where that tally is entered (never on "All Cities Conquered").
    private val expectedPhrases: Map<Pair<Knight, String>, List<String>> = mapOf(
        (Knight.ARYTHEA to "Greatest Leader") to listOf("full level"),
        (Knight.ARYTHEA to "Greatest Beating") to listOf("no Fame", "at least 10 total Wounds"),
        (Knight.GOLDYX to "Greatest Knowledge") to
            listOf("3 Fame per Spell", "1 Fame per Advanced Action", "at least 4 Spells"),
        (Knight.GOLDYX to "Greatest Loot") to listOf("2 Fame per Artifact", "1 Fame per crystal"),
        (Knight.NOROWAS to "Greatest Leader") to
            listOf("2 Fame per level", "unwounded Unit", "at least 10 levels"),
        (Knight.TOVAK to "Greatest Conqueror") to listOf("4 Fame per Shield", "at least 4 of these"),
        (Knight.WOLFHAWK to "Greatest Adventurer") to listOf("4 Fame per Shield", "at least 4 of these"),
        (Knight.BRAEVALAR to "Greatest Knowledge") to
            listOf("2 Fame per Spell", "2 Fame per Advanced Action"),
        (Knight.CORAL to "Greatest Loot") to
            listOf("4 Fame per Artifact", "1 Fame per crystal", "at least 3 Artifacts and 4 crystals"),
    )

    // Knights whose win condition is not on a page with its own Knight-only help entry, so it
    // must be stated on the override entry above with the same wording the standard help uses.
    private val winConditionEntries = setOf(
        Knight.ARYTHEA to "Greatest Beating",
        Knight.GOLDYX to "Greatest Knowledge",
        Knight.NOROWAS to "Greatest Leader",
        Knight.TOVAK to "Greatest Conqueror",
        Knight.WOLFHAWK to "Greatest Adventurer",
        Knight.CORAL to "Greatest Loot",
    )

    @Test
    fun `in Solo Conquest Challenge each overridden field resolves to its Knight entry and the rest stay standard`() {
        Knight.entries.forEach { knight ->
            val knightFields = expectedOverrides.getValue(knight)
            (achievementKeys + cityKeys).forEach { key ->
                val expected = if (key in knightFields) knightChallengeHelpKey(knight, key) else key
                assertEquals(
                    listOf(expected),
                    resolveHelpKeys(listOf(key), Scenario.SoloConquestChallenge, knight, help),
                    "$knight / $key",
                )
            }
        }
    }

    @Test
    fun `other scenarios always resolve to the standard entries`() {
        val keys = achievementKeys + cityKeys
        Scenario.entries.filter { it != Scenario.SoloConquestChallenge }.forEach { scenario ->
            Knight.entries.forEach { knight ->
                assertEquals(keys, resolveHelpKeys(keys, scenario, knight, help), "$scenario / $knight")
            }
        }
    }

    @Test
    fun `Knight entries cover exactly the categories the scoring engine overrides`() {
        // Every tally non-zero, so a changed multiplier always changes the line's value.
        val achievements = StandardAchievements(
            spellsInDeck = 3,
            advancedActionsInDeck = 5,
            units = listOf(UnitTally(level = 3, healthyCount = 1, woundedCount = 1)),
            shieldsOnAdventureSites = 2,
            artifacts = 3,
            crystalsInInventory = 5,
            shieldsOnConquerSites = 3,
            woundsInDeck = 4,
        )
        val standard = mapOf(
            "Greatest Knowledge" to achievements.greatestKnowledge(),
            "Greatest Leader" to achievements.greatestLeader(),
            "Greatest Adventurer" to achievements.greatestAdventurer(),
            "Greatest Loot" to achievements.greatestLoot(),
            "Greatest Conqueror" to achievements.greatestConqueror(),
            "Greatest Beating" to achievements.greatestBeating(),
        )
        Knight.entries.forEach { knight ->
            val input = SoloConquestChallengeScoringInput(
                knight = knight,
                fame = 0,
                standardAchievements = achievements,
                citiesConquered = 2,
                roundsFinishedEarly = 0,
                cardsRemainingInDummyDeck = 0,
                endOfRoundAnnounced = false,
                questPoints = 0,
            )
            val overridden = SoloConquestChallengeScoring.breakdown(input)
                .filter { it.label in standard && it.value != standard.getValue(it.label) }
                .map { it.label }
                .toSet()
            assertEquals(expectedOverrides.getValue(knight), overridden, "$knight engine overrides")

            val withEntries = achievementKeys.filter { knightChallengeHelpKey(knight, it) in help }.toSet()
            assertEquals(overridden, withEntries, "$knight help entries")
        }
    }

    @Test
    fun `every Knight entry states the hand-derived rule and cites AD p42`() {
        val knightKeys = help.keys.filter { "'s challenge: " in it }.toSet()
        val expectedKeys = expectedPhrases.keys.map { (knight, field) -> knightChallengeHelpKey(knight, field) }.toSet()
        assertEquals(expectedKeys, knightKeys)

        expectedPhrases.forEach { (knightAndField, phrases) ->
            val (knight, field) = knightAndField
            val entry = assertNotNull(help[knightChallengeHelpKey(knight, field)], "$knight / $field")
            assertTrue(entry.text.startsWith("${knight.displayName} only: "), entry.text)
            // The win condition appears only on the entry for the page where its tally is entered.
            assertEquals(
                knightAndField in winConditionEntries,
                "To win the scenario" in entry.text,
                "$knight / $field win condition: ${entry.text}",
            )
            phrases.forEach { assertTrue(it in entry.text, "$knight / $field missing '$it': ${entry.text}") }
            assertTrue(
                "Solo Conquest Challenge, Apocalypse Dragon rulebook p.42" in entry.source,
                "$knight / $field source: ${entry.source}",
            )
        }
    }
}
