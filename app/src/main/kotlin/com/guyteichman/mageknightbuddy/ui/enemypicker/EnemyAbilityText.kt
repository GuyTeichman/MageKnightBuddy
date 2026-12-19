package com.guyteichman.mageknightbuddy.ui.enemypicker

import com.guyteichman.mageknightbuddy.domain.AttackElement
import com.guyteichman.mageknightbuddy.domain.DefensiveAbility
import com.guyteichman.mageknightbuddy.domain.EnemyToken
import com.guyteichman.mageknightbuddy.domain.OffensiveAbility

/**
 * User-facing display text for the enemy info window ("?" on a drawn token). Kept in the UI layer,
 * not the domain, since these are player-facing descriptions. The wording deliberately stays close to
 * the Quick Reference Sheet's abbreviated "Enemy Token Abilities" and "Multiple Attacks" text (p.2) -
 * the owner's call: match the printed reference, don't paraphrase the full rulebook. (Ability *icons* extracted from the same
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
    DefensiveAbility.FORTIFIED -> "Fortified" to "Only Siege Attacks can be used against it in the Ranged and Siege Attacks phase. If this enemy has site fortification as well, it cannot be attacked at all during the Ranged and Siege phase."
    DefensiveAbility.ELUSIVE -> "Elusive" to "Increased Armor value. The lower value is used only in the Attack phase, and only if all its attacks are successfully Blocked. Any Armor modifications apply to both values."
    DefensiveAbility.ARCANE_IMMUNITY -> "Arcane Immunity" to "Not affected by any non-Attack/Block effects. Effects that directly affect its attacks still apply."
    DefensiveAbility.UNFORTIFIED -> "Unfortified" to "All site fortifications are ignored for this enemy."
}

/** Title + one-line rules description for a whole-token [OffensiveAbility]. */
internal fun OffensiveAbility.describe(): Pair<String, String> = when (this) {
    OffensiveAbility.SWIFT -> "Swift" to "Needs twice as much Block as its Attack value to block."
    OffensiveAbility.BRUTAL -> "Brutal" to "If unblocked, deals twice its Attack value in damage."
    OffensiveAbility.POISON -> "Poison" to "A Unit wounded by this attack is assigned two Wounds and must be healed twice. A Hero wounded by this attack adds one Wound to their discard pile for each Wound added to hand."
    OffensiveAbility.PARALYZE -> "Paralyze" to "A Unit wounded by this attack is destroyed. A Hero wounded by this attack discards all non-Wound cards from their hand."
    OffensiveAbility.CUMBERSOME -> "Cumbersome" to "In the Block phase, you may spend Move points to reduce this attack: each one reduces the attack by 1 for the rest of the turn. An attack reduced to 0 is successfully blocked."
    OffensiveAbility.ASSASSINATION -> "Assassination" to "Unblocked damage must all be assigned to the Hero, not to Units."
    OffensiveAbility.VAMPIRIC -> "Vampiric" to "+1 Armor for the rest of the combat for each Unit its attacks wound and each Wound its attacks add to a player's hand."
}


/**
 * Title + one-line rules description for one resistance (Quick Reference Sheet p.2). Fire and Ice
 * resistance also shield the enemy from the non-Attack effects of red / blue cards and red- / blue-mana
 * Unit abilities (Rule Book p.8, 5a-b); Physical resistance has no such clause, but it does halve cards
 * played sideways, since those are physical Attacks.
 */
internal fun AttackElement.resistanceDescription(): Pair<String, String> = displayName() + " Resistance" to when (this) {
    AttackElement.PHYSICAL -> "All physical Attacks (incl. cards played sideways) are inefficient (halved)."
    AttackElement.FIRE -> "All Fire Attacks are inefficient (halved). Ignores any non-Attack effects of red cards or Unit abilities powered by red mana."
    AttackElement.ICE -> "All Ice Attacks are inefficient (halved). Ignores any non-Attack effects of blue cards or Unit abilities powered by blue mana."
    // No catalogue token prints a Cold Fire resistance (Cold Fire is resisted only via Fire + Ice,
    // handled in abilityLines()), but `when` must cover every enum entry.
    AttackElement.COLD_FIRE -> "All Cold Fire Attacks are inefficient (halved). Ignores any non-Attack effects of blue/red cards or Unit abilities powered by blue/red mana."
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
        add("Fire + Ice Resistance" to "Also all Cold Fire Attacks are inefficient (halved).")
    }
    defensiveAbilities.forEach { add(it.describe()) }
    // Defend is a valued defensive trait (a number, not an enum), so it's described inline here
    // rather than via DefensiveAbility.describe() (Shades of Tezla p.20, "New Enemy Token Abilities").
    // `?.let` runs the block only when defend is non-null.
    defend?.let { add("Defend $it" to "The first enemy you attack in combat (Ranged or Attack phase) gets +$it Armor until the end of that combat.") }
    offensiveAbilities.forEach { add(it.describe()) }
    // Summon isn't an ability - it's a whole different kind of attack - so describe it here, once per
    // summon attack (the Lost Legion's Dragon Summoner has two; abilityLines() merges the duplicates).
    attacks.filter { it.isSummon }.forEach {
        add(
            "Summon" to "At the start of the Block phase, draw a random ${it.summons?.summonName() ?: "enemy"} token for this enemy. " +
                "It replaces the enemy in the Block and Assign Damage phases, then it is discarded.",
        )
    }
    // Multiple Attacks (Quick Reference Sheet p.2; The Lost Legion p.6) - any token printing more than
    // one attack, summon attacks included (a double summon is handled the same way).
    if (attacks.size > 1) {
        add(
            "Multiple Attacks" to "Each attack is handled (blocked or assigned damage) separately. Effects that prevent it from " +
                "attacking prevent all its attacks. It is successfully blocked only if all its attacks are blocked.",
        )
    }
}
