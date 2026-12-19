package com.guyteichman.mageknightbuddy.domain

/**
 * A game scenario the app can score (e.g. Solo Conquest). Modeled as a `sealed interface`
 * rather than an enum so each scenario can eventually carry its own scenario-specific data;
 * "sealed" just means every implementation must live in this file, so `when` blocks
 * elsewhere that switch on `Scenario` can be exhaustive without an `else` branch.
 */
sealed interface Scenario {
    val id: String
    val displayName: String

    // `data object` is a singleton (only one instance ever exists) that also gets
    // free equals()/toString(), similar to a one-value enum entry but implementing
    // the sealed interface above.
    //
    // displayName is "Conquest", not the rulebook's "Solo Conquest" (docs/rules/solo-conquest.md) -
    // originally because the Score Calculator only ever scored solo play, so "Solo" was redundant
    // everywhere it'd appear in the UI (issue #102). This entry also now identifies the whole
    // Conquest scenario family for Tactic pick-order/removal purposes (issue #179) - it covers
    // Full/Blitz Cooperation's coop Tactic rule too, not just Solo Conquest's, via the Dummy Player
    // tab's own solo/coop toggle (see ADR-0008) - so "Conquest" is now the more accurate name on
    // both counts, not just the shorter one.
    // id stays "solo_conquest" (a stable persistence key, not shown to the player). The help
    // dialog's "source" citations (app/src/main/assets/field_help.json) also keep "Solo Conquest" -
    // those ARE user-facing (rendered in HelpButton's Rule details dialog), but they cite the exact
    // section title printed on rulebook p.19, so renaming them would misdirect a player checking
    // the physical book.
    data object SoloConquest : Scenario, ScoresRoundsFinishedEarly {
        // Round limit: docs/rules/solo-conquest.md, Solo length.
        override val roundLimit = 6
        override val id = "solo_conquest"
        override val displayName = "Conquest"
    }

    // Titles below match each scenario's docs/rules/*.md title exactly, so the picker's
    // display names line up with the rules documentation.
    data object FirstReconnaissance : Scenario, ScoresRoundsFinishedEarly {
        // Round limit: docs/rules/first-reconnaissance.md, Solo length (the Cooperative
        // variant's 3 Rounds doesn't apply - the Score Calculator only scores Solo).
        override val roundLimit = 4
        override val id = "first_reconnaissance"
        override val displayName = "First Reconnaissance"
    }

    data object ForTheCouncil : Scenario {
        override val id = "for_the_council"
        override val displayName = "For the Council"
    }

    data object HiddenValley : Scenario, ScoresRoundsFinishedEarly {
        // Round limit: docs/rules/hidden-valley.md, Solo length.
        override val roundLimit = 4
        override val id = "hidden_valley"
        override val displayName = "The Hidden Valley"
    }

    data object RealmOfTheDead : Scenario, ScoresRoundsFinishedEarly {
        // Round limit: docs/rules/realm-of-the-dead.md, Solo length.
        override val roundLimit = 4
        override val id = "realm_of_the_dead"
        override val displayName = "The Realm of the Dead"
    }

    data object AgainstTheDragon : Scenario, ScoresRoundsFinishedEarly {
        // Round limit: docs/rules/against-the-dragon.md, Solo length.
        override val roundLimit = 4
        override val id = "against_the_dragon"
        override val displayName = "Against the Dragon"
    }

    data object AgainstTheHorsemen : Scenario, ScoresRoundsFinishedEarly {
        // Round limit: docs/rules/against-the-horsemen.md, Solo length.
        override val roundLimit = 4
        override val id = "against_the_horsemen"
        override val displayName = "Against the Horsemen"
    }

    data object ApocalypseIsHere : Scenario, ScoresRoundsFinishedEarly {
        // Round limit: docs/rules/apocalypse-is-here.md, Solo length.
        override val roundLimit = 6
        override val id = "apocalypse_is_here"
        override val displayName = "Apocalypse is Here"
    }

    data object FracturedLands : Scenario {
        override val id = "the_fractured_lands"
        override val displayName = "The Fractured Lands"
    }

    data object LifeAndDeath : Scenario, ScoresRoundsFinishedEarly {
        // Round limit: docs/rules/life-and-death.md, Solo length.
        override val roundLimit = 6
        override val id = "life_and_death"
        override val displayName = "Life and Death"
    }

    data object LostRelic : Scenario {
        override val id = "lost_relic"
        override val displayName = "The Lost Relic"
    }

    data object AgainstTheApocalypse : Scenario, ScoresRoundsFinishedEarly {
        // Round limit: docs/rules/against-the-apocalypse.md, Solo length.
        override val roundLimit = 3
        override val id = "against_the_apocalypse"
        override val displayName = "Against the Apocalypse"
    }

    data object SoloConquestChallenge : Scenario, ScoresRoundsFinishedEarly {
        // Round limit: docs/rules/solo-conquest-challenge.md, Solo length.
        override val roundLimit = 6
        override val id = "solo_conquest_challenge"
        override val displayName = "Solo Conquest Challenge"
    }

    data object VolkaresQuest : Scenario {
        override val id = "volkares_quest"
        override val displayName = "Volkare's Quest"
    }

    data object VolkaresReturn : Scenario {
        override val id = "volkares_return"
        override val displayName = "Volkare's Return"
    }

    // Solo-only, shorter face of the Conquest family (docs/rules/solo-blitz.md, Apocalypse Dragon
    // rulebook p.24): 1 city, 4 Rounds. ADR-0008 kept it out of SoloConquest's "whole Conquest
    // family" reuse and deferred it to this separate entry, because it scores differently (1 city,
    // a different Round limit). Its displayName keeps "Solo" - there's no non-solo Solo Blitz face
    // for the name to cover, and "Blitz" alone would be confused with the competitive Blitz Conquest.
    data object SoloBlitz : Scenario, ScoresRoundsFinishedEarly {
        // Round limit: docs/rules/solo-blitz.md, Solo length.
        override val roundLimit = 4
        override val id = "solo_blitz"
        override val displayName = "Solo Blitz"
    }

    companion object {
        // All known scenarios with a working scoring engine (see the matching *Scoring object
        // in this package for each one's rules).
        val entries: List<Scenario> = listOf(
            SoloConquest,
            FirstReconnaissance,
            ForTheCouncil,
            HiddenValley,
            RealmOfTheDead,
            AgainstTheDragon,
            AgainstTheHorsemen,
            ApocalypseIsHere,
            FracturedLands,
            LifeAndDeath,
            LostRelic,
            AgainstTheApocalypse,
            SoloConquestChallenge,
            VolkaresQuest,
            VolkaresReturn,
            SoloBlitz,
        )

        /** Looks up a [Scenario] by its stored [id] (e.g. when reading back from persistence). */
        fun fromId(id: String): Scenario = entries.first { it.id == id }
    }
}
