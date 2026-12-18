package com.guyteichman.mageknightbuddy.domain

import kotlin.test.Test
import kotlin.test.assertEquals

class KnightTest {

    @Test
    fun `pickerOrder lists every Knight alphabetically by displayName`() {
        // Written out by hand rather than derived via sortedBy, so a wrong sort key can't agree with itself.
        assertEquals(
            listOf(
                Knight.ARYTHEA,
                Knight.BRAEVALAR,
                Knight.CORAL,
                Knight.GOLDYX,
                Knight.KRANG,
                Knight.NOROWAS,
                Knight.TOVAK,
                Knight.WOLFHAWK,
            ),
            Knight.pickerOrder,
        )
    }

    @Test
    fun `default is the first Knight in the alphabetical picker, Arythea (issue 122)`() {
        assertEquals(Knight.ARYTHEA, Knight.default)
        assertEquals(Knight.pickerOrder.first(), Knight.default)
    }
}
