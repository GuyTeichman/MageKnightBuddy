package com.guyteichman.mageknightbuddy.ui.enemypicker

import com.guyteichman.mageknightbuddy.domain.AttackElement
import com.guyteichman.mageknightbuddy.domain.DefensiveAbility
import com.guyteichman.mageknightbuddy.domain.EnemyToken
import com.guyteichman.mageknightbuddy.domain.OffensiveAbility

/**
 * User-facing display text for the enemy info window ("?" on a drawn token). Kept in the UI layer,
 * not the domain, since these are player-facing descriptions - the wording is condensed from the
 * Quick Reference Sheet's "Enemy Token Abilities" and "Multiple Attacks" sections (p.2), with details
 * from The Lost Legion p.6 and Shades of Tezla p.20 where the sheet is too terse. (Ability *icons* extracted from the same
 * sheet are a later art follow-up; text stands in until then.)
 */

/** Short human title for an [AttackElement], e.g. for an attack chip. */
internal fun AttackElement.displayName(): String = when (this) {
    AttackElement.PHYSICAL -> "Physical"
    AttackElement.FIRE -> "Fire"
    AttackElement.ICE -> "Ice"
    AttackElement.COLD_FIRE -> "Cold Fire"
}

/** Title + one-line rules description for a whole-token [DefensiveAbility]. */
internal fun DefensiveAbility.describe(): Pair<String, String> = when (this) {
    DefensiveAbility.FORTIFIED -> "Fortified" to "Only Siege attacks can target it in the Ranged & Siege phase. If it also defends a fortified site, it can't be attacked at all in that phase."
    DefensiveAbility.ELUSIVE -> "Elusive" to "Uses the higher Armor value; the lower one applies only in the Attack phase, and only if all of its attacks were blocked. Armor modifiers apply to both values."
    DefensiveAbility.ARCANE_IMMUNITY -> "Arcane Immunity" to "Unaffected by any non-Attack/Block effects. Effects that target its attacks still apply."
    DefensiveAbility.UNFORTIFIED -> "Unfortified" to "All site fortifications are ignored for it - as the garrison of a fortified site, or when attacked across a wall."
}

/** Title + one-line rules description for a whole-token [OffensiveAbility]. */
internal fun OffensiveAbility.describe(): Pair<String, String> = when (this) {
    OffensiveAbility.SWIFT -> "Swift" to "Needs twice as much Block as its Attack value to block."
    OffensiveAbility.BRUTAL -> "Brutal" to "If unblocked, deals twice its Attack value in damage."
    OffensiveAbility.POISON -> "Poison" to "A wounded Unit gets two Wounds and must be healed twice; a Hero also puts one Wound into the discard pile for each Wound taken into hand."
    OffensiveAbility.PARALYZE -> "Paralyze" to "A wounded Unit is destroyed; a wounded Hero discards non-Wound cards."
    OffensiveAbility.CUMBERSOME -> "Cumbersome" to "In the Block phase, each Move point spent reduces one of its attacks by 1 for the rest of the turn; an attack reduced to 0 counts as blocked. Leftover Move from the Move phase can't be used."
    OffensiveAbility.ASSASSINATION -> "Assassination" to "Unblocked damage must all be assigned to the Hero, never Units."
    OffensiveAbility.VAMPIRIC -> "Vampiric" to "Gains +1 Armor for the rest of the combat for each Unit its attacks wound and each Wound its attacks add to a player's hand."
}


/**
 * Title + one-line rules description for one resistance (Quick Reference Sheet p.2). Fire and Ice
 * resistance also shield the enemy from the non-Attack effects of red / blue cards and red- / blue-mana
 * Unit abilities (Rule Book p.8, 5a-b); Physical resistance has no such clause, but it does halve cards
 * played sideways, since those are physical Attacks.
 */
internal fun AttackElement.resistanceDescription(): Pair<String, String> = displayName() + " Resistance" to when (this) {
    AttackElement.PHYSICAL -> "All physical Attacks (including cards played sideways) are inefficient (halved)."
    AttackElement.FIRE -> "Fire Attacks are inefficient (halved). Ignores the non-Attack effects of red cards and of Unit abilities powered by red mana."
    AttackElement.ICE -> "Ice Attacks are inefficient (halved). Ignores the non-Attack effects of blue cards and of Unit abilities powered by blue mana."
    // No catalogue token prints a Cold Fire resistance (Cold Fire is resisted only via Fire + Ice,
    // handled in abilityLines()), but `when` must cover every enum entry.
    AttackElement.COLD_FIRE -> "Cold Fire Attacks are inefficient (halved)."
}

/**
 * Every line of the "?" info window for this token, in display order: resistances, defensive
 * abilities, Defend, offensive abilities, Summon, then Multiple Attacks. Each entry is a title + its
 * rules text. Pulled out of the Compose dialog so it can be unit-tested without a UI.
 */
internal fun EnemyToken.abilityLines(): List<Pair<String, String>> = buildList {
    // Resistances and defensive abilities describe how the enemy is attacked; offensive abilities
    // modify its own attacks. All are whole-token, so each is listed once, not per attack.
    resistances.forEach { add(it.resistanceDescription()) }
    // Fire + Ice together also halve Cold Fire Attacks (Rule Book p.9, Ranged 4a) - a property of the
    // pair, so it gets its own line rather than being repeated on both.
    if (AttackElement.FIRE in resistances && AttackElement.ICE in resistances) {
        add("Fire + Ice Resistance" to "Having both also makes Cold Fire Attacks inefficient (halved).")
    }
    defensiveAbilities.forEach { add(it.describe()) }
    // Defend is a valued defensive trait (a number, not an enum), so it's described inline here
    // rather than via DefensiveAbility.describe() (Shades of Tezla p.20, "New Enemy Token Abilities").
    // `?.let` runs the block only when defend is non-null.
    defend?.let { add("Defend $it" to "The first enemy you attack this combat - this one or another - gets +$it Armor until the end of the combat.") }
    offensiveAbilities.forEach { add(it.describe()) }
    // Summon isn't an ability - it's a whole different kind of attack - so describe it here, once per
    // summon attack (the Lost Legion's Dragon Summoner has two).
    attacks.filter { it.isSummon }.forEach {
        add(
            "Summon" to "At the start of the Block phase, draws a ${it.summons?.summonName() ?: "token"} token. " +
                "It replaces this enemy in the Block and Assign Damage phases, then is discarded (no Fame).",
        )
    }
    // Multiple Attacks (Quick Reference Sheet p.2; The Lost Legion p.6) - any token printing more than
    // one attack, summon attacks included (a double summon is handled the same way).
    if (attacks.size > 1) {
        add(
            "Multiple Attacks" to "Block or take damage from each attack separately. An effect that prevents it from " +
                "attacking stops all of them; it counts as blocked only if all its attacks are blocked.",
        )
    }
}
