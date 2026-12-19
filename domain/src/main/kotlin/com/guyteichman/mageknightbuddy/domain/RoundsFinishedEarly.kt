package com.guyteichman.mageknightbuddy.domain

/**
 * A [Scenario] whose Solo scoring gives +30 Fame ([ROUNDS_EARLY_FAME]) per Round finished before
 * its Round limit (issue #393). The single source of truth for each scenario's limit: the
 * `*ScoringInput` checks and the Score Calculator's "Rounds finished early" page both read it here
 * instead of assuming Solo Conquest's 6 Rounds. Scenarios without that bonus (For the Council, The
 * Fractured Lands, The Lost Relic, Volkare's Quest/Return) don't implement it.
 */
interface ScoresRoundsFinishedEarly {
    /** How many Rounds the Solo game lasts (its rules doc's "Length"), e.g. 6 for Solo Conquest. */
    val roundLimit: Int

    /**
     * Every legal "Rounds finished early" count: 0 up to one below [roundLimit], since the game can
     * end at the earliest during Round 1. `until` builds a range that excludes its upper end, and
     * this is a getter, so each scenario only has to state [roundLimit].
     */
    val roundsFinishedEarlyRange: IntRange get() = 0 until roundLimit
}

/**
 * Fails with [IllegalArgumentException] if [roundsFinishedEarly] can't happen in [scenario] - called
 * from each `*ScoringInput`'s `init` block so an impossible count never reaches the scoring math.
 */
internal fun requireRoundsFinishedEarly(roundsFinishedEarly: Int, scenario: ScoresRoundsFinishedEarly) {
    // require() throws IllegalArgumentException with the lambda's message when its condition is false.
    require(roundsFinishedEarly in scenario.roundsFinishedEarlyRange) {
        "roundsFinishedEarly must be in ${scenario.roundsFinishedEarlyRange}, was $roundsFinishedEarly"
    }
}
