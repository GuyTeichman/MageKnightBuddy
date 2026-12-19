package com.guyteichman.mageknightbuddy.domain

// The Apocalypse Dragon always has 5 heads - 1 Control head plus 4 others (docs/rules/
// against-the-dragon.md, "Key facts", citing page 10) - so this total is fixed, not
// scenario-configurable.
private const val TOTAL_NON_CONTROL_HEADS = 4

// +5 Fame per Dragon head defeated, excluding the Control head (docs/rules/against-the-dragon.md,
// Scoring > Solo).
private const val FAME_PER_HEAD_DEFEATED = 5

// +15 more Fame on top of the per-head bonus above if every head was defeated.
private const val ALL_HEADS_DEFEATED_BONUS = 15

/**
 * Inputs for scoring a solo Against the Dragon session (docs/rules/against-the-dragon.md,
 * "Solo" > "Scoring"): Fame, the six Standard Achievements, how many Dragon heads fell, Rounds
 * finished early, Dummy deck cards left, and whether "End of the Round" had already been
 * announced. No separate "Dragon defeated" flag - the Control head can't be attacked and
 * auto-defeats once the other 4 heads fall (page 10), so [AgainstTheDragonScoring.outcome]
 * derives Won/Lost straight from [headsDefeated].
 */
data class AgainstTheDragonScoringInput(
    val fame: Int,
    val standardAchievements: StandardAchievements,
    val headsDefeated: Int,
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
    // init runs on every construction (including copy()), so an out-of-range tally can never
    // reach the scoring math below - it fails fast at the point the bad value was created.
    init {
        // Bounded by this scenario's own Round limit (issue #393).
        requireRoundsFinishedEarly(roundsFinishedEarly, Scenario.AgainstTheDragon)
        require(headsDefeated in 0..TOTAL_NON_CONTROL_HEADS) {
            "headsDefeated must be between 0 and $TOTAL_NON_CONTROL_HEADS, was $headsDefeated"
        }
    }
}

/**
 * Scoring engine for the solo variant of Against the Dragon (docs/rules/against-the-dragon.md,
 * "Solo" > "Scoring" and "Outcome"): Fame plus the Standard Achievements (no Titles in solo
 * play) plus bonuses for Dragon heads defeated and the shared early-finish/Dummy-deck/
 * End-of-Round bonuses.
 */
object AgainstTheDragonScoring {
    /** Total score for the session: the sum of every line in [breakdown]. */
    fun score(input: AgainstTheDragonScoringInput): Int =
        // sumOf maps each ScoreLineItem to its value and adds the results together.
        breakdown(input).sumOf { it.value }

    /**
     * Itemized score breakdown, one line per rule in docs/rules/against-the-dragon.md's
     * "Solo" > "Scoring" section: Fame, the six Standard Achievements, Greatest Quester, the per-head-defeated
     * bonus, the all-heads-defeated bonus, Rounds finished early, Dummy Player deck cards
     * remaining, and the End of Round bonus.
     */
    fun breakdown(input: AgainstTheDragonScoringInput): List<ScoreLineItem> {
        // if/else as an expression, assigned straight to the val - no separate ternary in Kotlin.
        val allHeadsBonus = if (input.headsDefeated == TOTAL_NON_CONTROL_HEADS) ALL_HEADS_DEFEATED_BONUS else 0
        // `+` concatenates lists here: the shared Fame/Achievements block, this scenario's own
        // bonus lines, then the shared Rounds-Finished-Early/Dummy-Deck/End-of-Round trio.
        return standardScoreLines(input.fame, input.unusedFactionTokens, input.standardAchievements) +
            greatestQuesterLine(input.questPoints) +
            listOf(
                ScoreLineItem("Heads Defeated", input.headsDefeated * FAME_PER_HEAD_DEFEATED),
                ScoreLineItem("All Heads Defeated", allHeadsBonus),
            ) +
            dummyEndgameLines(input.roundsFinishedEarly, input.cardsRemainingInDummyDeck, input.endOfRoundAnnounced)
    }

    /**
     * Win/Loss check (docs/rules/against-the-dragon.md, "Outcome" section): Won iff the
     * Apocalypse Dragon itself was defeated; Lost otherwise. The Control head can't be attacked
     * and auto-defeats once the other 4 heads do, so defeating the Dragon and defeating all 4
     * non-Control heads are the same event - Won iff [headsDefeated] reached the total. A score
     * is always produced either way (see [score]).
     */
    fun outcome(input: AgainstTheDragonScoringInput): Outcome =
        if (input.headsDefeated == TOTAL_NON_CONTROL_HEADS) Outcome.WON else Outcome.LOST
}
