package com.guyteichman.mageknightbuddy.ui.enemypicker

import com.guyteichman.mageknightbuddy.domain.OffensiveAbility
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for the enemy info window's ability help text (issue #351). Expected wording is derived by
 * hand from the Ultimate Edition Rule Book p.10 (Assign Damage 6a) and the Quick Reference Sheet
 * p.2, not read off the implementation.
 */
class EnemyAbilityTextTest {

    @Test
    fun `Poison text covers both the Unit and the Hero case`() {
        val (title, text) = OffensiveAbility.POISON.describe()

        assertEquals("Poison", title)
        // Unit case: two Wounds on the Unit, so it must be healed twice.
        assertTrue("Unit" in text, "should mention the Unit case: $text")
        assertTrue("two Wounds" in text, "Unit gets two Wounds: $text")
        assertTrue("healed twice" in text, "Unit must be healed twice: $text")
        // Hero case: one extra Wound into the discard pile per Wound taken into hand.
        assertTrue("Hero" in text, "should mention the Hero case: $text")
        assertTrue("discard pile" in text, "Hero's extra Wound goes to the discard pile: $text")
    }
}
