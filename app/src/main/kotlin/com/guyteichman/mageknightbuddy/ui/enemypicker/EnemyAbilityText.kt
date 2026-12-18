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
    DefensiveAbility.FORTIFIED -> "Fortified" to "Only Siege attacks in the Ranged & Siege phase; none at all if at a fortified site."
    DefensiveAbility.ELUSIVE -> "Elusive" to "Uses the higher Armor, except the lower in the Attack phase if all its attacks were blocked."
    DefensiveAbility.ARCANE_IMMUNITY -> "Arcane Immunity" to "Ignores non-Attack/Block effects, except those on its attacks."
    DefensiveAbility.UNFORTIFIED -> "Unfortified" to "Ignores site fortifications."
}

/** Title + one-line rules description for a whole-token [OffensiveAbility]. */
internal fun OffensiveAbility.describe(): Pair<String, String> = when (this) {
    OffensiveAbility.SWIFT -> "Swift" to "Needs twice as much Block as its Attack value to block."
    OffensiveAbility.BRUTAL -> "Brutal" to "If unblocked, deals twice its Attack value in damage."
    OffensiveAbility.POISON -> "Poison" to "A wounded Unit gets 2 Wounds; a Hero also discards 1 Wound per Wound taken."
    OffensiveAbility.PARALYZE -> "Paralyze" to "A wounded Unit is destroyed; a wounded Hero discards non-Wound cards."
    OffensiveAbility.CUMBERSOME -> "Cumbersome" to "In the Block phase, each Move point spent reduces an attack by 1; 0 counts as blocked."
    OffensiveAbility.ASSASSINATION -> "Assassination" to "Unblocked damage must all be assigned to the Hero, never Units."
    OffensiveAbility.VAMPIRIC -> "Vampiric" to "+1 Armor this combat per Unit it wounds and per Wound it adds to a hand."
}


/**
 * Title + one-line rules description for one resistance (Quick Reference Sheet p.2). Fire and Ice
 * resistance also shield the enemy from the non-Attack effects of red / blue cards and red- / blue-mana
 * Unit abilities (Rule Book p.8, 5a-b); Physical resistance has no such clause, but it does halve cards
 * played sideways, since those are physical Attacks.
 */
internal fun AttackElement.resistanceDescription(): Pair<String, String> = displayName() + " Resistance" to when (this) {
    AttackElement.PHYSICAL -> "Physical Attacks are halved."
    AttackElement.FIRE -> "Fire Attacks are halved. Ignores non-Attack effects of red cards and red-mana Units."
    AttackElement.ICE -> "Ice Attacks are halved. Ignores non-Attack effects of blue cards and blue-mana Units."
    // No catalogue token prints a Cold Fire resistance (Cold Fire is resisted only via Fire + Ice,
    // handled in abilityLines()), but `when` must cover every enum entry.
    AttackElement.COLD_FIRE -> "Cold Fire Attacks are halved."
}

/**
 * Every line of the "?" info window for this token, in display order: resistances, defensive
 * abilities, Defend, offensive abilities, Summon, then Multiple Attacks. Each entry is a title + its
 * rules text. Pulled out of the Compose dialog so it can be unit-tested without a UI.
 */
internal fun EnemyToken.abilityLines(): List<Pair<String, String>> = rawAbilityLines()
    // Identical lines (e.g. the Lost Legion's Dragon Summoner, with two Brown summon attacks) are shown
    // once with a count in the title, "Summon ×2", instead of as repeated paragraphs. `groupingBy` +
    // `eachCount` counts each distinct (title, text) pair; the resulting map keeps first-seen order.
    .groupingBy { it }
    .eachCount()
    .map { (line, count) -> if (count > 1) "${line.first} ×$count" to line.second else line }

/** [abilityLines] before identical lines are merged: one entry per ability, resistance and summon attack. */
private fun EnemyToken.rawAbilityLines(): List<Pair<String, String>> = buildList {
    // Resistances and defensive abilities describe how the enemy is attacked; offensive abilities
    // modify its own attacks. All are whole-token, so each is listed once, not per attack.
    resistances.forEach { add(it.resistanceDescription()) }
    // Fire + Ice together also halve Cold Fire Attacks (Rule Book p.9, Ranged 4a) - a property of the
    // pair, so it gets its own line rather than being repeated on both.
    if (AttackElement.FIRE in resistances && AttackElement.ICE in resistances) {
        add("Fire + Ice Resistance" to "Cold Fire Attacks are also halved.")
    }
    defensiveAbilities.forEach { add(it.describe()) }
    // Defend is a valued defensive trait (a number, not an enum), so it's described inline here
    // rather than via DefensiveAbility.describe() (Shades of Tezla p.20, "New Enemy Token Abilities").
    // `?.let` runs the block only when defend is non-null.
    defend?.let { add("Defend $it" to "The first enemy you attack this combat gets +$it Armor.") }
    offensiveAbilities.forEach { add(it.describe()) }
    // Summon isn't an ability - it's a whole different kind of attack - so describe it here, once per
    // summon attack (the Lost Legion's Dragon Summoner has two; abilityLines() merges the duplicates).
    attacks.filter { it.isSummon }.forEach {
        add("Summon" to "Block phase: draw a ${it.summons?.summonName() ?: "token"} token to fight in its place; then discard it, no Fame.")
    }
    // Multiple Attacks (Quick Reference Sheet p.2; The Lost Legion p.6) - any token printing more than
    // one attack, summon attacks included (a double summon is handled the same way).
    if (attacks.size > 1) {
        add("Multiple Attacks" to "Block each separately; blocked only if all are. Preventing its attack stops all.")
    }
}
