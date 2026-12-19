package com.guyteichman.mageknightbuddy.domain

// Same city count as base Solo Conquest (docs/rules/solo-conquest-challenge.md says this
// scenario "uses all the same rules as the base game's Solo Conquest ... except where
// indicated"; the city count isn't one of the exceptions).
private const val TOTAL_CITIES_IN_SOLO_CONQUEST_CHALLENGE = 2

// Mage Knight has exactly 4 card colors (see CardColor: RED, GREEN, BLUE, WHITE), so "distinct
// colors" tallies (crystals held, Advanced Actions in deck) can never exceed 4.
private const val TOTAL_CARD_COLORS = 4

/**
 * Normal Move cost at Night ranges 2-5 across all terrain types with a defined cost (more than
 * 4 terrain types exist, but their Night Move costs all fall within this range) - docs/rules/
 * solo-conquest-challenge.md's examples are Mountains = 5, Lakes = 2. Not private: the app layer's
 * wizard page needs the same range for its NumberPillPicker, so this is the one source of truth
 * for it rather than a second, easy-to-drift hardcoded `2..5` in the UI.
 */
val BRAEVALAR_FINAL_SPACE_MOVE_COST_RANGE = 2..5

// The Wound/Shield/Unit-level thresholds each Knight's additional objective checks against
// (docs/rules/solo-conquest-challenge.md, "Outcome" section). Named per-Knight so the
// `outcome()` when-block below reads like the rulebook table it mirrors.
private const val ARYTHEA_WOUND_CARD_THRESHOLD = 10
private const val GOLDYX_SPELL_THRESHOLD = 4
private const val GOLDYX_CRYSTAL_COLOR_THRESHOLD = 4
private const val NOROWAS_UNIT_LEVEL_THRESHOLD = 10
private const val TOVAK_SHIELD_THRESHOLD = 4
private const val WOLFHAWK_SHIELD_THRESHOLD = 4
private const val KRANG_DISTINCT_FAME_VALUE_THRESHOLD = 4
private const val BRAEVALAR_ADVANCED_ACTION_COLOR_THRESHOLD = 4
private const val CORAL_ARTIFACT_THRESHOLD = 3
private const val CORAL_CRYSTAL_THRESHOLD = 4

/**
 * Everything the player enters at the end of a Solo Conquest Challenge session
 * (docs/rules/solo-conquest-challenge.md): the same raw tallies base Solo Conquest needs
 * (see [SoloConquestScoringInput]) plus [knight], since the Challenge variant's Achievements
 * Scoring overrides and additional victory objective both depend on which Knight is played
 * (see `CONTEXT.md`'s **Knight** entry). The Knight-specific fields below (wound cards on
 * Units, crystal color diversity, Puppet Master tokens, Braevalar's deck/terrain checks) only
 * matter for the one Knight each is named after; they default to a neutral 0/false so tests
 * and callers for other Knights can ignore them.
 */
data class SoloConquestChallengeScoringInput(
    val knight: Knight,
    val fame: Int,
    val standardAchievements: StandardAchievements,
    val citiesConquered: Int,
    val roundsFinishedEarly: Int,
    val cardsRemainingInDummyDeck: Int,
    val endOfRoundAnnounced: Boolean,
    val questPoints: Int,
    // Arythea: Wound cards attached to Units, on top of standardAchievements.woundsInDeck -
    // her objective counts wounds "in your deck and on your Units" together.
    val woundCardsOnUnits: Int = 0,
    // Goldyx: how many distinct crystal colors (0-4) have at least one crystal in Inventory.
    val distinctCrystalColorsInInventory: Int = 0,
    // Krang: highest Fame value among Enemy tokens held from the Puppet Master Skill.
    val puppetMasterHighestFameValue: Int = 0,
    // Krang: how many distinct Fame values are represented among those held tokens.
    val puppetMasterDistinctFameValues: Int = 0,
    // Braevalar: whether every Basic Action card is still in the deck (none thrown away).
    val allBasicActionsInDeck: Boolean = false,
    // Braevalar: how many distinct colors (0-4) have at least one Advanced Action in deck.
    val distinctAdvancedActionColorsInDeck: Int = 0,
    // Braevalar: normal Move cost at Night of the space the game ended on (Mountains = 5,
    // Lakes = 2) - scored directly as bonus Fame. Defaults to the range's minimum (a real, legal
    // value) rather than 0 - unlike this class's other Knight-specific fields, 0 isn't itself a
    // valid move cost, so it can't double as the "not this Knight" sentinel the other fields'
    // 0 defaults do.
    val finalSpaceMoveCostAtNight: Int = BRAEVALAR_FINAL_SPACE_MOVE_COST_RANGE.first,
    // Faction tokens still held, unused, at game end - each worth 1 Fame (issue #377; see
    // UNUSED_FACTION_TOKEN_FAME). Defaults to 0 so a session saved before this field existed
    // (and a game played without faction tokens) scores exactly as before.
    val unusedFactionTokens: Int = 0,
) : ScoringInput {
    // init runs on every construction (including copy()), so an out-of-range tally can never
    // reach the scoring math below - it fails fast at the point the bad value was created.
    init {
        // Bounded by this scenario's own Round limit (issue #393).
        requireRoundsFinishedEarly(roundsFinishedEarly, Scenario.SoloConquestChallenge)
        require(citiesConquered in 0..TOTAL_CITIES_IN_SOLO_CONQUEST_CHALLENGE) {
            "citiesConquered must be between 0 and $TOTAL_CITIES_IN_SOLO_CONQUEST_CHALLENGE, was $citiesConquered"
        }
        require(distinctCrystalColorsInInventory in 0..TOTAL_CARD_COLORS) {
            "distinctCrystalColorsInInventory must be between 0 and $TOTAL_CARD_COLORS, " +
                "was $distinctCrystalColorsInInventory"
        }
        require(distinctAdvancedActionColorsInDeck in 0..TOTAL_CARD_COLORS) {
            "distinctAdvancedActionColorsInDeck must be between 0 and $TOTAL_CARD_COLORS, " +
                "was $distinctAdvancedActionColorsInDeck"
        }
        require(finalSpaceMoveCostAtNight in BRAEVALAR_FINAL_SPACE_MOVE_COST_RANGE) {
            "finalSpaceMoveCostAtNight must be in $BRAEVALAR_FINAL_SPACE_MOVE_COST_RANGE, " +
                "was $finalSpaceMoveCostAtNight"
        }
    }
}

/**
 * Scoring engine for the Solo Conquest Challenge scenario (docs/rules/solo-conquest-challenge.md):
 * the Apocalypse Dragon expansion's knight-specific variant of Solo Conquest. Scoring follows
 * base Solo Conquest (Fame + Standard Achievements, no Titles, + the Solo Conquest scenario
 * bonuses - see [SoloConquestScoring]) except each Knight overrides specific Achievements
 * Scoring formulas, and Outcome adds a per-Knight objective on top of conquering both cities.
 */
object SoloConquestChallengeScoring {
    /** Total score for the session: the sum of every line in [breakdown]. */
    fun score(input: SoloConquestChallengeScoringInput): Int =
        breakdown(input).sumOf { it.value }

    /**
     * Itemized score breakdown, per docs/rules/solo-conquest-challenge.md's "Scoring" section:
     * Fame, then the six Standard Achievements (with this Knight's formula overrides applied),
     * then any Knight-specific bonus line (Braevalar's Final Space Move Cost, Krang's Puppet
     * Master), then Greatest Quester and the shared Solo Conquest scenario bonuses. Every Knight
     * keeps all six Standard Achievements - the rulebook says to "score as normal except where
     * indicated", and Krang's and Braevalar's extra bullets are additions, not replacements.
     */
    fun breakdown(input: SoloConquestChallengeScoringInput): List<ScoreLineItem> {
        val allCitiesBonus =
            if (input.citiesConquered == TOTAL_CITIES_IN_SOLO_CONQUEST_CHALLENGE) 15 else 0
        val endOfRoundBonus = if (!input.endOfRoundAnnounced) 5 else 0

        // `+` concatenates lists: the six categories, then whichever Knight-specific bonus line
        // applies (each helper returns an empty list for every other Knight).
        val achievementsLines =
            achievementCategoryLines(input) + braevalarMoveCostLine(input) + krangPuppetMasterLine(input)

        return listOf(ScoreLineItem("Fame", input.fame), unusedFactionTokensLine(input.unusedFactionTokens)) +
            achievementsLines +
            listOf(
                ScoreLineItem("Greatest Quester", input.questPoints),
                ScoreLineItem("Cities Conquered", input.citiesConquered * 10),
                ScoreLineItem("All Cities Conquered", allCitiesBonus),
                ScoreLineItem("Rounds Finished Early", input.roundsFinishedEarly * 30),
                ScoreLineItem("Dummy Player's Deck", input.cardsRemainingInDummyDeck),
                ScoreLineItem("End of Round", endOfRoundBonus),
            )
    }

    /**
     * Win/Loss check (docs/rules/solo-conquest-challenge.md, "Outcome" section): Won iff both
     * cities were conquered *and* this Knight's additional objective is met; Lost otherwise.
     * A score is always produced either way (see [score]).
     */
    fun outcome(input: SoloConquestChallengeScoringInput): Outcome {
        val bothCitiesConquered =
            input.citiesConquered == TOTAL_CITIES_IN_SOLO_CONQUEST_CHALLENGE
        return if (bothCitiesConquered && knightObjectiveMet(input)) Outcome.WON else Outcome.LOST
    }

    /**
     * The six Standard Achievements, each using this Knight's override formula where the
     * rulebook table specifies one, and the normal [StandardAchievements] formula otherwise.
     */
    private fun achievementCategoryLines(input: SoloConquestChallengeScoringInput): List<ScoreLineItem> =
        listOf(
            ScoreLineItem("Greatest Knowledge", greatestKnowledge(input)),
            ScoreLineItem("Greatest Leader", greatestLeader(input)),
            ScoreLineItem("Greatest Adventurer", greatestAdventurer(input)),
            ScoreLineItem("Greatest Loot", greatestLoot(input)),
            ScoreLineItem("Greatest Conqueror", greatestConqueror(input)),
            ScoreLineItem("Greatest Beating", greatestBeating(input)),
        )

    /** Greatest Knowledge: Goldyx and Braevalar both raise the per-card Fame value. */
    private fun greatestKnowledge(input: SoloConquestChallengeScoringInput): Int {
        val a = input.standardAchievements
        // `when` used as an expression: each branch's value becomes this function's result.
        return when (input.knight) {
            Knight.GOLDYX -> 3 * a.spellsInDeck + a.advancedActionsInDeck
            Knight.BRAEVALAR -> 2 * a.spellsInDeck + 2 * a.advancedActionsInDeck
            else -> a.greatestKnowledge()
        }
    }

    /** Greatest Leader: Arythea counts Wounded Units at full level; Norowas doubles unwounded Units. */
    private fun greatestLeader(input: SoloConquestChallengeScoringInput): Int {
        val a = input.standardAchievements
        return when (input.knight) {
            // sumOf maps each UnitTally to a Fame value and adds them up.
            Knight.ARYTHEA -> a.units.sumOf { (it.healthyCount + it.woundedCount) * it.level }
            Knight.NOROWAS -> a.units.sumOf { it.healthyCount * 2 * it.level + it.woundedCount * (it.level / 2) }
            else -> a.greatestLeader()
        }
    }

    /** Greatest Adventurer: Wolfhawk doubles the per-Shield Fame value. */
    private fun greatestAdventurer(input: SoloConquestChallengeScoringInput): Int {
        val a = input.standardAchievements
        return when (input.knight) {
            Knight.WOLFHAWK -> 4 * a.shieldsOnAdventureSites
            else -> a.greatestAdventurer()
        }
    }

    /** Greatest Loot: Goldyx and Coral both raise the crystal rate to 1-per-crystal; Coral also doubles Artifacts. */
    private fun greatestLoot(input: SoloConquestChallengeScoringInput): Int {
        val a = input.standardAchievements
        return when (input.knight) {
            Knight.GOLDYX -> 2 * a.artifacts + a.crystalsInInventory
            Knight.CORAL -> 4 * a.artifacts + a.crystalsInInventory
            else -> a.greatestLoot()
        }
    }

    /** Greatest Conqueror: Tovak doubles the per-Shield Fame value. */
    private fun greatestConqueror(input: SoloConquestChallengeScoringInput): Int {
        val a = input.standardAchievements
        return when (input.knight) {
            Knight.TOVAK -> 4 * a.shieldsOnConquerSites
            else -> a.greatestConqueror()
        }
    }

    /** Greatest Beating: Arythea's Wound cards cost no Fame at all (normally -2 each). */
    private fun greatestBeating(input: SoloConquestChallengeScoringInput): Int =
        when (input.knight) {
            Knight.ARYTHEA -> 0
            else -> input.standardAchievements.greatestBeating()
        }

    /**
     * Braevalar's extra bonus line: Fame equal to the normal Move cost at Night of the space
     * he finishes the game on. Returns an empty list for every other Knight, so the line is
     * dropped entirely rather than showing a misleading "0" bonus that doesn't apply to them.
     */
    private fun braevalarMoveCostLine(input: SoloConquestChallengeScoringInput): List<ScoreLineItem> =
        if (input.knight == Knight.BRAEVALAR) {
            listOf(ScoreLineItem("Final Space Move Cost", input.finalSpaceMoveCostAtNight))
        } else {
            emptyList()
        }

    /**
     * Krang's extra bonus line, scored on top of the six Standard Achievements: the highest Fame
     * value among his held Puppet Master Enemy tokens, plus 2 Fame per distinct Fame value among
     * them (the highest one included). Empty for every other Knight, like [braevalarMoveCostLine].
     */
    private fun krangPuppetMasterLine(input: SoloConquestChallengeScoringInput): List<ScoreLineItem> =
        if (input.knight == Knight.KRANG) {
            val fame = input.puppetMasterHighestFameValue + 2 * input.puppetMasterDistinctFameValues
            listOf(ScoreLineItem("Puppet Master", fame))
        } else {
            emptyList()
        }

    /**
     * Each Knight's additional victory objective (docs/rules/solo-conquest-challenge.md,
     * "Outcome" table), checked against the same raw tallies already entered for scoring -
     * no separate input needed. Exhaustive `when` over the [Knight] enum, so adding a Knight
     * without an objective here is a compile error, not a silent gap.
     */
    private fun knightObjectiveMet(input: SoloConquestChallengeScoringInput): Boolean {
        val a = input.standardAchievements
        return when (input.knight) {
            Knight.ARYTHEA -> (a.woundsInDeck + input.woundCardsOnUnits) >= ARYTHEA_WOUND_CARD_THRESHOLD
            Knight.GOLDYX ->
                a.spellsInDeck >= GOLDYX_SPELL_THRESHOLD &&
                    input.distinctCrystalColorsInInventory >= GOLDYX_CRYSTAL_COLOR_THRESHOLD
            Knight.NOROWAS ->
                a.units.sumOf { (it.healthyCount + it.woundedCount) * it.level } >= NOROWAS_UNIT_LEVEL_THRESHOLD
            Knight.TOVAK -> a.shieldsOnConquerSites >= TOVAK_SHIELD_THRESHOLD
            Knight.WOLFHAWK -> a.shieldsOnAdventureSites >= WOLFHAWK_SHIELD_THRESHOLD
            Knight.KRANG -> input.puppetMasterDistinctFameValues >= KRANG_DISTINCT_FAME_VALUE_THRESHOLD
            Knight.BRAEVALAR ->
                input.allBasicActionsInDeck &&
                    input.distinctAdvancedActionColorsInDeck >= BRAEVALAR_ADVANCED_ACTION_COLOR_THRESHOLD
            Knight.CORAL ->
                a.artifacts >= CORAL_ARTIFACT_THRESHOLD && a.crystalsInInventory >= CORAL_CRYSTAL_THRESHOLD
        }
    }
}
