package com.github.ojacquemart.adventofcode.plugin.calendar

import com.github.ojacquemart.adventofcode.plugin.Aoc
import java.time.LocalDate
import java.time.Month

object CalendarDataProvider {

    data class YearHolder(val year: Int, val days: List<DayHolder>)
    data class DayHolder(val day: Int, val inFuture: Boolean)

    /**
     * The year of the latest event that has started: puzzles unlock in December, New York time,
     * so until then the current event is the previous year's.
     */
    fun adventYear(today: LocalDate = LocalDate.now(Aoc.NY_TIMEZONE_ID)): Int =
        if (today.month == Month.DECEMBER) today.year else today.year - 1

    fun getYears(): List<YearHolder> {
        val now = LocalDate.now(Aoc.NY_TIMEZONE_ID)
        val isDecember = now.month == Month.DECEMBER
        val adventYear = adventYear(now)
        val currentDay = now.dayOfMonth

        val isDayInFuture = { year: Int, day: Int ->
            year == adventYear && isDecember && day > currentDay
        }

        val getDays = { year: Int ->
            val days = when {
                year >= Aoc.FIRST_YEAR_12_DAYS -> Aoc.DAYS_12_DAYS_YEAR
                else -> Aoc.DAYS
            }

            days.map { day -> DayHolder(day, isDayInFuture(year, day)) }
        }

        return (adventYear downTo Aoc.FIRST_YEAR)
            .map { year -> YearHolder(year, getDays(year)) }
    }

}
