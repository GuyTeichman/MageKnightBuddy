package com.guyteichman.mageknightbuddy.ui.help

import com.guyteichman.mageknightbuddy.domain.Scenario
import com.guyteichman.mageknightbuddy.domain.ScoresRoundsFinishedEarly
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class FieldHelpTest {

    @Test
    fun `parseFieldHelp reads text and source for each key`() {
        val json = """
            {
              "Fame": {
                "text": "Your Fame total.",
                "source": "Solo Conquest scoring, rulebook p.19"
              },
              "Greatest Knowledge": {
                "text": "2 Fame per Spell, 1 Fame per Advanced Action.",
                "source": "Standard Achievements Scoring, rulebook p.15"
              }
            }
        """.trimIndent()

        val result = parseFieldHelp(json)

        assertEquals(2, result.size)
        assertEquals(FieldHelp("Your Fame total.", "Solo Conquest scoring, rulebook p.19"), result["Fame"])
        assertEquals(
            FieldHelp("2 Fame per Spell, 1 Fame per Advanced Action.", "Standard Achievements Scoring, rulebook p.15"),
            result["Greatest Knowledge"],
        )
    }

    @Test
    fun `every scenario with a Round limit has its own Rounds Finished Early help naming that limit`() {
        // Issue #393: the shared wizard page looks up "<displayName>: Rounds Finished Early", so a
        // scenario missing from field_help.json would show an empty help dialog.
        val help = parseFieldHelp(File("src/main/assets/field_help.json").readText())

        Scenario.entries.filterIsInstance<ScoresRoundsFinishedEarly>().forEach { rules ->
            val name = (rules as Scenario).displayName
            val entry = assertNotNull(help["$name: Rounds Finished Early"], name)
            assertTrue("${rules.roundLimit}-Round limit" in entry.text, "$name: ${entry.text}")
        }
    }
}
