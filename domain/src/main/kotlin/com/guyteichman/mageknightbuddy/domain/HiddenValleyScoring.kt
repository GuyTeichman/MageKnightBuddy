package com.guyteichman.mageknightbuddy.domain

// +20 points for defeating the High Priestess (docs/rules/hidden-valley.md, Scoring > Solo).
private const val HIGH_PRIESTESS_DEFEATED_BONUS = 20

/**
 * Inputs for scoring a solo Hidden Valley session (docs/rules/hidden-valley.md,
 * "Solo" > "Scoring"): Fame, the six Standard Achievements, whether the High Priestess was
 * defeated, Rounds finished early, Dummy deck cards left, and whether "End of the Round" had
 * already been announced.
 */
data class HiddenValleyScoringInput(
    val fame: Int,
    val standardAchievements: StandardAchievements,
    val highPriestessDefeated: Boolean,
    val roundsFinishedEarly: Int,
    val cardsRemainingInDummyDeck: Int,
    val endOfRoundAnnounced: Boolean,
    // Faction tokens still held, unused, at game end - each worth 1 Fame (issue #377; see
    // UNUSED_FACTION_TOKEN_FAME). Defaults to 0 so a session saved before this field existed
    // (and a game played without faction tokens) scores exactly as before.
    val unusedFactionTokens: Int = 0,
    // Quest points for the optional Greatest Quester variant - 1 Fame each (issue #420; see
    // greatestQuesterLine). Defaults to 0 so a session saved before this field existed (and a
    // game played without Quest cards) scores exactly as before.
    val questPoints: Int = 0,
) : ScoringInput {
    // init runs on every construction (including copy()), so a Rounds-finished-early count this
    // scenario's Round limit can't produce fails fast instead of scoring silently wrong (issue #393).
    init {
        requireRoundsFinishedEarly(roundsFinishedEarly, Scenario.HiddenValley)
    }
}

/**
 * Scoring engine for the solo variant of The Hidden Valley (docs/rules/hidden-valley.md,
 * "Solo" > "Scoring" and "Outcome"): Fame plus the Standard Achievements (no Titles in solo
 * play) plus a bonus for defeating the High Priestess and the shared early-finish/Dummy-deck/
 * End-of-Round bonuses.
 */
object HiddenValleyScoring {
    /** Total score for the session: the sum of every line in [breakdown]. */
    fun score(input: HiddenValleyScoringInput): Int =
        // sumOf maps each ScoreLineItem to its value and adds the results together.
        breakdown(input).sumOf { it.value }

    /**
     * Itemized score breakdown, one line per rule in docs/rules/hidden-valley.md's
     * "Solo" > "Scoring" section: Fame, the six Standard Achievements, Greatest Quester, the High-Priestess-
     * defeated bonus, Rounds finished early, Dummy Player deck cards remaining, and the End of
     * Round bonus.
     */
    fun breakdown(input: HiddenValleyScoringInput): List<ScoreLineItem> {
        // if/else as an expression, assigned straight to the val.
        val defeatedBonus = if (input.highPriestessDefeated) HIGH_PRIESTESS_DEFEATED_BONUS else 0
        // `+` concatenates lists here: the shared Fame/Achievements block, this scenario's own
        // bonus line, then the shared Rounds-Finished-Early/Dummy-Deck/End-of-Round trio.
        return standardScoreLines(input.fame, input.unusedFactionTokens, input.standardAchievements) +
            greatestQuesterLine(input.questPoints) +
            listOf(ScoreLineItem("High Priestess Defeated", defeatedBonus)) +
            dummyEndgameLines(input.roundsFinishedEarly, input.cardsRemainingInDummyDeck, input.endOfRoundAnnounced)
    }

    /**
     * Win/Loss check (docs/rules/hidden-valley.md, "Outcome" section): Won iff the High
     * Priestess was defeated; Lost otherwise. A score is always produced either way - the
     * rulebook is explicit that failing still lets you "count your score."
     */
    fun outcome(input: HiddenValleyScoringInput): Outcome =
        if (input.highPriestessDefeated) Outcome.WON else Outcome.LOST
}
