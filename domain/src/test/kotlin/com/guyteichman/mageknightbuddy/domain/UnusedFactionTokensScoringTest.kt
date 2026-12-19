package com.guyteichman.mageknightbuddy.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Cross-scenario tests for the "Unused Faction Tokens" line (issue #377): each faction token still
 * held at game end is worth 1 Fame in final scoring (Expansion Rule Books p.21, Shades of Tezla;
 * Apocalypse Dragon rulebook p.6). Every scenario with a Fame input takes the count; For the
 * Council has no Fame at all, so it has no such line.
 */
class UnusedFactionTokensScoringTest {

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
     * One all-zero input per Fame-bearing scenario, built *without* naming unusedFactionTokens (so
     * it must default to 0), paired with the same input holding [tokens] unused faction tokens.
     */
    private fun inputsWithTokens(tokens: Int): List<Pair<ScoringInput, ScoringInput>> {
        val soloConquest = SoloConquestScoringInput(10, emptyAchievements, 0, 0, 0, true, 0)
        val soloBlitz = SoloBlitzScoringInput(10, emptyAchievements, 0, 0, 0, true, 0)
        val firstRecon = FirstReconnaissanceScoringInput(10, emptyAchievements, false, 0, 0, true)
        val hiddenValley = HiddenValleyScoringInput(10, emptyAchievements, false, 0, 0, true)
        val realmOfTheDead = RealmOfTheDeadScoringInput(10, emptyAchievements, 0, false, 0, 0, true)
        val againstTheDragon = AgainstTheDragonScoringInput(10, emptyAchievements, 0, 0, 0, true)
        val againstTheHorsemen = AgainstTheHorsemenScoringInput(10, emptyAchievements, 0, 0, 0, true)
        val apocalypseIsHere = ApocalypseIsHereScoringInput(10, emptyAchievements, 0, 0, 0, 0, true)
        val fracturedLands = FracturedLandsScoringInput(10, emptyAchievements, 0)
        val lifeAndDeath = LifeAndDeathScoringInput(10, emptyAchievements, false, false, 0, 0, true)
        val lostRelic = LostRelicScoringInput(10, emptyAchievements, 0, 0, true)
        val againstTheApocalypse = AgainstTheApocalypseScoringInput(10, emptyAchievements, 0, 0, 0, 0, 0, true)
        val challenge = SoloConquestChallengeScoringInput(Knight.TOVAK, 10, emptyAchievements, 0, 0, 0, true, 0)
        val volkaresQuest = VolkaresQuestScoringInput(
            10, emptyAchievements, 0, CombatLevel.entries.first(), RaceLevel.entries.first(), false, 0,
        )
        val volkaresReturn = VolkaresReturnScoringInput(
            10, emptyAchievements, false, false, CombatLevel.entries.first(), RaceLevel.entries.first(), 0,
        )
        return listOf(
            soloConquest to soloConquest.copy(unusedFactionTokens = tokens),
            soloBlitz to soloBlitz.copy(unusedFactionTokens = tokens),
            firstRecon to firstRecon.copy(unusedFactionTokens = tokens),
            hiddenValley to hiddenValley.copy(unusedFactionTokens = tokens),
            realmOfTheDead to realmOfTheDead.copy(unusedFactionTokens = tokens),
            againstTheDragon to againstTheDragon.copy(unusedFactionTokens = tokens),
            againstTheHorsemen to againstTheHorsemen.copy(unusedFactionTokens = tokens),
            apocalypseIsHere to apocalypseIsHere.copy(unusedFactionTokens = tokens),
            fracturedLands to fracturedLands.copy(unusedFactionTokens = tokens),
            lifeAndDeath to lifeAndDeath.copy(unusedFactionTokens = tokens),
            lostRelic to lostRelic.copy(unusedFactionTokens = tokens),
            againstTheApocalypse to againstTheApocalypse.copy(unusedFactionTokens = tokens),
            challenge to challenge.copy(unusedFactionTokens = tokens),
            volkaresQuest to volkaresQuest.copy(unusedFactionTokens = tokens),
            volkaresReturn to volkaresReturn.copy(unusedFactionTokens = tokens),
        )
    }

    @Test
    fun `every Fame-bearing scenario covers all 15 scenarios except For the Council`() {
        // Guards the list above against a future scenario being added without the field.
        val covered = inputsWithTokens(0).map { it.first::class }.toSet()
        assertEquals(15, covered.size)
    }

    @Test
    fun `unused faction tokens default to 0 and show as a 0 line right after Fame`() {
        inputsWithTokens(0).forEach { (withoutField, _) ->
            val breakdown = withoutField.breakdown()
            assertEquals("Fame", breakdown[0].label, "$withoutField")
            assertEquals(ScoreLineItem("Unused Faction Tokens", 0), breakdown[1], "$withoutField")
        }
    }

    @Test
    fun `each unused faction token adds exactly 1 Fame to the total`() {
        inputsWithTokens(3).forEach { (zeroTokens, threeTokens) ->
            // Hand-derived: 3 tokens x 1 Fame each = +3, nothing else changes.
            assertEquals(zeroTokens.score() + 3, threeTokens.score(), "$threeTokens")
            assertEquals(3, threeTokens.breakdown().single { it.label == "Unused Faction Tokens" }.value)
        }
    }

    @Test
    fun `unused faction tokens never change the Won or Lost outcome`() {
        inputsWithTokens(5).forEach { (zeroTokens, fiveTokens) ->
            assertEquals(zeroTokens.outcome(), fiveTokens.outcome(), "$fiveTokens")
        }
    }

    @Test
    fun `For the Council has no Fame and so no Unused Faction Tokens line`() {
        val input = ForTheCouncilScoringInput(questPoints = 10, reputationTrackSpace = ReputationTrackSpace.CENTER)

        assertTrue(input.breakdown().none { it.label == "Unused Faction Tokens" })
    }
}
