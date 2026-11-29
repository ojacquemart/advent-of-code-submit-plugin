package com.github.ojacquemart.adventofcode.plugin.execution

import com.github.ojacquemart.adventofcode.plugin.Answer.YearDay
import com.github.ojacquemart.adventofcode.plugin.calendar.CalendarDataProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class YearDayFromMainClassTest {

    @Test
    fun `reads year and day from a two-segment class`() {
        assertEquals(YearDay(2024, 1), YearDay.fromMainClass("year2024.Day1"))
    }

    @Test
    fun `reads year and day from a deep package`() {
        assertEquals(YearDay(2024, 5), YearDay.fromMainClass("com.example.aoc.y2024.Day05"))
    }

    @Test
    fun `reads day from a Kotlin file facade class`() {
        assertEquals(YearDay(2023, 12), YearDay.fromMainClass("aoc.y2023.Day12Kt"))
    }

    @Test
    fun `skips package numbers that are not a year`() {
        assertEquals(YearDay(2022, 3), YearDay.fromMainClass("aoc.y2022.v2.Day03"))
    }

    @Test
    fun `defaults to the current event year without a year package`() {
        assertEquals(YearDay(CalendarDataProvider.adventYear(), 24), YearDay.fromMainClass("Day24"))
    }

    @Test
    fun `returns null when the class has no day`() {
        assertNull(YearDay.fromMainClass("aoc.y2024.MainKt"))
    }

    @Test
    fun `returns null when the day is out of range`() {
        assertNull(YearDay.fromMainClass("aoc.y2024.Day99"))
    }

}
