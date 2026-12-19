package com.guyteichman.mageknightbuddy.domain

// Solo setup places exactly 2 Graveyards (docs/rules/realm-of-the-dead.md, Solo setup: "exactly
// 2 should contain a Magical Glade") - both must be sealed for the win/all-sealed bonuses.
private const val SOLO_GRAVEYARDS_TOTAL = 2

// +5 points per Graveyard sealed (docs/rules/realm-of-the-dead.md, Scoring > Solo).
private const val GRAVEYARD_SEALED_BONUS = 5

// +10 points for defeating the Necromancer (docs/rules/realm-of-the-dead.md, Scoring > Solo).
private const val NECROMANCER_DEFEATED_BONUS = 10

// +10 extra points if *both* Graveyards were sealed and the Necromancer was defeated
// (docs/rules/realm-of-the-dead.md, Scoring > Solo).
private const val BOTH_ACHIEVED_BONUS = 10

/**
 * Inputs for scoring a solo Realm of the Dead session (docs/rules/realm-of-the-dead.md,
 * "Solo" > "Scoring"): Fame, the six Standard Achievements, how many Graveyards were sealed,
 * whether the Necromancer was defeated, Rounds finished early, Dummy deck cards left, and
 * whether "End of the Round" had already been announced.
 */
data class RealmOfTheDeadScoringInput(
    val fame: Int,
    val standardAchievements: StandardAchievements,
    val graveyardsSealed: Int,
    val necromancerDefeated: Boolean,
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
        requireRoundsFinishedEarly(roundsFinishedEarly, Scenario.RealmOfTheDead)
        require(graveyardsSealed in 0..SOLO_GRAVEYARDS_TOTAL) {
            "graveyardsSealed must be between 0 and $SOLO_GRAVEYARDS_TOTAL, was $graveyardsSealed"
        }
    }

    /**
     * Whether both Graveyards were sealed. A custom getter (not a stored field): this recomputes
     * from graveyardsSealed every time it's read, rather than being set once. Keeps "both
     * Graveyards sealed" as a single derived fact instead of repeating the == SOLO_GRAVEYARDS_TOTAL
     * check at each call site.
     */
    val allGraveyardsSealed: Boolean get() = graveyardsSealed == SOLO_GRAVEYARDS_TOTAL
}

/**
 * Scoring engine for the solo variant of The Realm of the Dead (docs/rules/realm-of-the-dead.md,
 * "Solo" > "Scoring" and "Outcome"): Fame plus the Standard Achievements (no Titles in solo
 * play) plus bonuses for sealing Graveyards and defeating the Necromancer, on top of the
 * shared early-finish/Dummy-deck/End-of-Round bonuses.
 */
object RealmOfTheDeadScoring {
    /** Total score for the session: the sum of every line in [breakdown]. */
    fun score(input: RealmOfTheDeadScoringInput): Int =
        // sumOf maps each ScoreLineItem to its value and adds the results together.
        breakdown(input).sumOf { it.value }

    /**
     * Itemized score breakdown, one line per rule in docs/rules/realm-of-the-dead.md's
     * "Solo" > "Scoring" section: Fame, the six Standard Achievements, Greatest Quester, Graveyards sealed,
     * Necromancer defeated, the "both achieved" bonus, Rounds finished early, Dummy Player
     * deck cards remaining, and the End of Round bonus.
     */
    fun breakdown(input: RealmOfTheDeadScoringInput): List<ScoreLineItem> {
        // if/else as an expression, assigned straight to the val.
        val necromancerBonus = if (input.necromancerDefeated) NECROMANCER_DEFEATED_BONUS else 0
        // Both conditions (all Graveyards sealed AND Necromancer defeated) must hold for the
        // combined bonus - this is on top of, not instead of, the two bonuses above.
        val bothBonus = if (input.allGraveyardsSealed && input.necromancerDefeated) BOTH_ACHIEVED_BONUS else 0
        // `+` concatenates lists here: the shared Fame/Achievements block, this scenario's own
        // bonus lines, then the shared Rounds-Finished-Early/Dummy-Deck/End-of-Round trio.
        return standardScoreLines(input.fame, input.unusedFactionTokens, input.standardAchievements) +
            greatestQuesterLine(input.questPoints) +
            listOf(
                ScoreLineItem("Graveyards Sealed", input.graveyardsSealed * GRAVEYARD_SEALED_BONUS),
                ScoreLineItem("Necromancer Defeated", necromancerBonus),
                ScoreLineItem("Both Achieved", bothBonus),
            ) +
            dummyEndgameLines(input.roundsFinishedEarly, input.cardsRemainingInDummyDeck, input.endOfRoundAnnounced)
    }

    /**
     * Win/Loss check (docs/rules/realm-of-the-dead.md, "Outcome" section): Won iff every
     * placed Graveyard was sealed *and* the Necromancer was defeated; Lost otherwise. A score
     * is always produced either way - the rulebook is explicit that failing still lets you
     * "count your score."
     */
    fun outcome(input: RealmOfTheDeadScoringInput): Outcome =
        if (input.allGraveyardsSealed && input.necromancerDefeated) Outcome.WON else Outcome.LOST
}
