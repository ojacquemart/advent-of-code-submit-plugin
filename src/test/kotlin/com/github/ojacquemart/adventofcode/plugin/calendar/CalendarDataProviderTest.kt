package com.github.ojacquemart.adventofcode.plugin.calendar

import com.github.ojacquemart.adventofcode.plugin.Aoc
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.time.LocalDate
import java.time.Month

class CalendarDataProviderTest : BasePlatformTestCase() {

    fun testYearsRunFromTheCurrentAdventYearDownToTheFirstOne() {
        val years = CalendarDataProvider.getYears()

        // Same clock as the provider: puzzles unlock at midnight New York time
        val today = LocalDate.now(Aoc.NY_TIMEZONE_ID)
        val adventYear = if (today.month == Month.DECEMBER) today.year else today.year - 1
        assertEquals(adventYear, years.first().year)
        assertEquals(Aoc.FIRST_YEAR, years.last().year)
    }

    fun testYearsFrom2025HaveTwelveDays() {
        val years = CalendarDataProvider.getYears().associateBy { it.year }

        assertEquals(25, years.getValue(2024).days.size)
        years[Aoc.FIRST_YEAR_12_DAYS]?.let { assertEquals(12, it.days.size) }
    }

}
