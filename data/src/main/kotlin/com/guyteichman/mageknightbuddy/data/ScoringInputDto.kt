package com.guyteichman.mageknightbuddy.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * JSON-serializable mirror of [com.guyteichman.mageknightbuddy.domain.UnitTally], nested inside
 * [StandardAchievementsDto]. Kept in `data/` as a separate type, rather than annotating the domain
 * class directly, so the persisted wire format is decoupled from the domain shape (see
 * [DummyPlayerEventDto] for the same pattern applied elsewhere).
 */
@Serializable
data class UnitTallyDto(val level: Int, val healthyCount: Int, val woundedCount: Int)

/**
 * JSON-serializable mirror of [com.guyteichman.mageknightbuddy.domain.StandardAchievements].
 * Nested inside every [ScoringInputDto] variant that has a Standard Achievements section
 * (every scenario except [ScoringInputDto.ForTheCouncil]).
 */
@Serializable
data class StandardAchievementsDto(
    val spellsInDeck: Int,
    val advancedActionsInDeck: Int,
    val units: List<UnitTallyDto>,
    val shieldsOnAdventureSites: Int,
    val artifacts: Int,
    val crystalsInInventory: Int,
    val shieldsOnConquerSites: Int,
    val woundsInDeck: Int,
)

/**
 * JSON-serializable mirror of [com.guyteichman.mageknightbuddy.domain.ScoringInput] - one
 * `@SerialName`-tagged variant per scenario's `*ScoringInput` data class, encoded to a single
 * JSON string column ([ScoringSessionEntity.inputJson]) instead of the ~22 wide, flattened
 * columns this replaced. Each `@SerialName` value is stored in the database, so it must stay
 * stable once released - it is independent from [com.guyteichman.mageknightbuddy.domain.Scenario.id]
 * even though the two happen to use the same names today.
 *
 * Adding a field to a released variant: give it a default and declare it last (see
 * `unusedFactionTokens`, issue #377). The default lets a payload written before the field existed
 * still decode, so no Room migration is needed; and since this module's Json leaves default-valued
 * fields out when encoding, an untouched field doesn't change what gets written either.
 */
@Serializable
sealed interface ScoringInputDto {
    /** Stored form of [com.guyteichman.mageknightbuddy.domain.SoloConquestScoringInput]. */
    @Serializable
    @SerialName("solo_conquest")
    data class SoloConquest(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val citiesConquered: Int,
        val roundsFinishedEarly: Int,
        val cardsRemainingInDummyDeck: Int,
        val endOfRoundAnnounced: Boolean,
        val questPoints: Int,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
    ) : ScoringInputDto

    /**
     * Stored form of [com.guyteichman.mageknightbuddy.domain.SoloBlitzScoringInput].
     *
     * Solo Blitz (issue #382): the same fields as SoloConquest above, but its own type tag, so a
     * stored session decodes back to SoloBlitzScoringInput (scored against 1 city, not 2). Purely
     * additive: records written before this variant existed never carry this tag, so they decode
     * exactly as before - no Room migration is needed. The backup format still goes 3 -> 4, so an
     * older build refuses a Solo Blitz backup cleanly (see BackupCodec.FORMAT_VERSION).
     */
    @Serializable
    @SerialName("solo_blitz")
    data class SoloBlitz(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val citiesConquered: Int,
        val roundsFinishedEarly: Int,
        val cardsRemainingInDummyDeck: Int,
        val endOfRoundAnnounced: Boolean,
        val questPoints: Int,
        // Issue #377 - declared last and defaulting to 0 like every other Fame-bearing variant, so
        // a record without the key (e.g. one saved by a build of this scenario before the merge
        // with #377) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
    ) : ScoringInputDto

    /** Stored form of [com.guyteichman.mageknightbuddy.domain.FirstReconnaissanceScoringInput]. */
    @Serializable
    @SerialName("first_reconnaissance")
    data class FirstReconnaissance(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val cityRevealed: Boolean,
        val roundsFinishedEarly: Int,
        val cardsRemainingInDummyDeck: Int,
        val endOfRoundAnnounced: Boolean,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
        // Issue #420 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no quest points".
        val questPoints: Int = 0,
    ) : ScoringInputDto

    /** Stored form of [com.guyteichman.mageknightbuddy.domain.ForTheCouncilScoringInput]. */
    @Serializable
    @SerialName("for_the_council")
    data class ForTheCouncil(
        val questPoints: Int,
        // The ReputationTrackSpace enum's name (see domain) - the space itself is the only thing
        // that needs persisting, since its modifier is looked up from it directly.
        val reputationTrackSpaceName: String,
    ) : ScoringInputDto

    /** Stored form of [com.guyteichman.mageknightbuddy.domain.HiddenValleyScoringInput]. */
    @Serializable
    @SerialName("hidden_valley")
    data class HiddenValley(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val highPriestessDefeated: Boolean,
        val roundsFinishedEarly: Int,
        val cardsRemainingInDummyDeck: Int,
        val endOfRoundAnnounced: Boolean,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
        // Issue #420 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no quest points".
        val questPoints: Int = 0,
    ) : ScoringInputDto

    /** Stored form of [com.guyteichman.mageknightbuddy.domain.RealmOfTheDeadScoringInput]. */
    @Serializable
    @SerialName("realm_of_the_dead")
    data class RealmOfTheDead(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val graveyardsSealed: Int,
        val necromancerDefeated: Boolean,
        val roundsFinishedEarly: Int,
        val cardsRemainingInDummyDeck: Int,
        val endOfRoundAnnounced: Boolean,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
        // Issue #420 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no quest points".
        val questPoints: Int = 0,
    ) : ScoringInputDto

    /** Stored form of [com.guyteichman.mageknightbuddy.domain.AgainstTheDragonScoringInput]. */
    @Serializable
    @SerialName("against_the_dragon")
    data class AgainstTheDragon(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val headsDefeated: Int,
        val roundsFinishedEarly: Int,
        val cardsRemainingInDummyDeck: Int,
        val endOfRoundAnnounced: Boolean,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
        // Issue #420 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no quest points".
        val questPoints: Int = 0,
    ) : ScoringInputDto

    /** Stored form of [com.guyteichman.mageknightbuddy.domain.AgainstTheHorsemenScoringInput]. */
    @Serializable
    @SerialName("against_the_horsemen")
    data class AgainstTheHorsemen(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val horsemenDefeated: Int,
        val roundsFinishedEarly: Int,
        val cardsRemainingInDummyDeck: Int,
        val endOfRoundAnnounced: Boolean,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
        // Issue #420 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no quest points".
        val questPoints: Int = 0,
    ) : ScoringInputDto

    /** Stored form of [com.guyteichman.mageknightbuddy.domain.ApocalypseIsHereScoringInput]. */
    @Serializable
    @SerialName("apocalypse_is_here")
    data class ApocalypseIsHere(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val horsemenDefeated: Int,
        val headsDefeated: Int,
        val roundsFinishedEarly: Int,
        val cardsRemainingInDummyDeck: Int,
        val endOfRoundAnnounced: Boolean,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
        // Issue #420 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no quest points".
        val questPoints: Int = 0,
    ) : ScoringInputDto

    /** Stored form of [com.guyteichman.mageknightbuddy.domain.FracturedLandsScoringInput]. */
    @Serializable
    @SerialName("the_fractured_lands")
    data class FracturedLands(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val questPoints: Int,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
    ) : ScoringInputDto

    /** Stored form of [com.guyteichman.mageknightbuddy.domain.LifeAndDeathScoringInput]. */
    @Serializable
    @SerialName("life_and_death")
    data class LifeAndDeath(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val tezlaSpiritDefeated: Boolean,
        val darkTezlaDefeated: Boolean,
        val roundsFinishedEarly: Int,
        val cardsRemainingInDummyDeck: Int,
        val endOfRoundAnnounced: Boolean,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
        // Issue #420 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no quest points".
        val questPoints: Int = 0,
    ) : ScoringInputDto

    /** Stored form of [com.guyteichman.mageknightbuddy.domain.LostRelicScoringInput]. */
    @Serializable
    @SerialName("lost_relic")
    data class LostRelic(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val relicPiecesFound: Int,
        val cardsRemainingInDummyDeck: Int,
        val endOfRoundAnnounced: Boolean,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
        // Issue #420 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no quest points".
        val questPoints: Int = 0,
    ) : ScoringInputDto

    /** Stored form of [com.guyteichman.mageknightbuddy.domain.AgainstTheApocalypseScoringInput]. */
    @Serializable
    @SerialName("against_the_apocalypse")
    data class AgainstTheApocalypse(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val destroyedSiteTokens: Int,
        val zigguratFloorsConquered: Int,
        val pyramidFloorsConquered: Int,
        val roundsFinishedEarly: Int,
        val cardsRemainingInDummyDeck: Int,
        val endOfRoundAnnounced: Boolean,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
        // Issue #420 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no quest points".
        val questPoints: Int = 0,
    ) : ScoringInputDto

    /**
     * Stored form of [com.guyteichman.mageknightbuddy.domain.SoloConquestChallengeScoringInput].
     */
    @Serializable
    @SerialName("solo_conquest_challenge")
    data class SoloConquestChallenge(
        // The Knight enum's name (see domain) - needed here as a genuine scoring input (it
        // changes the formula), separate from ScoringSessionEntity's own top-level knight column,
        // which is session metadata every scenario carries regardless of whether it affects scoring.
        val knightName: String,
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val citiesConquered: Int,
        val roundsFinishedEarly: Int,
        val cardsRemainingInDummyDeck: Int,
        val endOfRoundAnnounced: Boolean,
        val questPoints: Int,
        val woundCardsOnUnits: Int,
        val distinctCrystalColorsInInventory: Int,
        val puppetMasterHighestFameValue: Int,
        val puppetMasterDistinctFameValues: Int,
        val allBasicActionsInDeck: Boolean,
        val distinctAdvancedActionColorsInDeck: Int,
        val finalSpaceMoveCostAtNight: Int,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
    ) : ScoringInputDto

    /** Stored form of [com.guyteichman.mageknightbuddy.domain.VolkaresQuestScoringInput]. */
    @Serializable
    @SerialName("volkares_quest")
    data class VolkaresQuest(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val citiesConquered: Int,
        // CombatLevel/RaceLevel enum names (see domain) - same by-name persistence pattern as
        // ForTheCouncil's reputationTrackSpaceName.
        val combatLevelName: String,
        val raceLevelName: String,
        val volkareDefeated: Boolean,
        val cardsRemainingInVolkaresDeck: Int,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
        // Issue #420 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no quest points".
        val questPoints: Int = 0,
    ) : ScoringInputDto

    /** Stored form of [com.guyteichman.mageknightbuddy.domain.VolkaresReturnScoringInput]. */
    @Serializable
    @SerialName("volkares_return")
    data class VolkaresReturn(
        val fame: Int,
        val standardAchievements: StandardAchievementsDto,
        val cityConquered: Boolean,
        val volkareDefeated: Boolean,
        val combatLevelName: String,
        val raceLevelName: String,
        val cardsRemainingInVolkareDeck: Int,
        // Issue #377 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no unused faction tokens".
        val unusedFactionTokens: Int = 0,
        // Issue #420 - added after v1.0.0 shipped, so it is declared last and defaults to 0: a row or
        // backup written before it existed (no such key) decodes as "no quest points".
        val questPoints: Int = 0,
    ) : ScoringInputDto
}
