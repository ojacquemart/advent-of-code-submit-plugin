package com.github.ojacquemart.adventofcode.plugin.calendar

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class AdventYearTest {

    @Test
    fun `before December the current event is the previous year`() {
        assertEquals(2025, CalendarDataProvider.adventYear(LocalDate.of(2026, 11, 25)))
        assertEquals(2025, CalendarDataProvider.adventYear(LocalDate.of(2026, 1, 3)))
    }

    @Test
    fun `from December the current event is this year`() {
        assertEquals(2026, CalendarDataProvider.adventYear(LocalDate.of(2026, 12, 1)))
        assertEquals(2026, CalendarDataProvider.adventYear(LocalDate.of(2026, 12, 31)))
    }

}
