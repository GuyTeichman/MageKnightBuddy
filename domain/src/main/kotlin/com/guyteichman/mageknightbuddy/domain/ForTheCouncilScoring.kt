package com.guyteichman.mageknightbuddy.domain

// Solo win condition: "Reputation +2 or higher" (docs/rules/for-the-council.md, Scoring > Solo).
// That +2 is a position - two spaces past the starting 0 - not a printed modifier (base rulebook
// p.19 equates "+2 Reputation" with "a bonus of +1"). Positions +2 and +3 print +1 and every
// space beyond prints more, while position +1 and below print 0 or less, so "position >= +2" is
// exactly "modifier >= +1" - which is what ReputationTrackSpace can check (see its KDoc).
private const val SOLO_WINNING_MIN_MODIFIER = 1

// A Shield token on the Reputation track's X space scores -10 quest points instead of a
// Reputation modifier - that space has no modifier at all (ReputationTrackSpace.modifier is
// null there; docs/rules/for-the-council.md, Scoring > Solo).
private const val X_SPACE_PENALTY = -10

/**
 * Inputs for scoring a solo For the Council session (docs/rules/for-the-council.md,
 * "Scoring" > "Solo"): quest points, and which [ReputationTrackSpace] your Shield token sits
 * on. The scoring bonus/penalty and the Outcome check are both derived from that one choice -
 * see [ReputationTrackSpace] - so this only needs to record the space itself.
 */
data class ForTheCouncilScoringInput(
    val questPoints: Int,
    val reputationTrackSpace: ReputationTrackSpace,
) : ScoringInput

/**
 * Scoring engine for the solo variant of For the Council (docs/rules/for-the-council.md,
 * "Scoring" > "Solo" and "Outcome"). Unlike the other scenarios here, this one is Quest-driven:
 * there's no base Fame or Standard Achievements, just quest points plus/minus a Reputation
 * bonus or penalty.
 */
object ForTheCouncilScoring {
    /** Total score for the session: the sum of every line in [breakdown]. */
    fun score(input: ForTheCouncilScoringInput): Int =
        // sumOf maps each ScoreLineItem to its value and adds the results together.
        breakdown(input).sumOf { it.value }

    /**
     * Itemized score breakdown for For the Council, per docs/rules/for-the-council.md's
     * "Scoring" > "Solo" section: quest points, then Reputation - the space's modifier as a
     * bonus/penalty, or the fixed X-space penalty for the one space with no modifier.
     */
    fun breakdown(input: ForTheCouncilScoringInput): List<ScoreLineItem> {
        // ?: only substitutes X_SPACE_PENALTY when modifier is null (the X space) - every other
        // space always has a real modifier value, even 0 at the center.
        val reputationBonus = input.reputationTrackSpace.modifier ?: X_SPACE_PENALTY
        return listOf(
            ScoreLineItem("Quest Points", input.questPoints),
            ScoreLineItem("Reputation", reputationBonus),
        )
    }

    /**
     * Win/Loss check (docs/rules/for-the-council.md, "Outcome" section): Won iff your Reputation
     * is +2 or higher - at least two spaces past the starting space, i.e. on a space printing +1
     * or more; Lost otherwise (including on the X space, which has no modifier at all). A score
     * is always produced either way.
     */
    fun outcome(input: ForTheCouncilScoringInput): Outcome =
        if ((input.reputationTrackSpace.modifier ?: Int.MIN_VALUE) >= SOLO_WINNING_MIN_MODIFIER) Outcome.WON else Outcome.LOST
}
