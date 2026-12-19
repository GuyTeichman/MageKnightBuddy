package com.guyteichman.mageknightbuddy.ui.settings

import kotlin.test.Test
import kotlin.test.assertEquals

/** Issue #422: the backup confirmation says so when games this build can't read were left out. */
class BackupDoneMessageTest {
    @Test
    fun `message is unchanged when nothing was left out`() {
        assertEquals("Backed up 3 games", backupDoneMessage(backedUp = 3, leftOut = 0))
        assertEquals("Backed up 1 game", backupDoneMessage(backedUp = 1, leftOut = 0))
        assertEquals("Backed up 0 games", backupDoneMessage(backedUp = 0, leftOut = 0))
    }

    @Test
    fun `one game left out is reported in the singular`() {
        assertEquals(
            "Backed up 3 games. 1 game this version can't read was left out.",
            backupDoneMessage(backedUp = 3, leftOut = 1),
        )
    }

    @Test
    fun `several games left out are reported in the plural`() {
        assertEquals(
            "Backed up 1 game. 2 games this version can't read were left out.",
            backupDoneMessage(backedUp = 1, leftOut = 2),
        )
    }
}
