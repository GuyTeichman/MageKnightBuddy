package com.guyteichman.mageknightbuddy.domain

// +10 points if the capital city was revealed (docs/rules/first-reconnaissance.md, Scoring > Solo).
private const val CITY_REVEALED_BONUS = 10

/**
 * Inputs for scoring a solo First Reconnaissance session (docs/rules/first-reconnaissance.md,
 * "Scoring" > "Solo"): Fame, the six Standard Achievements, whether the capital city was
 * revealed, Rounds finished early, Dummy deck cards left, and whether "End of the Round" had
 * already been announced.
 */
data class FirstReconnaissanceScoringInput(
    val fame: Int,
    val standardAchievements: StandardAchievements,
    val cityRevealed: Boolean,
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
        requireRoundsFinishedEarly(roundsFinishedEarly, Scenario.FirstReconnaissance)
    }
}

/**
 * Scoring engine for the solo variant of First Reconnaissance
 * (docs/rules/first-reconnaissance.md, "Scoring" > "Solo" and "Outcome"): Fame plus the
 * Standard Achievements (no Titles in solo play) plus a bonus for revealing the capital city
 * and the shared early-finish/Dummy-deck/End-of-Round bonuses.
 */
object FirstReconnaissanceScoring {
    /** Total score for the session: the sum of every line in [breakdown]. */
    fun score(input: FirstReconnaissanceScoringInput): Int =
        // sumOf maps each ScoreLineItem to its value and adds the results; `it` is the
        // implicit lambda parameter for the current item.
        breakdown(input).sumOf { it.value }

    /**
     * Itemized score breakdown, one line per rule in docs/rules/first-reconnaissance.md's
     * "Scoring" > "Solo" section: Fame, the six Standard Achievements, Greatest Quester, the city-revealed bonus,
     * Rounds finished early, Dummy Player deck cards remaining, and the End of Round bonus.
     */
    fun breakdown(input: FirstReconnaissanceScoringInput): List<ScoreLineItem> {
        // if/else as an expression, not a statement - its value is assigned directly to the val.
        val cityRevealedBonus = if (input.cityRevealed) CITY_REVEALED_BONUS else 0
        // `+` concatenates lists here: the shared Fame/Achievements block, this scenario's own
        // bonus line, then the shared Rounds-Finished-Early/Dummy-Deck/End-of-Round trio.
        return standardScoreLines(input.fame, input.unusedFactionTokens, input.standardAchievements) +
            greatestQuesterLine(input.questPoints) +
            listOf(ScoreLineItem("City Revealed", cityRevealedBonus)) +
            dummyEndgameLines(input.roundsFinishedEarly, input.cardsRemainingInDummyDeck, input.endOfRoundAnnounced)
    }

    /**
     * Win/Loss check (docs/rules/first-reconnaissance.md, "Outcome" section): Won iff the
     * capital city was revealed by the end of the game; Lost otherwise. A score is always
     * produced either way (see [score]).
     */
    fun outcome(input: FirstReconnaissanceScoringInput): Outcome =
        if (input.cityRevealed) Outcome.WON else Outcome.LOST
}
