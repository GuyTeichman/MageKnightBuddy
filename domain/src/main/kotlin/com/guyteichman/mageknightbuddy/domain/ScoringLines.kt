package com.guyteichman.mageknightbuddy.domain

/**
 * Fame awarded per Round finished before the scenario's Round limit (docs/rules/solo-conquest.md
 * and every other Dummy-Player-driven scenario's "Scoring" section: "+30 points for each Round
 * finished before the Round limit").
 */
const val ROUNDS_EARLY_FAME = 30

/**
 * Fame awarded if "End of the Round" had not yet been announced in the player's final Round
 * (same scenarios' "Scoring" section: "+5 points if 'End of the Round' was not yet announced").
 */
const val END_OF_ROUND_BONUS = 5

/**
 * Fame per faction token still held, unused, at game end (issue #377): "Any unused faction tokens
 * remaining at the end of the game are worth 1 Fame in final scoring" - Expansion Rule Books p.21
 * (Shades of Tezla) and Apocalypse Dragon rulebook p.6. See docs/rules/faction-reward-tokens.md.
 */
const val UNUSED_FACTION_TOKEN_FAME = 1

/**
 * The "Fame + six Standard Achievements" block (rulebook p.15) that opens virtually every
 * scenario's score breakdown, in the fixed order the rulebook lists them, with the Fame from
 * [unusedFactionTokens] (see [unusedFactionTokensLine]) right after the Fame line. Pulled out here
 * because most `*Scoring.breakdown()` functions start with this exact same eight lines -
 * see [StandardAchievements] for the formulas each `greatestX()` call runs.
 */
fun standardScoreLines(fame: Int, unusedFactionTokens: Int, achievements: StandardAchievements): List<ScoreLineItem> =
    listOf(
        ScoreLineItem("Fame", fame),
        unusedFactionTokensLine(unusedFactionTokens),
        ScoreLineItem("Greatest Knowledge", achievements.greatestKnowledge()),
        ScoreLineItem("Greatest Leader", achievements.greatestLeader()),
        ScoreLineItem("Greatest Adventurer", achievements.greatestAdventurer()),
        ScoreLineItem("Greatest Loot", achievements.greatestLoot()),
        ScoreLineItem("Greatest Conqueror", achievements.greatestConqueror()),
        ScoreLineItem("Greatest Beating", achievements.greatestBeating()),
    )

/**
 * The "Unused Faction Tokens" line (issue #377): [unusedFactionTokens] x [UNUSED_FACTION_TOKEN_FAME].
 * Its own line rather than folded into Fame so the player can see the tokens were counted. Shared
 * by every scenario with a Fame input - faction tokens can turn up in any of them (Shades of Tezla
 * faction enemies may be mixed into any scenario, and Apocalypse Dragon ziggurats/pyramids award
 * them wherever those tiles are used).
 */
fun unusedFactionTokensLine(unusedFactionTokens: Int): ScoreLineItem =
    ScoreLineItem("Unused Faction Tokens", unusedFactionTokens * UNUSED_FACTION_TOKEN_FAME)

/**
 * The "Greatest Quester" line: 1 Fame per quest point (the Apocalypse Dragon's optional Greatest
 * Quester variant, rulebook p.43; no Title in solo play). Quest cards can be added to any scenario
 * (rulebook p.12), so every scenario with a Fame-based score carries this line right after the six
 * Standard Achievements - 0 when the game had no Quest cards (issue #420).
 */
fun greatestQuesterLine(questPoints: Int): ScoreLineItem =
    ScoreLineItem("Greatest Quester", questPoints)

/**
 * The trailing "Rounds Finished Early / Dummy Player's Deck / End of Round" trio that closes
 * most Dummy-Player-driven scenarios' score breakdown (see docs/rules/dummy-player.md for what
 * these three inputs mean: Rounds finished early, cards left in the Dummy Player's deck, and
 * whether "End of the Round" was already announced in the final Round).
 */
fun dummyEndgameLines(
    roundsFinishedEarly: Int,
    cardsRemainingInDummyDeck: Int,
    endOfRoundAnnounced: Boolean,
): List<ScoreLineItem> {
    // +5 only if "End of the Round" had not yet been announced in the final Round.
    val endOfRoundBonus = if (!endOfRoundAnnounced) END_OF_ROUND_BONUS else 0
    return listOf(
        ScoreLineItem("Rounds Finished Early", roundsFinishedEarly * ROUNDS_EARLY_FAME),
        ScoreLineItem("Dummy Player's Deck", cardsRemainingInDummyDeck),
        ScoreLineItem("End of Round", endOfRoundBonus),
    )
}
