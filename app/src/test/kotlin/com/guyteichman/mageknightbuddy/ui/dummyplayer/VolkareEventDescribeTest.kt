package com.guyteichman.mageknightbuddy.ui.dummyplayer

import com.guyteichman.mageknightbuddy.domain.CardColor
import com.guyteichman.mageknightbuddy.domain.ManaColor
import com.guyteichman.mageknightbuddy.domain.Scenario
import com.guyteichman.mageknightbuddy.domain.VolkareCard
import com.guyteichman.mageknightbuddy.domain.VolkareEvent
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Covers [VolkareEvent.describe]'s full branch matrix (Return vs. Quest, Action vs. Spell, Wound
 * vs. non-Wound, City Revealed on/off, red vs. every other color) against the exact rulebook text
 * in `docs/rules/volkares-return.md`/`volkares-quest.md`'s "Course of the Game" sections - this is
 * the app's most branch-heavy hand-written prose logic, so it's worth pinning down directly rather
 * than only exercising it indirectly through the emulator.
 */
class VolkareEventDescribeTest {

    @Test
    fun `RoundStarted describes the deck as drawn once, never reshuffled`() {
        // A non-turn event is passed turnInRound = null, so its meta stays plain "Round N" (issue #270).
        val text = VolkareEvent.RoundStarted(round = 3).describe(Scenario.VolkaresReturn, turnInRound = null)

        assertEquals("◆", text.icon)
        assertEquals("Round 3", text.meta)
        assertEquals(
            listOf(VolkareDescriptionSpan.Words("Volkare's deck is drawn once and never reshuffled.")),
            text.description,
        )
    }

    @Test
    fun `Wound in Volkares Return says he recruits the rolled mana color's unit`() {
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.Wound, cityRevealed = false, manaRoll = ManaColor.GOLD)

        val text = event.describe(Scenario.VolkaresReturn, turnInRound = 1)

        assertEquals("✚", text.icon)
        // A revealed card is a turn-start, so its meta names the turn (issue #270).
        assertEquals("Round 1 · Turn 1", text.meta)
        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Volkare rests and recruits the "),
                VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
                VolkareDescriptionSpan.Words(" Gold unit."),
            ),
            text.description,
        )
    }

    @Test
    fun `Wound in Volkares Quest says he scares off the rolled mana color's unit, not recruits`() {
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.Wound, cityRevealed = false, manaRoll = ManaColor.BLACK)

        val text = event.describe(Scenario.VolkaresQuest, turnInRound = 1)

        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Volkare rests and scares off the "),
                VolkareDescriptionSpan.ManaDot(ManaColor.BLACK),
                VolkareDescriptionSpan.Words(" Black unit."),
            ),
            text.description,
        )
    }

    @Test
    fun `non-red Basic Action in Volkares Return, city not revealed, moves once and rerolls`() {
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.BasicAction(CardColor.GREEN), cityRevealed = false)

        val text = event.describe(Scenario.VolkaresReturn, turnInRound = 1)

        assertEquals("Action revealed", text.title)
        assertEquals("▶", text.icon)
        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Revealed "),
                VolkareDescriptionSpan.ColorDot(CardColor.GREEN),
                VolkareDescriptionSpan.Words(" Green - "),
                VolkareDescriptionSpan.Words("reroll "),
                VolkareDescriptionSpan.ManaDot(ManaColor.GREEN),
                VolkareDescriptionSpan.Words("\u00A0Green/"),
                VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
                VolkareDescriptionSpan.Words("\u00A0Gold die"),
                VolkareDescriptionSpan.Words("; move 1 this way."),
            ),
            text.description,
        )
    }

    @Test
    fun `non-red Competitive Spell in Volkares Return, city not revealed, moves twice`() {
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.CompetitiveSpell(CardColor.BLUE), cityRevealed = false)

        val text = event.describe(Scenario.VolkaresReturn, turnInRound = 1)

        assertEquals("Spell revealed", text.title)
        assertEquals("✦", text.icon)
        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Revealed "),
                VolkareDescriptionSpan.ColorDot(CardColor.BLUE),
                VolkareDescriptionSpan.Words(" Blue - "),
                VolkareDescriptionSpan.Words("reroll "),
                VolkareDescriptionSpan.ManaDot(ManaColor.BLUE),
                VolkareDescriptionSpan.Words("\u00A0Blue/"),
                VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
                VolkareDescriptionSpan.Words("\u00A0Gold die"),
                VolkareDescriptionSpan.Words("; move 2 this way."),
            ),
            text.description,
        )
    }

    @Test
    fun `red Basic Action in Volkares Return, city not revealed, attacks the nearest Mage Knight and still rerolls a Source die`() {
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.BasicAction(CardColor.RED), cityRevealed = false)

        val text = event.describe(Scenario.VolkaresReturn, turnInRound = 1)

        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Revealed "),
                VolkareDescriptionSpan.ColorDot(CardColor.RED),
                VolkareDescriptionSpan.Words(" Red - "),
                VolkareDescriptionSpan.Words("no move; attack top-Fame adjacent Knight; "),
                VolkareDescriptionSpan.Words("reroll "),
                VolkareDescriptionSpan.ManaDot(ManaColor.RED),
                VolkareDescriptionSpan.Words("\u00A0Red/"),
                VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
                VolkareDescriptionSpan.Words("\u00A0Gold die"),
                VolkareDescriptionSpan.Words("."),
            ),
            text.description,
        )
    }

    @Test
    fun `red Competitive Spell in Volkares Return, city not revealed, gets the two-spaces-away nuance and one Source die reroll`() {
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.CompetitiveSpell(CardColor.RED), cityRevealed = false)

        val text = event.describe(Scenario.VolkaresReturn, turnInRound = 1)

        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Revealed "),
                VolkareDescriptionSpan.ColorDot(CardColor.RED),
                VolkareDescriptionSpan.Words(" Red - "),
                VolkareDescriptionSpan.Words("no move; attack top-Fame Knight adjacent, else 2 away, then return; "),
                VolkareDescriptionSpan.Words("reroll "),
                VolkareDescriptionSpan.ManaDot(ManaColor.RED),
                VolkareDescriptionSpan.Words("\u00A0Red/"),
                VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
                VolkareDescriptionSpan.Words("\u00A0Gold die"),
                VolkareDescriptionSpan.Words("."),
            ),
            text.description,
        )
    }

    @Test
    fun `red Basic Action in Volkares Quest attacks adjacent Mage Knights and still rerolls a Source die`() {
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.BasicAction(CardColor.RED), cityRevealed = false)

        val text = event.describe(Scenario.VolkaresQuest, turnInRound = 1)

        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Revealed "),
                VolkareDescriptionSpan.ColorDot(CardColor.RED),
                VolkareDescriptionSpan.Words(" Red - "),
                VolkareDescriptionSpan.Words("no move; attack top-Fame adjacent Knight; "),
                VolkareDescriptionSpan.Words("reroll "),
                VolkareDescriptionSpan.ManaDot(ManaColor.RED),
                VolkareDescriptionSpan.Words("\u00A0Red/"),
                VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
                VolkareDescriptionSpan.Words("\u00A0Gold die"),
                VolkareDescriptionSpan.Words("."),
            ),
            text.description,
        )
    }

    @Test
    fun `red Competitive Spell in Volkares Quest gets the same two-spaces-away nuance as Volkares Return`() {
        // Expansion Rule Books p.16 (Volkare's Quest): a red Spell works like a red Action, but if
        // no one is adjacent Volkare looks two spaces away, and returns to his space after combat.
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.CompetitiveSpell(CardColor.RED), cityRevealed = false)

        val text = event.describe(Scenario.VolkaresQuest, turnInRound = 1)

        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Revealed "),
                VolkareDescriptionSpan.ColorDot(CardColor.RED),
                VolkareDescriptionSpan.Words(" Red - "),
                VolkareDescriptionSpan.Words("no move; attack top-Fame Knight adjacent, else 2 away, then return; "),
                VolkareDescriptionSpan.Words("reroll "),
                VolkareDescriptionSpan.ManaDot(ManaColor.RED),
                VolkareDescriptionSpan.Words("\u00A0Red/"),
                VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
                VolkareDescriptionSpan.Words("\u00A0Gold die"),
                VolkareDescriptionSpan.Words("."),
            ),
            text.description,
        )
    }

    @Test
    fun `non-red Basic Action in Volkares Quest rerolls the card-color die and moves one space in the card direction`() {
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.BasicAction(CardColor.WHITE), cityRevealed = false)

        val text = event.describe(Scenario.VolkaresQuest, turnInRound = 1)

        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Revealed "),
                VolkareDescriptionSpan.ColorDot(CardColor.WHITE),
                VolkareDescriptionSpan.Words(" White - "),
                VolkareDescriptionSpan.Words("reroll "),
                VolkareDescriptionSpan.ManaDot(ManaColor.WHITE),
                VolkareDescriptionSpan.Words("\u00A0White/"),
                VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
                VolkareDescriptionSpan.Words("\u00A0Gold die"),
                VolkareDescriptionSpan.Words("; move 1 this way."),
            ),
            text.description,
        )
    }

    @Test
    fun `non-red Competitive Spell in Volkares Quest rerolls one die and moves twice`() {
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.CompetitiveSpell(CardColor.GREEN), cityRevealed = false)

        val text = event.describe(Scenario.VolkaresQuest, turnInRound = 1)

        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Revealed "),
                VolkareDescriptionSpan.ColorDot(CardColor.GREEN),
                VolkareDescriptionSpan.Words(" Green - "),
                VolkareDescriptionSpan.Words("reroll "),
                VolkareDescriptionSpan.ManaDot(ManaColor.GREEN),
                VolkareDescriptionSpan.Words("\u00A0Green/"),
                VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
                VolkareDescriptionSpan.Words("\u00A0Gold die"),
                VolkareDescriptionSpan.Words("; move 2 this way."),
            ),
            text.description,
        )
    }

    @Test
    fun `once City Revealed, a non-red Basic Action in Volkares Return advances toward the city instead of exploring`() {
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.BasicAction(CardColor.BLUE), cityRevealed = true)

        val text = event.describe(Scenario.VolkaresReturn, turnInRound = 1)

        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Revealed "),
                VolkareDescriptionSpan.ColorDot(CardColor.BLUE),
                VolkareDescriptionSpan.Words(" Blue - "),
                VolkareDescriptionSpan.Words("reroll "),
                VolkareDescriptionSpan.ManaDot(ManaColor.BLUE),
                VolkareDescriptionSpan.Words("\u00A0Blue/"),
                VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
                VolkareDescriptionSpan.Words("\u00A0Gold die"),
                VolkareDescriptionSpan.Words("; move 1 toward the city. Next to it: Battle for the City."),
            ),
            text.description,
        )
    }

    @Test
    fun `once City Revealed, red also advances toward the city in Volkares Return - it no longer triggers an attack`() {
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.BasicAction(CardColor.RED), cityRevealed = true)

        val text = event.describe(Scenario.VolkaresReturn, turnInRound = 1)

        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Revealed "),
                VolkareDescriptionSpan.ColorDot(CardColor.RED),
                VolkareDescriptionSpan.Words(" Red - "),
                VolkareDescriptionSpan.Words("reroll "),
                VolkareDescriptionSpan.ManaDot(ManaColor.RED),
                VolkareDescriptionSpan.Words("\u00A0Red/"),
                VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
                VolkareDescriptionSpan.Words("\u00A0Gold die"),
                VolkareDescriptionSpan.Words("; move 1 toward the city. Next to it: Battle for the City."),
            ),
            text.description,
        )
    }

    @Test
    fun `City Revealed on a Competitive Spell in Volkares Return advances him twice toward the city`() {
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.CompetitiveSpell(CardColor.WHITE), cityRevealed = true)

        val text = event.describe(Scenario.VolkaresReturn, turnInRound = 1)

        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Revealed "),
                VolkareDescriptionSpan.ColorDot(CardColor.WHITE),
                VolkareDescriptionSpan.Words(" White - "),
                VolkareDescriptionSpan.Words("reroll "),
                VolkareDescriptionSpan.ManaDot(ManaColor.WHITE),
                VolkareDescriptionSpan.Words("\u00A0White/"),
                VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
                VolkareDescriptionSpan.Words("\u00A0Gold die"),
                VolkareDescriptionSpan.Words("; move 2 toward the city. Next to it: Battle for the City."),
            ),
            text.description,
        )
    }

    @Test
    fun `Volkares Quest ignores cityRevealed entirely - a card with it set true still reads as Exploring-phase Quest text`() {
        // cityRevealed is always false in practice for Quest sessions (see CONTEXT.md's "City
        // Revealed" entry), but describe() itself should still key off scenario, not the flag, for
        // Quest cards - this pins that down even if the flag were ever true by mistake.
        val event = VolkareEvent.CardRevealed(round = 1, card = VolkareCard.BasicAction(CardColor.GREEN), cityRevealed = true)

        val text = event.describe(Scenario.VolkaresQuest, turnInRound = 1)

        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Revealed "),
                VolkareDescriptionSpan.ColorDot(CardColor.GREEN),
                VolkareDescriptionSpan.Words(" Green - "),
                VolkareDescriptionSpan.Words("reroll "),
                VolkareDescriptionSpan.ManaDot(ManaColor.GREEN),
                VolkareDescriptionSpan.Words("\u00A0Green/"),
                VolkareDescriptionSpan.ManaDot(ManaColor.GOLD),
                VolkareDescriptionSpan.Words("\u00A0Gold die"),
                VolkareDescriptionSpan.Words("; move 1 this way."),
            ),
            text.description,
        )
    }

    @Test
    fun `Frenzy before City Revealed moves twice as a blue Spell, with no Source die reroll`() {
        // Frenzy is a turn-start (VolkareSession.turnInRound counts it), so its meta names the turn.
        val text = VolkareEvent.Frenzy(round = 4, cityRevealed = false).describe(Scenario.VolkaresReturn, turnInRound = 2)

        assertEquals("⚡", text.icon)
        assertEquals("Round 4 · Turn 2", text.meta)
        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words("Deck empty: move twice in the "),
                VolkareDescriptionSpan.ColorDot(CardColor.BLUE),
                VolkareDescriptionSpan.Words(" Blue direction. No dice are rerolled."),
            ),
            text.description,
        )
    }

    @Test
    fun `Frenzy once City Revealed moves twice toward the city, with no Source die reroll`() {
        // A Spell after City Revealed heads for the city whatever its color, so "as Blue" no longer
        // matters - docs/rules/volkares-return.md's "Frenzy" and "Race for the City".
        val text = VolkareEvent.Frenzy(round = 4, cityRevealed = true).describe(Scenario.VolkaresReturn, turnInRound = 2)

        assertEquals(
            listOf(VolkareDescriptionSpan.Words("Deck empty: move twice toward the city. No dice are rerolled. Next to it: Battle for the City.")),
            text.description,
        )
    }

    @Test
    fun `RoundEnded describes the Tactic draft as resolved, not as a no-op`() {
        val text = VolkareEvent.RoundEnded(round = 2).describe(Scenario.VolkaresReturn, turnInRound = null)

        assertEquals("⚑", text.icon)
        assertEquals("Round 2", text.meta)
        assertEquals(
            listOf(VolkareDescriptionSpan.Words("Volkare's deck doesn't reshuffle, but this Round's Tactic picks are now resolved for the next draft.")),
            text.description,
        )
    }

    @Test
    fun `TacticPicked describes the player's pick as You and Volkare's own pick as Volkare`() {
        val playerPick = VolkareEvent.TacticPicked(round = 3, isDay = true, card = 4, pickedByPlayer = true).describe(Scenario.VolkaresReturn, turnInRound = null)
        val volkarePick = VolkareEvent.TacticPicked(round = 3, isDay = false, card = 2, pickedByPlayer = false).describe(Scenario.VolkaresReturn, turnInRound = null)

        assertEquals("◇", playerPick.icon)
        assertEquals(listOf(VolkareDescriptionSpan.Words("You picked Day Tactic 4.")), playerPick.description)
        assertEquals(listOf(VolkareDescriptionSpan.Words("Volkare picked Night Tactic 2.")), volkarePick.description)
    }

    @Test
    fun `QuestLost describes the last movement card as his final move into the portal`() {
        // QuestLost shares its turn with the paired reveal, so it's never a turn-start of its own -
        // it gets turnInRound = null and stays plain "Round N" (issue #270).
        val text = VolkareEvent.QuestLost(round = 5).describe(Scenario.VolkaresQuest, turnInRound = null)

        assertEquals("☠", text.icon)
        assertEquals("Round 5", text.meta)
        assertEquals("Volkare reached the portal", text.title)
        assertEquals(
            listOf(
                VolkareDescriptionSpan.Words(
                    "That was the last card that could still move Volkare toward the portal, so his final move takes him into the portal. " +
                        "You lost this scenario.",
                ),
            ),
            text.description,
        )
    }
}
