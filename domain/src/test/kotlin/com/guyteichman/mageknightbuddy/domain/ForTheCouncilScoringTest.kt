package com.guyteichman.mageknightbuddy.domain

import kotlin.test.Test
import kotlin.test.assertEquals

// Expected values below are derived by hand from the physical track (base rulebook p.2,
// Walkthrough p.6), as recorded in docs/context-scoring.md's "Reputation Track Space" entry:
// 15 spaces printing X, -5, -3, -2, -1, -1, 0, 0, 0, +1, +1, +2, +2, +3, +5. The solo win
// condition "Reputation +2 or higher" (Apocalypse Dragon rulebook p.25) is read as the printed
// modifier by owner ruling (docs/rules/for-the-council.md), so only spaces printing +2 or more win.
class ForTheCouncilScoringTest {

    @Test
    fun `score adds the Reputation modifier to Quest Points and outcome is Won at Reputation +2 or higher`() {
        val input = ForTheCouncilScoringInput(
            questPoints = 5,
            reputationTrackSpace = ReputationTrackSpace.PLUS_3,
        )

        assertEquals(8, ForTheCouncilScoring.score(input))
        assertEquals(Outcome.WON, ForTheCouncilScoring.outcome(input))
    }

    @Test
    fun `a +2 space wins, scoring a +2 bonus`() {
        val input = ForTheCouncilScoringInput(
            questPoints = 5,
            reputationTrackSpace = ReputationTrackSpace.PLUS_2,
        )

        assertEquals(7, ForTheCouncilScoring.score(input))
        assertEquals(Outcome.WON, ForTheCouncilScoring.outcome(input))
    }

    @Test
    fun `a +1 space loses, even though it adds a +1 bonus`() {
        val input = ForTheCouncilScoringInput(
            questPoints = 5,
            reputationTrackSpace = ReputationTrackSpace.PLUS_1,
        )

        assertEquals(6, ForTheCouncilScoring.score(input))
        assertEquals(Outcome.LOST, ForTheCouncilScoring.outcome(input))
    }

    @Test
    fun `a 0 space loses and adds nothing`() {
        val input = ForTheCouncilScoringInput(
            questPoints = 5,
            reputationTrackSpace = ReputationTrackSpace.CENTER,
        )

        assertEquals(5, ForTheCouncilScoring.score(input))
        assertEquals(Outcome.LOST, ForTheCouncilScoring.outcome(input))
    }

    @Test
    fun `a negative space subtracts its modifier and loses`() {
        val input = ForTheCouncilScoringInput(
            questPoints = 5,
            reputationTrackSpace = ReputationTrackSpace.MINUS_2,
        )

        assertEquals(3, ForTheCouncilScoring.score(input))
        assertEquals(Outcome.LOST, ForTheCouncilScoring.outcome(input))
    }

    @Test
    fun `a Shield token on the Reputation track's X space costs 10 Quest Points and always loses`() {
        val input = ForTheCouncilScoringInput(
            questPoints = 3,
            reputationTrackSpace = ReputationTrackSpace.NEGATIVE_X,
        )

        assertEquals(-7, ForTheCouncilScoring.score(input))
        assertEquals(Outcome.LOST, ForTheCouncilScoring.outcome(input))
    }
}
