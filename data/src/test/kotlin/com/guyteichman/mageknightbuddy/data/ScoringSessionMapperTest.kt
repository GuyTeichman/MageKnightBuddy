package com.guyteichman.mageknightbuddy.data

import com.guyteichman.mageknightbuddy.domain.ForTheCouncilScoringInput
import com.guyteichman.mageknightbuddy.domain.Knight
import com.guyteichman.mageknightbuddy.domain.LifeAndDeathScoringInput
import com.guyteichman.mageknightbuddy.domain.Outcome
import com.guyteichman.mageknightbuddy.domain.ReputationTrackSpace
import com.guyteichman.mageknightbuddy.domain.Scenario
import com.guyteichman.mageknightbuddy.domain.ScoringSession
import com.guyteichman.mageknightbuddy.domain.SoloConquestScoringInput
import com.guyteichman.mageknightbuddy.domain.StandardAchievements
import com.guyteichman.mageknightbuddy.domain.UnitTally
import com.guyteichman.mageknightbuddy.domain.score
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class ScoringSessionMapperTest {

    @Test
    fun `toEntity then toDomain round-trips every field for a SoloConquestScoringInput session`() {
        val session = ScoringSession(
            scenario = Scenario.SoloConquest,
            knight = Knight.ARYTHEA,
            playerName = "Guy",
            input = SoloConquestScoringInput(
                fame = 72,
                standardAchievements = StandardAchievements(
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
                ),
                citiesConquered = 2,
                roundsFinishedEarly = 1,
                cardsRemainingInDummyDeck = 8,
                endOfRoundAnnounced = false,
                questPoints = 9,
            ),
            score = 216,
            outcome = Outcome.WON,
            playedAt = Instant.parse("2026-07-18T12:34:56Z"),
        )

        val roundTripped = session.toEntity().toDomain()

        assertEquals(session, roundTripped)
    }

    @Test
    fun `toEntity then toDomain round-trips a structurally different ForTheCouncilScoringInput session`() {
        // For the Council has no fame/Standard Achievements at all, unlike the other 4
        // scenarios - this exercises the JSON-column approach's whole reason for existing:
        // one inputJson column has to hold every scenario's differently-shaped input.
        val session = ScoringSession(
            scenario = Scenario.ForTheCouncil,
            knight = Knight.NOROWAS,
            playerName = null,
            input = ForTheCouncilScoringInput(
                questPoints = 12,
                reputationTrackSpace = ReputationTrackSpace.NEGATIVE_X,
            ),
            score = 2,
            outcome = Outcome.LOST,
            playedAt = Instant.parse("2026-07-19T08:00:00Z"),
        )

        val roundTripped = session.toEntity().toDomain()

        assertEquals(session, roundTripped)
    }

    @Test
    fun `a Room row saved before issue 377 loads with 0 unused faction tokens and keeps its stored score`() {
        // A Life and Death row exactly as v1.0.0 wrote it: no unusedFactionTokens key in inputJson.
        // No Room migration is involved - the column is the same JSON string, and the DTO field's
        // default fills the gap on read.
        val oldRow = ScoringSessionEntity(
            id = 7,
            scenario = Scenario.LifeAndDeath.id,
            knight = Knight.GOLDYX.name,
            playerName = null,
            inputJson = """{"type":"life_and_death","fame":40,"standardAchievements":{"spellsInDeck":0,""" +
                """"advancedActionsInDeck":0,"units":[],"shieldsOnAdventureSites":0,"artifacts":0,""" +
                """"crystalsInInventory":0,"shieldsOnConquerSites":0,"woundsInDeck":0},""" +
                """"tezlaSpiritDefeated":true,"darkTezlaDefeated":true,"roundsFinishedEarly":0,""" +
                """"cardsRemainingInDummyDeck":0,"endOfRoundAnnounced":true}""",
            score = 75,
            outcome = Outcome.WON.name,
            playedAtEpochMillis = 0,
        )

        val session = oldRow.toDomain()

        val input = assertIs<LifeAndDeathScoringInput>(session.input)
        assertEquals(0, input.unusedFactionTokens)
        assertEquals(40, input.fame)
        // Hand-derived: 40 Fame + 2 Avatars x 10 + 15 both-Avatars bonus = 75, unchanged by the new field.
        assertEquals(75, session.score)
        assertEquals(75, input.score())
    }
}
