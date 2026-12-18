package com.guyteichman.mageknightbuddy.domain

import kotlin.test.Test
import kotlin.test.assertEquals

// Expected values below are derived by hand from the physical track (base rulebook p.2,
// Walkthrough p.6), as recorded in docs/context-scoring.md's "Reputation Track Space" entry:
// 15 spaces X, -5, -3, -2, -1, -1, 0, [0], 0, +1, +1, +2, +2, +3, +5, start = the bracketed
// central 0. "Reputation +N" counts spaces from that start (base rulebook p.19: "+2 Reputation,
// i.e. a bonus of +1"), so the solo win condition "Reputation +2 or higher" (Apocalypse Dragon
// rulebook p.25) is met from the first +1 space onward.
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
    fun `a +1 space is Reputation +2 or +3 and so already wins, scoring a +1 bonus`() {
        // Positions +2 and +3 both print +1 - either way the token is at least 2 spaces past
        // the start, which is exactly the threshold.
        val input = ForTheCouncilScoringInput(
            questPoints = 5,
            reputationTrackSpace = ReputationTrackSpace.PLUS_1,
        )

        assertEquals(6, ForTheCouncilScoring.score(input))
        assertEquals(Outcome.WON, ForTheCouncilScoring.outcome(input))
    }

    @Test
    fun `a 0 space is at most Reputation +1, so it loses and adds nothing`() {
        // The three 0 spaces are Reputation -1, 0 (the start) and +1 - all short of +2.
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
