package com.guyteichman.mageknightbuddy.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TacticRulesTest {

    @Test
    fun `solo always returns EveryRound BOTH, regardless of scenario`() {
        assertEquals(
            TacticRemovalRule.EveryRound(RemovalTarget.BOTH),
            tacticRemovalRule(isVolkare = false, isSolo = true, scenario = Scenario.SoloConquest),
        )
        assertEquals(
            TacticRemovalRule.EveryRound(RemovalTarget.BOTH),
            tacticRemovalRule(isVolkare = false, isSolo = true, scenario = Scenario.LostRelic),
        )
    }

    @Test
    fun `solo Volkare removes only the player's card, never Volkare's own, ignoring scenario`() {
        assertEquals(
            TacticRemovalRule.EveryRound(RemovalTarget.PLAYER_ONLY),
            tacticRemovalRule(isVolkare = true, isSolo = true, scenario = Scenario.VolkaresReturn),
        )
        assertEquals(
            TacticRemovalRule.EveryRound(RemovalTarget.PLAYER_ONLY),
            tacticRemovalRule(isVolkare = true, isSolo = true, scenario = Scenario.VolkaresQuest),
        )
    }

    @Test
    fun `coop Volkare never removes anything`() {
        assertEquals(
            TacticRemovalRule.Never,
            tacticRemovalRule(isVolkare = true, isSolo = false, scenario = Scenario.VolkaresQuest),
        )
    }

    @Test
    fun `coop Solo Conquest removes the player's card every round`() {
        assertEquals(
            TacticRemovalRule.EveryRound(RemovalTarget.PLAYER_ONLY),
            tacticRemovalRule(isVolkare = false, isSolo = false, scenario = Scenario.SoloConquest),
        )
    }

    @Test
    fun `coop scenarios that remove once at the end of the first Day only`() {
        for (scenario in listOf(Scenario.FirstReconnaissance, Scenario.ForTheCouncil, Scenario.AgainstTheApocalypse)) {
            assertEquals(
                TacticRemovalRule.FirstDayOnly(RemovalTarget.PLAYER_ONLY),
                tacticRemovalRule(isVolkare = false, isSolo = false, scenario = scenario),
                "expected FirstDayOnly for $scenario",
            )
        }
    }

    @Test
    fun `coop scenarios that remove across the first two rounds`() {
        for (scenario in listOf(Scenario.AgainstTheHorsemen, Scenario.AgainstTheDragon, Scenario.FracturedLands)) {
            assertEquals(
                TacticRemovalRule.FirstTwoRounds(RemovalTarget.PLAYER_ONLY),
                tacticRemovalRule(isVolkare = false, isSolo = false, scenario = scenario),
                "expected FirstTwoRounds for $scenario",
            )
        }
    }

    @Test
    fun `coop scenarios that never remove anything`() {
        val neverScenarios = listOf(
            Scenario.ApocalypseIsHere,
            Scenario.RealmOfTheDead,
            Scenario.HiddenValley,
            Scenario.LifeAndDeath,
            Scenario.LostRelic,
        )
        for (scenario in neverScenarios) {
            assertEquals(
                TacticRemovalRule.Never,
                tacticRemovalRule(isVolkare = false, isSolo = false, scenario = scenario),
                "expected Never for $scenario",
            )
        }
    }

    @Test
    fun `coop lookup throws for scenarios excluded from the coop Scenario picker`() {
        val excluded = listOf(Scenario.VolkaresReturn, Scenario.VolkaresQuest, Scenario.SoloConquestChallenge, Scenario.SoloBlitz)
        for (scenario in excluded) {
            assertFailsWith<IllegalArgumentException>("expected throw for $scenario") {
                tacticRemovalRule(isVolkare = false, isSolo = false, scenario = scenario)
            }
        }
    }

    @Test
    fun `solo Solo Blitz removes both picks every Round, same as Solo Conquest`() {
        // docs/rules/solo-blitz.md, Tactics (solo rule): "At the end of each Day or Night, remove
        // both used Tactic cards" (Apocalypse Dragon rulebook p.24).
        assertEquals(
            TacticRemovalRule.EveryRound(RemovalTarget.BOTH),
            tacticRemovalRule(isVolkare = false, isSolo = true, scenario = Scenario.SoloBlitz),
        )
    }

    @Test
    fun `tacticRemovalTarget EveryRound fires on every round regardless of startsAtNight`() {
        val rule = TacticRemovalRule.EveryRound(RemovalTarget.BOTH)
        for (round in 1..6) {
            assertEquals(RemovalTarget.BOTH, tacticRemovalTarget(rule, round, startsAtNight = false))
            assertEquals(RemovalTarget.BOTH, tacticRemovalTarget(rule, round, startsAtNight = true))
        }
    }

    @Test
    fun `tacticRemovalTarget FirstDayOnly fires exactly at the first Day round, for both start parities`() {
        val rule = TacticRemovalRule.FirstDayOnly(RemovalTarget.PLAYER_ONLY)

        // startsAtNight = false: round 1 is the first Day.
        assertEquals(RemovalTarget.PLAYER_ONLY, tacticRemovalTarget(rule, round = 1, startsAtNight = false))
        assertEquals(null, tacticRemovalTarget(rule, round = 2, startsAtNight = false))

        // startsAtNight = true: round 1 is a Night, round 2 is the first Day.
        assertEquals(null, tacticRemovalTarget(rule, round = 1, startsAtNight = true))
        assertEquals(RemovalTarget.PLAYER_ONLY, tacticRemovalTarget(rule, round = 2, startsAtNight = true))
        assertEquals(null, tacticRemovalTarget(rule, round = 3, startsAtNight = true))
    }

    @Test
    fun `tacticRemovalTarget FirstTwoRounds fires on rounds 1 and 2 only, for both start parities`() {
        val rule = TacticRemovalRule.FirstTwoRounds(RemovalTarget.PLAYER_ONLY)

        for (startsAtNight in listOf(false, true)) {
            assertEquals(RemovalTarget.PLAYER_ONLY, tacticRemovalTarget(rule, round = 1, startsAtNight))
            assertEquals(RemovalTarget.PLAYER_ONLY, tacticRemovalTarget(rule, round = 2, startsAtNight))
            assertEquals(null, tacticRemovalTarget(rule, round = 3, startsAtNight))
        }
    }

    @Test
    fun `tacticRemovalTarget Never always returns null`() {
        assertEquals(null, tacticRemovalTarget(TacticRemovalRule.Never, round = 1, startsAtNight = false))
        assertEquals(null, tacticRemovalTarget(TacticRemovalRule.Never, round = 4, startsAtNight = true))
    }

    @Test
    fun `coopTacticScenarios is every Scenario except the 4 excluded from the coop picker`() {
        // Independent ground truth (not derived from tacticRemovalRule's own logic, per CLAUDE.md's
        // round-trip-assertion warning): every Scenario entry that has a real coop-branch row in
        // tacticRemovalRule's `when`, hand-listed from that function's table rather than computed
        // the same way coopTacticScenarios itself is computed.
        val expected = listOf(
            Scenario.SoloConquest,
            Scenario.FirstReconnaissance,
            Scenario.ForTheCouncil,
            Scenario.AgainstTheApocalypse,
            Scenario.AgainstTheHorsemen,
            Scenario.AgainstTheDragon,
            Scenario.FracturedLands,
            Scenario.ApocalypseIsHere,
            Scenario.RealmOfTheDead,
            Scenario.HiddenValley,
            Scenario.LifeAndDeath,
            Scenario.LostRelic,
        )

        assertEquals(expected.toSet(), coopTacticScenarios.toSet())
        // Excluded 4 must genuinely be absent, not just "expected happens to be missing them".
        for (excluded in listOf(Scenario.VolkaresReturn, Scenario.VolkaresQuest, Scenario.SoloConquestChallenge, Scenario.SoloBlitz)) {
            assertEquals(false, excluded in coopTacticScenarios, "$excluded should not appear in coopTacticScenarios")
        }
    }

    @Test
    fun `tacticPickOrder is player-first for solo, dummy-first for coop, except Volkare coop is player-first too`() {
        assertEquals(PickOrder.PLAYER_FIRST, tacticPickOrder(isVolkare = false, isSolo = true))
        assertEquals(PickOrder.DUMMY_FIRST, tacticPickOrder(isVolkare = false, isSolo = false))
        assertEquals(PickOrder.PLAYER_FIRST, tacticPickOrder(isVolkare = true, isSolo = true))
        assertEquals(PickOrder.PLAYER_FIRST, tacticPickOrder(isVolkare = true, isSolo = false))
    }

    @Test
    fun `advanceForRound matches manually composing tacticRemovalRule, tacticRemovalTarget, and advanceRound`() {
        // Solo: EveryRound(BOTH) fires every round, so both picks should land in removedDayCards
        // and both picks clear - built by hand here rather than reusing advanceForRound's own
        // composition, so this can't pass merely by echoing a shared bug.
        val state = TacticState(playerPick = 2, dummyPick = 5)

        val next = state.advanceForRound(
            isVolkare = false,
            isSolo = true,
            scenario = Scenario.SoloConquest,
            round = 1,
            startsAtNight = false,
            isDay = true,
        )

        assertEquals(setOf(2, 5), next.removedDayCards)
        assertEquals(emptySet(), next.removedNightCards)
        assertEquals(null, next.playerPick)
        assertEquals(null, next.dummyPick)
    }

    @Test
    fun `advanceForRound with a coop FirstDayOnly scenario removes only the player's pick, and only on the first Day round`() {
        val state = TacticState(playerPick = 3, dummyPick = 1)

        // Round 1 = first Day (startsAtNight = false) for ForTheCouncil (FirstDayOnly): fires.
        val fired = state.advanceForRound(
            isVolkare = false,
            isSolo = false,
            scenario = Scenario.ForTheCouncil,
            round = 1,
            startsAtNight = false,
            isDay = true,
        )
        assertEquals(setOf(3), fired.removedDayCards)
        assertEquals(null, fired.playerPick)
        assertEquals(null, fired.dummyPick)

        // Round 2 is no longer the first Day: doesn't fire, picks still clear either way.
        val notFired = state.advanceForRound(
            isVolkare = false,
            isSolo = false,
            scenario = Scenario.ForTheCouncil,
            round = 2,
            startsAtNight = false,
            isDay = true,
        )
        assertEquals(emptySet(), notFired.removedDayCards)
        assertEquals(null, notFired.playerPick)
        assertEquals(null, notFired.dummyPick)
    }

    @Test
    fun `advanceForRound for solo Volkare removes only the player's pick, keeping Volkare's own available`() {
        val state = TacticState(playerPick = 4, dummyPick = 6)

        val next = state.advanceForRound(
            isVolkare = true,
            isSolo = true,
            // scenario is ignored by the Volkare branch of tacticRemovalRule - passed here as the
            // kind of value a real VolkareSession would actually hold, not a placeholder.
            scenario = Scenario.VolkaresReturn,
            round = 1,
            startsAtNight = false,
            isDay = false,
        )

        assertEquals(setOf(4), next.removedNightCards)
        assertEquals(emptySet(), next.removedDayCards)
        assertEquals(null, next.playerPick)
        assertEquals(null, next.dummyPick)
    }
}
