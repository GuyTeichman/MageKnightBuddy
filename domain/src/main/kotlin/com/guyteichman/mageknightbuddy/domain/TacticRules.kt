package com.guyteichman.mageknightbuddy.domain

/**
 * Decides which [TacticRemovalRule] applies to a Round's Tactic Selection, given the mode
 * (Volkare vs. Standard/Proxy Player), solo vs. coop, and - for coop, non-Volkare only - which
 * [Scenario] is being played. See `docs/context-dummy-player.md`'s "Tactic Selection" entry and
 * ADR-0008 (docs/adr/0008-reuse-scenario-for-tactic-rule-lookup.md) for the rules sweep and the
 * decision to key this off the existing [Scenario] type without adding new entries for it.
 *
 * Solo is a deliberately accepted simplification: every solo scenario removes both picks every
 * Round *except* For the Council, which only removes once (end of the first Day) - this function
 * ignores that one exception and always returns [TacticRemovalRule.EveryRound] with
 * [RemovalTarget.BOTH] for solo, since solo gets no Scenario picker in the UI at all.
 *
 * [scenario] is only read for Standard/Proxy Player coop mode. [Scenario.VolkaresReturn],
 * [Scenario.VolkaresQuest], [Scenario.SoloConquestChallenge], and [Scenario.SoloBlitz] must never
 * reach the coop branch below - the first two are Volkare-only (excluded from the coop Scenario
 * picker entirely, since Volkare's own rule is fixed and doesn't depend on [Scenario]), and the
 * last two have no documented coop variant anywhere in the rulebook (also excluded from the
 * picker; Solo Blitz is solo-only by definition, and its solo rule - both picks removed every
 * Round, docs/rules/solo-blitz.md - is exactly the solo branch's). Each throws here as a
 * defensive "should never happen" guard, not a real UI path.
 */
fun tacticRemovalRule(isVolkare: Boolean, isSolo: Boolean, scenario: Scenario): TacticRemovalRule {
    // Volkare is checked first: its rule is fixed and doesn't follow the general solo/coop split
    // below (its own pick is never removed, even in solo - PLAYER_ONLY, not BOTH). Checking
    // isSolo first here previously short-circuited Volkare solo into the wrong BOTH rule.
    if (isVolkare) return if (isSolo) TacticRemovalRule.EveryRound(RemovalTarget.PLAYER_ONLY) else TacticRemovalRule.Never
    if (isSolo) return TacticRemovalRule.EveryRound(RemovalTarget.BOTH)

    return when (scenario) {
        Scenario.SoloConquest -> TacticRemovalRule.EveryRound(RemovalTarget.PLAYER_ONLY)

        Scenario.FirstReconnaissance,
        Scenario.ForTheCouncil,
        Scenario.AgainstTheApocalypse,
        -> TacticRemovalRule.FirstDayOnly(RemovalTarget.PLAYER_ONLY)

        Scenario.AgainstTheHorsemen,
        Scenario.AgainstTheDragon,
        Scenario.FracturedLands,
        -> TacticRemovalRule.FirstTwoRounds(RemovalTarget.PLAYER_ONLY)

        Scenario.ApocalypseIsHere,
        Scenario.RealmOfTheDead,
        Scenario.HiddenValley,
        Scenario.LifeAndDeath,
        Scenario.LostRelic,
        -> TacticRemovalRule.Never

        Scenario.VolkaresReturn, Scenario.VolkaresQuest, Scenario.SoloConquestChallenge, Scenario.SoloBlitz ->
            throw IllegalArgumentException(
                "$scenario has no coop Tactic-removal rule - it must be excluded from the coop Scenario picker (see ADR-0008)",
            )
    }
}

/**
 * Whether [rule] fires at the end of this specific Round, and if so, which pick(s) it targets -
 * `null` means nothing fires. [round] and [startsAtNight] are the session's own existing fields
 * (see [DummyPlayerSession.isDay]'s sibling `isDayRound` helper) - the "first Day" Round number
 * depends on whether the scenario started at night, so it's derived here rather than assumed to
 * always be Round 1.
 */
fun tacticRemovalTarget(rule: TacticRemovalRule, round: Int, startsAtNight: Boolean): RemovalTarget? {
    val firstDayRound = if (startsAtNight) 2 else 1
    // `when` over a `sealed interface` is exhaustive: the compiler requires every implementing
    // type (TacticRemovalRule.EveryRound/FirstDayOnly/FirstTwoRounds/Never) to have its own
    // branch here, with no `else` needed - if a new removal shape is ever added, this fails to
    // compile until it's handled here too.
    return when (rule) {
        is TacticRemovalRule.EveryRound -> rule.target
        is TacticRemovalRule.FirstDayOnly -> if (round == firstDayRound) rule.target else null
        is TacticRemovalRule.FirstTwoRounds -> if (round <= 2) rule.target else null
        TacticRemovalRule.Never -> null
    }
}

/**
 * Every [Scenario] that has a real coop Tactic-removal rule - i.e. every entry [tacticRemovalRule]
 * doesn't throw for in its coop branch. The setup screen's coop Scenario picker (issue #220)
 * builds its option list from this rather than hand-listing an exclusion set, so the two can never
 * drift apart: if a new [Scenario] is ever added, [tacticRemovalRule]'s exhaustive `when` forces a
 * decision for it there, and this list picks that decision up automatically instead of needing a
 * second, easy-to-forget edit at the UI call site.
 */
val coopTacticScenarios: List<Scenario> = Scenario.entries.filter { scenario ->
    runCatching { tacticRemovalRule(isVolkare = false, isSolo = false, scenario = scenario) }.isSuccess
}

/** Who drafts a Tactic card first this Round. */
enum class PickOrder { PLAYER_FIRST, DUMMY_FIRST }

/**
 * The real player always picks first in Solo (every mode) and in Volkare's coop mode - the one
 * exception among every coop scenario this app models, where every other coop scenario has the
 * Dummy Player/Proxy Player pick first instead. See `docs/context-dummy-player.md`'s "Tactic
 * Selection" entry.
 */
fun tacticPickOrder(isVolkare: Boolean, isSolo: Boolean): PickOrder =
    if (isVolkare || isSolo) PickOrder.PLAYER_FIRST else PickOrder.DUMMY_FIRST

/**
 * One-call version of this Round's whole Tactic-removal decision - all three sessions'
 * `endRound` used to repeat the same inline composition of [tacticRemovalRule] (which rule
 * applies, from [isVolkare]/[isSolo]/[scenario]), [tacticRemovalTarget] (whether that rule
 * actually fires this [round], given [startsAtNight]), and [TacticState.advanceRound] (applying
 * the result to the active [isDay] pile). This extension collapses that into one call so each
 * `endRound` no longer has to spell out the two-function lookup itself.
 *
 * Deliberately kept here in TacticRules.kt rather than as a method on [TacticState] itself:
 * [TacticState]'s own doc comment says it's kept "dumb" about Scenario/solo-coop on purpose, and
 * this extension is exactly the scenario-aware glue that would break that if it lived there
 * instead - the callers just don't see the lookup at their call site any more.
 */
fun TacticState.advanceForRound(
    isVolkare: Boolean,
    isSolo: Boolean,
    scenario: Scenario,
    round: Int,
    startsAtNight: Boolean,
    isDay: Boolean,
): TacticState = advanceRound(
    remove = tacticRemovalTarget(
        rule = tacticRemovalRule(isVolkare = isVolkare, isSolo = isSolo, scenario = scenario),
        round = round,
        startsAtNight = startsAtNight,
    ),
    isDay = isDay,
)
