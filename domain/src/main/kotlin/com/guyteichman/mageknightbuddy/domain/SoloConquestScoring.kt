package com.guyteichman.mageknightbuddy.domain

// Solo Conquest always reveals exactly 2 core city tiles (docs/rules/solo-conquest.md, Setup):
// the first is level 5, the second level 8. Both must fall for the "all cities" bonus/win.
private const val TOTAL_CITIES_IN_SOLO_CONQUEST = 2

/**
 * The raw end-of-game tallies every "Conquest family" solo scenario scores from - Solo Conquest
 * (docs/rules/solo-conquest.md) and its shorter sibling Solo Blitz (docs/rules/solo-blitz.md),
 * whose Scoring sections are the same list of bonuses and differ only in how many cities there
 * are and the Round limit. Lets both scenarios share [conquestBreakdown]/[conquestOutcome]
 * instead of each copying the same scoring code; each scenario still keeps its own
 * `*ScoringInput` data class (and so its own persisted/dispatched type).
 */
interface ConquestScoringTallies {
    /** Fame on the player's Fame track at game end. */
    val fame: Int

    /** The tallies behind the six Standard Achievements (see [StandardAchievements]). */
    val standardAchievements: StandardAchievements

    /** Cities conquered during the game; scored +10 each, and all of them means the win. */
    val citiesConquered: Int

    /** Rounds finished before the scenario's Round limit, [ROUNDS_EARLY_FAME] each. */
    val roundsFinishedEarly: Int

    /** Cards left in the Dummy Player's deck at game end, 1 point each. */
    val cardsRemainingInDummyDeck: Int

    /**
     * Whether "End of the Round" was already announced in the final Round (if not,
     * +[END_OF_ROUND_BONUS]).
     */
    val endOfRoundAnnounced: Boolean

    /** Quest points, scored as-is on the Greatest Quester line. */
    val questPoints: Int

    /** Unused faction tokens held at game end, 1 Fame each (issue #377); 0 if none/not in play. */
    val unusedFactionTokens: Int
}

/**
 * Shared Conquest-family breakdown: Fame, Unused Faction Tokens, and the six Standard Achievements (summed directly, no
 * Titles - solo play has nobody to compare against), Greatest Quester, +10 per city conquered,
 * +15 if all [totalCities] fell, then the Rounds-early/Dummy-deck/End-of-Round trio.
 */
internal fun conquestBreakdown(input: ConquestScoringTallies, totalCities: Int): List<ScoreLineItem> {
    // if/else used as an expression (Kotlin has no separate ternary operator) - the result
    // is assigned straight to the val. +15 for conquering *all* cities (rule: "All Cities Conquered").
    val allCitiesBonus = if (input.citiesConquered == totalCities) 15 else 0
    // `+` concatenates lists here: the shared Fame/Faction-Tokens/Achievements block, this
    // family's own bonus lines, then the shared Rounds-Finished-Early/Dummy-Deck/End-of-Round trio.
    return standardScoreLines(input.fame, input.unusedFactionTokens, input.standardAchievements) +
        listOf(
            ScoreLineItem("Greatest Quester", input.questPoints),
            ScoreLineItem("Cities Conquered", input.citiesConquered * 10),
            ScoreLineItem("All Cities Conquered", allCitiesBonus),
        ) +
        dummyEndgameLines(input.roundsFinishedEarly, input.cardsRemainingInDummyDeck, input.endOfRoundAnnounced)
}

/** Shared Conquest-family Win/Loss check: Won iff all [totalCities] were conquered; Lost otherwise. */
internal fun conquestOutcome(input: ConquestScoringTallies, totalCities: Int): Outcome =
    if (input.citiesConquered == totalCities) Outcome.WON else Outcome.LOST

/**
 * Everything the player enters at the end of a Solo Conquest session, matching the inputs
 * docs/rules/solo-conquest.md's Scoring section needs: base Fame, the six Standard Achievements,
 * how many cities fell, how many Rounds were finished early, Dummy deck cards left, whether
 * "End of the Round" was already announced, and quest points (Greatest Quester).
 */
data class SoloConquestScoringInput(
    // `override val` in the constructor both declares each property and satisfies the matching
    // ConquestScoringTallies member in one step.
    override val fame: Int,
    override val standardAchievements: StandardAchievements,
    override val citiesConquered: Int,
    override val roundsFinishedEarly: Int,
    override val cardsRemainingInDummyDeck: Int,
    override val endOfRoundAnnounced: Boolean,
    override val questPoints: Int,
    // Faction tokens still held, unused, at game end - each worth 1 Fame (issue #377; see
    // UNUSED_FACTION_TOKEN_FAME). Defaults to 0 so a session saved before this field existed
    // (and a game played without faction tokens) scores exactly as before.
    override val unusedFactionTokens: Int = 0,
) : ScoringInput, ConquestScoringTallies {
    // init runs on every construction (including copy()), so a Rounds-finished-early count this
    // scenario's Round limit can't produce fails fast instead of scoring silently wrong (issue #393).
    init {
        requireRoundsFinishedEarly(roundsFinishedEarly, Scenario.SoloConquest)
    }
}

/**
 * One row of a score breakdown, e.g. ("Fame", 12) - the display-friendly unit every scenario's
 * `breakdown()` function returns. Shared across all scenario scoring objects in this package.
 */
data class ScoreLineItem(val label: String, val value: Int)

/**
 * Scoring engine for the Solo Conquest scenario (docs/rules/solo-conquest.md, "Scoring" and
 * "Outcome" sections): Fame plus the Standard Achievements (summed directly, no Titles - solo
 * play has nobody to compare against) plus this scenario's own bonuses for conquering cities,
 * finishing Rounds early, and so on.
 */
object SoloConquestScoring {
    /** Total score for the session: the sum of every line in [breakdown]. */
    fun score(input: SoloConquestScoringInput): Int =
        // sumOf is a stdlib helper that maps each element with the lambda and adds up the
        // results in one step; `it` is the implicit name for each ScoreLineItem here.
        breakdown(input).sumOf { it.value }

    /**
     * Itemized score breakdown for Solo Conquest, one line per rule in
     * docs/rules/solo-conquest.md's "Scoring" section: Fame, the six Standard Achievements,
     * Greatest Quester, and the scenario-specific bonuses (cities conquered, all-cities bonus,
     * Rounds finished early, Dummy Player deck cards remaining, End of Round bonus).
     */
    fun breakdown(input: SoloConquestScoringInput): List<ScoreLineItem> =
        conquestBreakdown(input, TOTAL_CITIES_IN_SOLO_CONQUEST)

    /**
     * Win/Loss check (docs/rules/solo-conquest.md, "Outcome" section): Won iff both cities were
     * conquered; Lost otherwise. A score is always produced either way (see [score]).
     */
    fun outcome(input: SoloConquestScoringInput): Outcome =
        conquestOutcome(input, TOTAL_CITIES_IN_SOLO_CONQUEST)
}
