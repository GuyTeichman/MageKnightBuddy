package com.guyteichman.mageknightbuddy.domain

// Solo Blitz has a single core city tile, level 6 (docs/rules/solo-blitz.md, Setup), so
// conquering it is also "all cities" for the +15 bonus and the win.
const val TOTAL_CITIES_IN_SOLO_BLITZ = 1

// Solo Blitz lasts 4 Rounds (2 Days, 2 Nights). The earliest the game can end is during Round 1,
// which is 3 Rounds before the limit, so "Rounds finished early" can only ever be 0-3. Not
// private: the app layer's wizard page needs the same range for its NumberPillPicker, so this is
// the one source of truth for it (same pattern as BRAEVALAR_FINAL_SPACE_MOVE_COST_RANGE).
private const val SOLO_BLITZ_ROUND_LIMIT = 4
val SOLO_BLITZ_ROUNDS_FINISHED_EARLY_RANGE = 0 until SOLO_BLITZ_ROUND_LIMIT

/**
 * Everything the player enters at the end of a Solo Blitz session (docs/rules/solo-blitz.md,
 * Apocalypse Dragon rulebook p.24). Same fields as [SoloConquestScoringInput] - Solo Blitz scores
 * exactly like Solo Conquest, only with 1 city and a 4-Round limit - but its own type, so a saved
 * session knows which scenario's city count to score against. The two bounded fields are checked
 * on construction, since values outside them can't happen in a real Solo Blitz game.
 */
data class SoloBlitzScoringInput(
    override val fame: Int,
    override val standardAchievements: StandardAchievements,
    override val citiesConquered: Int,
    override val roundsFinishedEarly: Int,
    override val cardsRemainingInDummyDeck: Int,
    override val endOfRoundAnnounced: Boolean,
    override val questPoints: Int,
    // Faction tokens still held, unused, at game end - 1 Fame each (issue #377). Defaults to 0,
    // like every other Fame-bearing scenario's input.
    override val unusedFactionTokens: Int = 0,
) : ScoringInput, ConquestScoringTallies {
    // init runs on every construction (including copy()), so an impossible tally fails fast at
    // the point it was created instead of producing a silently-wrong score.
    init {
        require(citiesConquered in 0..TOTAL_CITIES_IN_SOLO_BLITZ) {
            "citiesConquered must be between 0 and $TOTAL_CITIES_IN_SOLO_BLITZ, was $citiesConquered"
        }
        require(roundsFinishedEarly in SOLO_BLITZ_ROUNDS_FINISHED_EARLY_RANGE) {
            "roundsFinishedEarly must be in $SOLO_BLITZ_ROUNDS_FINISHED_EARLY_RANGE, was $roundsFinishedEarly"
        }
    }
}

/**
 * Scoring engine for Solo Blitz (docs/rules/solo-blitz.md, "Scoring" and "Outcome"): Fame +
 * unused faction tokens + Standard Achievements (no Titles) + Greatest Quester + 10 per city + 15 for all cities + 30 per
 * Round finished early + 1 per unflipped Dummy deck card + 5 if End of the Round wasn't announced.
 * Delegates to the Conquest-family helpers shared with [SoloConquestScoring], with one city.
 */
object SoloBlitzScoring {
    /** Total score for the session: the sum of every line in [breakdown]. */
    fun score(input: SoloBlitzScoringInput): Int = breakdown(input).sumOf { it.value }

    /** Itemized score breakdown - the same lines as Solo Conquest's, scored against the one city. */
    fun breakdown(input: SoloBlitzScoringInput): List<ScoreLineItem> =
        conquestBreakdown(input, TOTAL_CITIES_IN_SOLO_BLITZ)

    /** Won iff the city was conquered; Lost otherwise. A score is produced either way. */
    fun outcome(input: SoloBlitzScoringInput): Outcome =
        conquestOutcome(input, TOTAL_CITIES_IN_SOLO_BLITZ)
}
