package com.guyteichman.mageknightbuddy.ui.enemypicker

import com.guyteichman.mageknightbuddy.domain.AttackElement
import com.guyteichman.mageknightbuddy.domain.DefensiveAbility
import com.guyteichman.mageknightbuddy.domain.EnemyAttack
import com.guyteichman.mageknightbuddy.domain.EnemyToken
import com.guyteichman.mageknightbuddy.domain.Expansion
import com.guyteichman.mageknightbuddy.domain.OffensiveAbility
import com.guyteichman.mageknightbuddy.domain.TokenPileId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Tests for the enemy info window's ability help text (issues #351, #376). Each test asserts on the
 * rule facts the string must convey, derived by hand from the rulebooks - Ultimate Edition Rule Book
 * pp.8-10 and p.24, Quick Reference Sheet p.2 ("Enemy Token Abilities", "Multiple Attacks"), The Lost
 * Legion p.6 and Shades of Tezla p.20 - not read off the implementation.
 */
class EnemyAbilityTextTest {

    /** A minimal token with only the fields a test cares about set; everything else defaulted. */
    private fun token(
        attacks: List<EnemyAttack> = listOf(EnemyAttack(value = 3)),
        resistances: Set<AttackElement> = emptySet(),
        defensive: Set<DefensiveAbility> = emptySet(),
        offensive: Set<OffensiveAbility> = emptySet(),
        defend: Int? = null,
    ) = EnemyToken(
        id = "test",
        name = "Test Enemy",
        pile = TokenPileId.GREEN,
        expansion = Expansion.BASE,
        copies = 1,
        armor = 4,
        fame = 3,
        attacks = attacks,
        resistances = resistances,
        defensiveAbilities = defensive,
        offensiveAbilities = offensive,
        elusiveArmor = if (DefensiveAbility.ELUSIVE in defensive) 6 else null,
        defend = defend,
    )

    /** The info window's line for [title], or null if the token has no such line. */
    private fun EnemyToken.line(title: String): String? = abilityLines().firstOrNull { it.first == title }?.second

    @Test
    fun `Poison text covers both the Unit and the Hero case`() {
        val (title, text) = OffensiveAbility.POISON.describe()

        assertEquals("Poison", title)
        // Unit case: two Wounds on the Unit (so it must be healed twice).
        assertTrue("Unit" in text, "should mention the Unit case: $text")
        assertTrue("2 Wounds" in text, "Unit gets two Wounds: $text")
        // Hero case: one extra Wound into the discard pile per Wound taken into hand.
        assertTrue("Hero" in text, "should mention the Hero case: $text")
        assertTrue("discards 1 Wound per Wound" in text, "Hero's extra Wound goes to the discard pile: $text")
    }

    @Test
    fun `Arcane Immunity says effects on the enemy's attacks still apply`() {
        val (title, text) = DefensiveAbility.ARCANE_IMMUNITY.describe()

        assertEquals("Arcane Immunity", title)
        // QRS p.2 / Lost Legion p.6: non-Attack/Block effects don't affect it...
        assertTrue("non-Attack/Block" in text, text)
        // ...but effects that affect its attacks still do.
        assertTrue("except those on its attacks" in text, "should say its attacks are not protected: $text")
    }

    @Test
    fun `Unfortified says site fortifications are ignored, and nothing broader`() {
        val (title, text) = DefensiveAbility.UNFORTIFIED.describe()

        assertEquals("Unfortified", title)
        // Lost Legion p.6: only *site* fortifications (garrison, wall) are ignored.
        assertTrue("Ignores site fortifications" in text, text)
        assertFalse("never counts as Fortified" in text, "overclaims beyond site fortifications: $text")
    }

    @Test
    fun `Fortified covers Siege-only and double fortification`() {
        val (title, text) = DefensiveAbility.FORTIFIED.describe()

        assertEquals("Fortified", title)
        assertTrue("Only Siege attacks" in text, text)
        assertTrue("Ranged & Siege phase" in text, text)
        // QRS p.2 / Rule Book p.9: also defending a fortified site -> no attacks at all in that phase.
        assertTrue("fortified site" in text, "should cover double fortification: $text")
        assertTrue("at all" in text, "double fortified means no attacks at all: $text")
    }

    @Test
    fun `Elusive gives the lower Armor only in the Attack phase after a full block`() {
        val (title, text) = DefensiveAbility.ELUSIVE.describe()

        assertEquals("Elusive", title)
        assertTrue("higher Armor" in text, text)
        assertTrue("lower" in text, text)
        assertTrue("Attack phase" in text, "lower Armor is Attack-phase only: $text")
        assertTrue("all its attacks were blocked" in text, "every attack must be blocked: $text")
    }

    @Test
    fun `Cumbersome spells out the Move-to-reduction rate and that 0 counts as blocked`() {
        val (title, text) = OffensiveAbility.CUMBERSOME.describe()

        assertEquals("Cumbersome", title)
        assertTrue("Block phase" in text, text)
        assertTrue("each Move point" in text, text)
        assertTrue("by 1" in text, "1 Move = -1 attack: $text")
        assertTrue("0 counts as blocked" in text, text)
    }

    @Test
    fun `Vampiric counts Units wounded and Wounds added to hand`() {
        val (title, text) = OffensiveAbility.VAMPIRIC.describe()

        assertEquals("Vampiric", title)
        assertTrue("+1 Armor" in text, text)
        assertTrue("this combat" in text, text)
        assertTrue("per Unit it wounds" in text, text)
        // Only Wounds added to a hand count (not Poison's extra discard-pile Wounds).
        assertTrue("per Wound it adds to a hand" in text, "counts Wounds added to a hand: $text")
    }

    @Test
    fun `Physical Resistance halves physical Attacks`() {
        val text = assertNotNull(token(resistances = setOf(AttackElement.PHYSICAL)).line("Physical Resistance"))

        assertEquals("Physical Attacks are halved.", text)
    }

    @Test
    fun `Fire and Ice Resistance also ignore non-Attack effects of their card colour`() {
        val t = token(resistances = setOf(AttackElement.FIRE, AttackElement.ICE))

        val fire = assertNotNull(t.line("Fire Resistance"))
        assertTrue("Fire Attacks" in fire && "halved" in fire, fire)
        assertTrue("red" in fire && "non-Attack" in fire, "ignores non-Attack effects of red: $fire")

        val ice = assertNotNull(t.line("Ice Resistance"))
        assertTrue("Ice Attacks" in ice && "halved" in ice, ice)
        assertTrue("blue" in ice && "non-Attack" in ice, "ignores non-Attack effects of blue: $ice")
    }

    @Test
    fun `Cold Fire is halved only when the token has both Fire and Ice Resistance`() {
        val both = token(resistances = setOf(AttackElement.FIRE, AttackElement.ICE))
        val coldFire = both.abilityLines().map { it.second }.filter { "Cold Fire" in it }
        assertEquals(1, coldFire.size, "exactly one line should mention Cold Fire: ${both.abilityLines()}")
        assertTrue("halved" in coldFire.single(), coldFire.single())

        val fireOnly = token(resistances = setOf(AttackElement.FIRE))
        assertTrue(fireOnly.abilityLines().none { "Cold Fire" in it.second }, "${fireOnly.abilityLines()}")
    }

    @Test
    fun `Defend raises the first attacked enemy's Armor until the end of the combat`() {
        val text = assertNotNull(token(defend = 2).line("Defend 2"))

        assertTrue("first enemy you attack this combat" in text, text)
        assertTrue("+2 Armor" in text, text)
    }

    @Test
    fun `Summon draws a token to fight in the summoner's place, then discards it for no Fame`() {
        val text = assertNotNull(token(attacks = listOf(EnemyAttack(summons = TokenPileId.BROWN))).line("Summon"))

        assertTrue("Block phase" in text, text)
        assertTrue("Brown" in text, text)
        assertTrue("in its place" in text, text)
        assertTrue("discard it" in text, text)
        assertTrue("no Fame" in text, text)
    }

    @Test
    fun `two identical Summon attacks show one line titled Summon x2`() {
        val summon = EnemyAttack(summons = TokenPileId.BROWN)
        val lines = token(attacks = listOf(summon, summon)).abilityLines()

        val titles = lines.map { it.first }
        assertEquals(listOf("Summon ×2", "Multiple Attacks"), titles)
        assertNull(lines.firstOrNull { it.first == "Summon" }, "no un-merged Summon line: $lines")
        assertTrue("Brown" in lines.first().second, lines.first().second)
    }

    @Test
    fun `Multiple Attacks appears only for tokens with more than one attack`() {
        val multi = token(attacks = listOf(EnemyAttack(value = 3), EnemyAttack(value = 4, element = AttackElement.FIRE)))
        val text = assertNotNull(multi.line("Multiple Attacks"))
        assertTrue("separately" in text, "each attack is handled separately: $text")
        assertTrue("Preventing its attack stops all" in text, "preventing the enemy's attack stops all of them: $text")
        assertTrue("blocked only if all are" in text, "successfully blocked only if all are: $text")

        assertNull(token().line("Multiple Attacks"))
    }

    @Test
    fun `a token with no abilities has no lines`() {
        assertTrue(token().abilityLines().isEmpty())
    }
}
