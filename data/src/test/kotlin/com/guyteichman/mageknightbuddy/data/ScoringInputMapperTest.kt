package com.guyteichman.mageknightbuddy.data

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
import com.guyteichman.mageknightbuddy.domain.RaceLevel
import com.guyteichman.mageknightbuddy.domain.RealmOfTheDeadScoringInput
import com.guyteichman.mageknightbuddy.domain.ReputationTrackSpace
import com.guyteichman.mageknightbuddy.domain.ScoringInput
import com.guyteichman.mageknightbuddy.domain.SoloBlitzScoringInput
import com.guyteichman.mageknightbuddy.domain.SoloConquestChallengeScoringInput
import com.guyteichman.mageknightbuddy.domain.SoloConquestScoringInput
import com.guyteichman.mageknightbuddy.domain.StandardAchievements
import com.guyteichman.mageknightbuddy.domain.UnitTally
import com.guyteichman.mageknightbuddy.domain.VolkaresQuestScoringInput
import com.guyteichman.mageknightbuddy.domain.VolkaresReturnScoringInput
import com.guyteichman.mageknightbuddy.domain.breakdown
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Tests the JSON-column mapping between every [ScoringInput] variant and its mirroring
 * [ScoringInputDto] variant - the layer that lets [ScoringSessionEntity] persist all 5 scenarios'
 * differently-shaped inputs through a single `inputJson` string column instead of one wide,
 * flattened set of Room columns (see [DummyPlayerEventDto] for the precedent this follows).
 */
class ScoringInputMapperTest {

    private val achievements = StandardAchievements(
        spellsInDeck = 3,
        advancedActionsInDeck = 2,
        units = listOf(
            UnitTally(level = 1, healthyCount = 1, woundedCount = 2),
            UnitTally(level = 2, healthyCount = 3, woundedCount = 0),
            UnitTally(level = 3, healthyCount = 0, woundedCount = 1),
            UnitTally(level = 4, healthyCount = 2, woundedCount = 2),
        ),
        shieldsOnAdventureSites = 5,
        artifacts = 4,
        crystalsInInventory = 7,
        shieldsOnConquerSites = 6,
        woundsInDeck = 3,
    )

    @Test
    fun `SoloConquestScoringInput round-trips through ScoringInputDto and JSON`() {
        val input = SoloConquestScoringInput(
            fame = 72,
            standardAchievements = achievements,
            citiesConquered = 2,
            roundsFinishedEarly = 1,
            cardsRemainingInDummyDeck = 8,
            endOfRoundAnnounced = false,
            questPoints = 9,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `SoloBlitzScoringInput maps to its own solo_blitz DTO variant and round-trips through JSON`() {
        val input = SoloBlitzScoringInput(
            fame = 41,
            standardAchievements = achievements,
            citiesConquered = 1,
            roundsFinishedEarly = 2,
            cardsRemainingInDummyDeck = 5,
            endOfRoundAnnounced = false,
            questPoints = 3,
            unusedFactionTokens = 2,
        )

        // Independently derived expected values (not read off the mapper's output): Solo Blitz must
        // land in its *own* DTO variant, tagged "solo_blitz" - if it reused Solo Conquest's
        // "solo_conquest" tag, it would come back as a SoloConquestScoringInput and be scored
        // against 2 cities.
        val dto = input.toDto()
        assertEquals(
            ScoringInputDto.SoloBlitz(
                fame = 41,
                standardAchievements = achievements.let {
                    StandardAchievementsDto(
                        spellsInDeck = 3,
                        advancedActionsInDeck = 2,
                        units = listOf(
                            UnitTallyDto(level = 1, healthyCount = 1, woundedCount = 2),
                            UnitTallyDto(level = 2, healthyCount = 3, woundedCount = 0),
                            UnitTallyDto(level = 3, healthyCount = 0, woundedCount = 1),
                            UnitTallyDto(level = 4, healthyCount = 2, woundedCount = 2),
                        ),
                        shieldsOnAdventureSites = 5,
                        artifacts = 4,
                        crystalsInInventory = 7,
                        shieldsOnConquerSites = 6,
                        woundsInDeck = 3,
                    )
                },
                citiesConquered = 1,
                roundsFinishedEarly = 2,
                cardsRemainingInDummyDeck = 5,
                endOfRoundAnnounced = false,
                questPoints = 3,
                unusedFactionTokens = 2,
            ),
            dto,
        )
        val json = Json.encodeToString<ScoringInputDto>(dto)
        assertEquals(true, json.startsWith("""{"type":"solo_blitz","fame":41,"""), json)
        // Declared last in the DTO (issue #377), so it is the final key.
        assertEquals(true, json.endsWith(""""questPoints":3,"unusedFactionTokens":2}"""), json)

        assertRoundTrips(input)
    }

    @Test
    fun `FirstReconnaissanceScoringInput round-trips through ScoringInputDto and JSON`() {
        val input = FirstReconnaissanceScoringInput(
            fame = 20,
            standardAchievements = achievements,
            cityRevealed = true,
            roundsFinishedEarly = 1,
            cardsRemainingInDummyDeck = 3,
            endOfRoundAnnounced = false,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `ForTheCouncilScoringInput round-trips through ScoringInputDto and JSON, including a negative modifier`() {
        val input = ForTheCouncilScoringInput(
            questPoints = 12,
            reputationTrackSpace = ReputationTrackSpace.MINUS_3,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `ForTheCouncilScoringInput round-trips an X space too`() {
        val input = ForTheCouncilScoringInput(
            questPoints = 12,
            reputationTrackSpace = ReputationTrackSpace.NEGATIVE_X,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `HiddenValleyScoringInput round-trips through ScoringInputDto and JSON`() {
        val input = HiddenValleyScoringInput(
            fame = 15,
            standardAchievements = achievements,
            highPriestessDefeated = true,
            roundsFinishedEarly = 0,
            cardsRemainingInDummyDeck = 5,
            endOfRoundAnnounced = true,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `RealmOfTheDeadScoringInput round-trips through ScoringInputDto and JSON`() {
        val input = RealmOfTheDeadScoringInput(
            fame = 18,
            standardAchievements = achievements,
            graveyardsSealed = 2,
            necromancerDefeated = true,
            roundsFinishedEarly = 1,
            cardsRemainingInDummyDeck = 4,
            endOfRoundAnnounced = false,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `AgainstTheDragonScoringInput round-trips through ScoringInputDto and JSON`() {
        val input = AgainstTheDragonScoringInput(
            fame = 30,
            standardAchievements = achievements,
            headsDefeated = 3,
            roundsFinishedEarly = 1,
            cardsRemainingInDummyDeck = 4,
            endOfRoundAnnounced = false,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `AgainstTheHorsemenScoringInput round-trips through ScoringInputDto and JSON`() {
        val input = AgainstTheHorsemenScoringInput(
            fame = 25,
            standardAchievements = achievements,
            horsemenDefeated = 4,
            roundsFinishedEarly = 0,
            cardsRemainingInDummyDeck = 2,
            endOfRoundAnnounced = true,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `ApocalypseIsHereScoringInput round-trips through ScoringInputDto and JSON`() {
        val input = ApocalypseIsHereScoringInput(
            fame = 45,
            standardAchievements = achievements,
            horsemenDefeated = 2,
            headsDefeated = 4,
            roundsFinishedEarly = 1,
            cardsRemainingInDummyDeck = 6,
            endOfRoundAnnounced = false,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `FracturedLandsScoringInput round-trips through ScoringInputDto and JSON`() {
        val input = FracturedLandsScoringInput(
            fame = 15,
            standardAchievements = achievements,
            questPoints = 8,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `LifeAndDeathScoringInput round-trips through ScoringInputDto and JSON`() {
        val input = LifeAndDeathScoringInput(
            fame = 35,
            standardAchievements = achievements,
            tezlaSpiritDefeated = true,
            darkTezlaDefeated = false,
            roundsFinishedEarly = 1,
            cardsRemainingInDummyDeck = 3,
            endOfRoundAnnounced = false,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `LostRelicScoringInput round-trips through ScoringInputDto and JSON`() {
        val input = LostRelicScoringInput(
            fame = 22,
            standardAchievements = achievements,
            relicPiecesFound = 2,
            cardsRemainingInDummyDeck = 5,
            endOfRoundAnnounced = true,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `AgainstTheApocalypseScoringInput round-trips through ScoringInputDto and JSON`() {
        val input = AgainstTheApocalypseScoringInput(
            fame = 28,
            standardAchievements = achievements,
            destroyedSiteTokens = 3,
            zigguratFloorsConquered = 1,
            pyramidFloorsConquered = 1,
            roundsFinishedEarly = 1,
            cardsRemainingInDummyDeck = 5,
            endOfRoundAnnounced = false,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `SoloConquestChallengeScoringInput round-trips through ScoringInputDto and JSON, Knight-specific fields included`() {
        val input = SoloConquestChallengeScoringInput(
            knight = Knight.BRAEVALAR,
            fame = 45,
            standardAchievements = achievements,
            citiesConquered = 2,
            roundsFinishedEarly = 1,
            cardsRemainingInDummyDeck = 5,
            endOfRoundAnnounced = false,
            questPoints = 6,
            allBasicActionsInDeck = true,
            distinctAdvancedActionColorsInDeck = 3,
            finalSpaceMoveCostAtNight = 5,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `VolkaresQuestScoringInput round-trips through ScoringInputDto and JSON`() {
        val input = VolkaresQuestScoringInput(
            fame = 32,
            standardAchievements = achievements,
            citiesConquered = 2,
            combatLevel = CombatLevel.HEROIC,
            raceLevel = RaceLevel.TIGHT,
            volkareDefeated = true,
            cardsRemainingInVolkaresDeck = 5,
        )

        assertRoundTrips(input)
    }

    @Test
    fun `VolkaresReturnScoringInput round-trips through ScoringInputDto and JSON`() {
        val input = VolkaresReturnScoringInput(
            fame = 27,
            standardAchievements = achievements,
            cityConquered = true,
            volkareDefeated = false,
            combatLevel = CombatLevel.LEGENDARY,
            raceLevel = RaceLevel.THRILLING,
            cardsRemainingInVolkareDeck = 8,
        )

        assertRoundTrips(input)
    }

    // Issue #377 backward compatibility: every Fame-bearing DTO, written exactly as v1.0.0 wrote it
    // (no unusedFactionTokens key - the DTO shape on the v1.0.0 tag is identical to this one minus
    // that field). Hand-written JSON, not produced by this build's encoder.
    private val oldAchievementsJson = """{"spellsInDeck":1,"advancedActionsInDeck":0,"units":[],""" +
        """"shieldsOnAdventureSites":0,"artifacts":0,"crystalsInInventory":0,"shieldsOnConquerSites":0,"woundsInDeck":0}"""
    private val oldShapePayloads = listOf(
        """{"type":"solo_conquest","fame":10,"standardAchievements":$oldAchievementsJson,"citiesConquered":0,"roundsFinishedEarly":0,"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true,"questPoints":0}""",
        // Solo Blitz (issue #382) never shipped without the field, but a record from a pre-merge build
        // of that branch has this shape, and it must load the same way as every other scenario.
        """{"type":"solo_blitz","fame":10,"standardAchievements":$oldAchievementsJson,"citiesConquered":0,"roundsFinishedEarly":0,"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true,"questPoints":0}""",
        """{"type":"first_reconnaissance","fame":10,"standardAchievements":$oldAchievementsJson,"cityRevealed":false,"roundsFinishedEarly":0,"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true}""",
        """{"type":"hidden_valley","fame":10,"standardAchievements":$oldAchievementsJson,"highPriestessDefeated":false,"roundsFinishedEarly":0,"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true}""",
        """{"type":"realm_of_the_dead","fame":10,"standardAchievements":$oldAchievementsJson,"graveyardsSealed":0,"necromancerDefeated":false,"roundsFinishedEarly":0,"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true}""",
        """{"type":"against_the_dragon","fame":10,"standardAchievements":$oldAchievementsJson,"headsDefeated":0,"roundsFinishedEarly":0,"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true}""",
        """{"type":"against_the_horsemen","fame":10,"standardAchievements":$oldAchievementsJson,"horsemenDefeated":0,"roundsFinishedEarly":0,"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true}""",
        """{"type":"apocalypse_is_here","fame":10,"standardAchievements":$oldAchievementsJson,"horsemenDefeated":0,"headsDefeated":0,"roundsFinishedEarly":0,"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true}""",
        """{"type":"the_fractured_lands","fame":10,"standardAchievements":$oldAchievementsJson,"questPoints":0}""",
        """{"type":"life_and_death","fame":10,"standardAchievements":$oldAchievementsJson,"tezlaSpiritDefeated":false,"darkTezlaDefeated":false,"roundsFinishedEarly":0,"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true}""",
        """{"type":"lost_relic","fame":10,"standardAchievements":$oldAchievementsJson,"relicPiecesFound":0,"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true}""",
        """{"type":"against_the_apocalypse","fame":10,"standardAchievements":$oldAchievementsJson,"destroyedSiteTokens":0,"zigguratFloorsConquered":0,"pyramidFloorsConquered":0,"roundsFinishedEarly":0,"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true}""",
        """{"type":"solo_conquest_challenge","knightName":"TOVAK","fame":10,"standardAchievements":$oldAchievementsJson,"citiesConquered":0,"roundsFinishedEarly":0,"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true,"questPoints":0,"woundCardsOnUnits":0,"distinctCrystalColorsInInventory":0,"puppetMasterHighestFameValue":0,"puppetMasterDistinctFameValues":0,"allBasicActionsInDeck":false,"distinctAdvancedActionColorsInDeck":0,"finalSpaceMoveCostAtNight":2}""",
        """{"type":"volkares_quest","fame":10,"standardAchievements":$oldAchievementsJson,"citiesConquered":0,"combatLevelName":"${CombatLevel.entries.first().name}","raceLevelName":"${RaceLevel.entries.first().name}","volkareDefeated":false,"cardsRemainingInVolkaresDeck":0}""",
        """{"type":"volkares_return","fame":10,"standardAchievements":$oldAchievementsJson,"cityConquered":false,"volkareDefeated":false,"combatLevelName":"${CombatLevel.entries.first().name}","raceLevelName":"${RaceLevel.entries.first().name}","cardsRemainingInVolkareDeck":0}""",
    )

    @Test
    fun `a pre-issue-377 payload with no unusedFactionTokens key loads as 0 for every Fame-bearing scenario`() {
        assertEquals(15, oldShapePayloads.size)
        oldShapePayloads.forEach { json ->
            val input = Json.decodeFromString<ScoringInputDto>(json).toDomain()

            assertEquals(0, input.breakdown().single { it.label == "Unused Faction Tokens" }.value, json)
            // Writing it back with 0 tokens omits the key again (encodeDefaults is off), so a session
            // that never used faction tokens keeps exactly the shape v1.0.0 can read.
            assertFalse(Json.encodeToString(input.toDto()).contains("unusedFactionTokens"), json)
        }
    }

    @Test
    fun `a non-zero unusedFactionTokens count is written and read back for every Fame-bearing scenario`() {
        oldShapePayloads.forEach { oldJson ->
            // Same payload as above, with 4 unused faction tokens added - hand-built, not encoder output.
            val json = oldJson.removeSuffix("}") + ""","unusedFactionTokens":4}"""
            val input = Json.decodeFromString<ScoringInputDto>(json).toDomain()

            assertEquals(4, input.breakdown().single { it.label == "Unused Faction Tokens" }.value, json)
            val reEncoded = Json.encodeToString(input.toDto())
            assertTrue(reEncoded.contains(""""unusedFactionTokens":4"""), reEncoded)
            assertEquals(input, Json.decodeFromString<ScoringInputDto>(reEncoded).toDomain())
        }
    }

    // Issue #420: the 11 scenarios that gained a questPoints field. Their old-shape payloads above
    // carry no questPoints key at all (the other 4 always had a required one).
    private val questPointsAddedTypes = setOf(
        "first_reconnaissance", "hidden_valley", "realm_of_the_dead", "against_the_dragon",
        "against_the_horsemen", "apocalypse_is_here", "life_and_death", "lost_relic",
        "against_the_apocalypse", "volkares_quest", "volkares_return",
    )
    private val questPointsAddedPayloads
        get() = oldShapePayloads.filter { it.substringAfter(""""type":"""").substringBefore('"') in questPointsAddedTypes }

    @Test
    fun `a payload with no questPoints key loads as 0 Greatest Quester for every scenario that gained it`() {
        assertEquals(11, questPointsAddedPayloads.size)
        questPointsAddedPayloads.forEach { json ->
            assertFalse(json.contains("questPoints"), json)
            val input = Json.decodeFromString<ScoringInputDto>(json).toDomain()

            assertEquals(0, input.breakdown().single { it.label == "Greatest Quester" }.value, json)
            // Writing it back with 0 quest points omits the key again (encodeDefaults is off), so a
            // session played without Quest cards keeps the shape older builds can read.
            assertFalse(Json.encodeToString(input.toDto()).contains("questPoints"), json)
        }
    }

    @Test
    fun `every old-shape payload shows a Greatest Quester line, For the Council aside`() {
        // The 4 scenarios that always had the field stored "questPoints":0, so all 15 read 0.
        oldShapePayloads.forEach { json ->
            val input = Json.decodeFromString<ScoringInputDto>(json).toDomain()
            assertEquals(0, input.breakdown().single { it.label == "Greatest Quester" }.value, json)
        }
    }

    @Test
    fun `a non-zero questPoints count is written and read back for every scenario that gained it`() {
        questPointsAddedPayloads.forEach { oldJson ->
            // Same payload with 5 quest points added - hand-built, not encoder output.
            val json = oldJson.removeSuffix("}") + ""","questPoints":5}"""
            val input = Json.decodeFromString<ScoringInputDto>(json).toDomain()

            assertEquals(5, input.breakdown().single { it.label == "Greatest Quester" }.value, json)
            val reEncoded = Json.encodeToString(input.toDto())
            // Declared after unusedFactionTokens (0 here, so omitted), so it is the final key.
            assertTrue(reEncoded.endsWith(""""questPoints":5}"""), reEncoded)
            assertEquals(input, Json.decodeFromString<ScoringInputDto>(reEncoded).toDomain())
        }
    }

    @Test
    fun `Volkare's Return with tokens and quest points writes both keys last, in declaration order`() {
        val input = VolkaresReturnScoringInput(
            fame = 27,
            standardAchievements = achievements,
            cityConquered = true,
            volkareDefeated = false,
            combatLevel = CombatLevel.LEGENDARY,
            raceLevel = RaceLevel.THRILLING,
            cardsRemainingInVolkareDeck = 8,
            unusedFactionTokens = 2,
            questPoints = 6,
        )

        val json = Json.encodeToString(input.toDto())

        assertTrue(json.endsWith(""""cardsRemainingInVolkareDeck":8,"unusedFactionTokens":2,"questPoints":6}"""), json)
        assertRoundTrips(input)
    }

    // Issue #393: v1.0.0's "Rounds finished early" field was an unbounded number box, so a saved
    // session can hold a count above the scenario's real Round limit (or a negative one). Expected
    // maximum Fame per scenario, by hand: (Round limit - 1) x 30, with each Solo Round limit read off
    // its docs/rules file's "Length" line - 6 Rounds -> 150, 4 Rounds -> 90, 3 Rounds -> 60.
    private val maxRoundsEarlyFameByType = mapOf(
        "solo_conquest" to 150,
        "solo_blitz" to 90,
        "first_reconnaissance" to 90,
        "hidden_valley" to 90,
        "realm_of_the_dead" to 90,
        "against_the_dragon" to 90,
        "against_the_horsemen" to 90,
        "apocalypse_is_here" to 150,
        "life_and_death" to 150,
        "against_the_apocalypse" to 60,
        "solo_conquest_challenge" to 150,
    )

    // The v1.0.0-shaped payloads above for exactly the scenarios in maxRoundsEarlyFameByType.
    private val roundsEarlyPayloads
        get() = oldShapePayloads.filter { it.substringAfter(""""type":"""").substringBefore('"') in maxRoundsEarlyFameByType }

    @Test
    fun `a saved Rounds-finished-early count above the Round limit still loads, clamped to the highest legal count`() {
        assertEquals(maxRoundsEarlyFameByType.size, roundsEarlyPayloads.size)
        roundsEarlyPayloads.forEach { oldJson ->
            val json = oldJson.replace(""""roundsFinishedEarly":0""", """"roundsFinishedEarly":9""")
            val type = json.substringAfter(""""type":"""").substringBefore('"')

            val input = Json.decodeFromString<ScoringInputDto>(json).toDomain()

            assertEquals(maxRoundsEarlyFameByType.getValue(type), input.breakdown().single { it.label == "Rounds Finished Early" }.value, json)
        }
    }

    @Test
    fun `a saved negative Rounds-finished-early count still loads, clamped to 0`() {
        roundsEarlyPayloads.forEach { oldJson ->
            val json = oldJson.replace(""""roundsFinishedEarly":0""", """"roundsFinishedEarly":-2""")

            val input = Json.decodeFromString<ScoringInputDto>(json).toDomain()

            assertEquals(0, input.breakdown().single { it.label == "Rounds Finished Early" }.value, json)
        }
    }

    /** Round-trips [input] through [ScoringInput.toDto]/[ScoringInputDto.toDomain] and a JSON string, in both directions. */
    private fun assertRoundTrips(input: ScoringInput) {
        val dto = input.toDto()
        assertEquals(input, dto.toDomain())

        val json = Json.encodeToString(dto)
        val decoded = Json.decodeFromString<ScoringInputDto>(json)
        assertEquals(input, decoded.toDomain())
    }
}
