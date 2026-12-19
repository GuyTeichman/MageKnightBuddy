package com.guyteichman.mageknightbuddy.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * JSON-serializable mirror of [com.guyteichman.mageknightbuddy.domain.VolkareEvent], the
 * Volkare-mode counterpart to [DummyPlayerEventDto] - see that file's doc comment for why this
 * near-duplicate hierarchy exists in `data/` instead of putting `@Serializable` directly on the
 * domain sealed interface: it decouples the persisted wire format from the domain shape, so
 * [VolkareEvent] can be refactored freely without breaking already-stored rows or the backup
 * format.
 */
@Serializable
sealed interface VolkareEventDto {
    /** Mirrors [com.guyteichman.mageknightbuddy.domain.VolkareEvent.RoundStarted]. */
    @Serializable
    @SerialName("round_started")
    data class RoundStarted(val round: Int) : VolkareEventDto

    /**
     * Mirrors [com.guyteichman.mageknightbuddy.domain.VolkareEvent.CardRevealed]. [card] nests
     * the [VolkareCardDto] mirror rather than a raw domain [com.guyteichman.mageknightbuddy.domain.VolkareCard],
     * for the same domain-purity reason as everything else in this file. [manaRoll] mirrors the
     * domain's nullable [com.guyteichman.mageknightbuddy.domain.ManaColor] as its plain enum-name
     * `String` (same convention as [VolkareSessionEntity.raceLevel]), rather than a `Dto` mirror
     * type of its own - [ManaColor][com.guyteichman.mageknightbuddy.domain.ManaColor] is a plain
     * enum with no subtypes to discriminate, so it doesn't need one.
     */
    @Serializable
    @SerialName("card_revealed")
    data class CardRevealed(val round: Int, val card: VolkareCardDto, val cityRevealed: Boolean, val manaRoll: String? = null) : VolkareEventDto

    /**
     * Mirrors [com.guyteichman.mageknightbuddy.domain.VolkareEvent.Frenzy]. [cityRevealed] defaults
     * to `false` so a row or backup saved before the field existed still decodes (same approach as
     * [CardRevealed.manaRoll]'s `null` default).
     */
    @Serializable
    @SerialName("frenzy")
    data class Frenzy(val round: Int, val cityRevealed: Boolean = false) : VolkareEventDto

    /** Mirrors [com.guyteichman.mageknightbuddy.domain.VolkareEvent.RoundEnded]. */
    @Serializable
    @SerialName("round_ended")
    data class RoundEnded(val round: Int) : VolkareEventDto

    /** Mirrors [com.guyteichman.mageknightbuddy.domain.VolkareEvent.QuestLost]. */
    @Serializable
    @SerialName("quest_lost")
    data class QuestLost(val round: Int) : VolkareEventDto

    /** Mirrors [com.guyteichman.mageknightbuddy.domain.VolkareEvent.TacticPicked]. */
    @Serializable
    @SerialName("tactic_picked")
    data class TacticPicked(val round: Int, val isDay: Boolean, val card: Int, val pickedByPlayer: Boolean) : VolkareEventDto
}
