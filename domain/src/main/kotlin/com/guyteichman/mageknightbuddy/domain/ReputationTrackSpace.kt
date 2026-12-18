package com.guyteichman.mageknightbuddy.domain

/**
 * One distinct value printed on the Reputation track (base rulebook p.2 board illustration,
 * Walkthrough p.6; how it is used: base rulebook p.8). The physical track has 15 spaces -
 * X, -5, -3, -2, -1, -1, 0, 0, 0, +1, +1, +2, +2, +3, +5 - and Shield tokens start on the
 * central 0 (the 8th space). Several values repeat, so this enum is the 10 distinct *printed
 * values*, not the 15 spaces: an entry such as [PLUS_1] stands for either space that prints +1.
 *
 * Two different numbers are easy to conflate (see `docs/context-scoring.md`, "Reputation Track
 * Space"): the [modifier] printed on the space, and the token's *position* - how many spaces it
 * sits from the start, which is what a rule means by "Reputation +2" (base rulebook p.19: "+2
 * Reputation, i.e. a bonus of +1"). Each entry covers the positions listed beside it below.
 * Because modifiers never decrease along the track, a position threshold can still be checked
 * from the modifier alone when the threshold lands on the first space of a run - e.g. "position
 * +2 or higher" is exactly "modifier +1 or higher" (see `ForTheCouncilScoring.outcome`).
 *
 * `null` [modifier] marks the single X space at the negative end (position -7): a token there
 * cannot interact at all, and For the Council scores it as -10 instead. The positive end has no
 * X space; it tops out at [PLUS_5] (position +7).
 */
enum class ReputationTrackSpace(val modifier: Int?) {
    NEGATIVE_X(modifier = null), // position -7
    MINUS_5(modifier = -5), // position -6
    MINUS_3(modifier = -3), // position -5
    MINUS_2(modifier = -2), // position -4
    MINUS_1(modifier = -1), // positions -3 and -2
    CENTER(modifier = 0), // positions -1, 0 (the starting space) and +1
    PLUS_1(modifier = 1), // positions +2 and +3
    PLUS_2(modifier = 2), // positions +4 and +5
    PLUS_3(modifier = 3), // position +6
    PLUS_5(modifier = 5), // position +7
}
