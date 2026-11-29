package com.github.ojacquemart.adventofcode.plugin

import com.github.ojacquemart.adventofcode.plugin.calendar.CalendarDataProvider
import com.intellij.notification.NotificationType

data class Answer(
    val yearDay: YearDay,
    val answer: String,
    val level: String? = null,
) {

    data class YearDay(
        val year: Int? = CalendarDataProvider.adventYear(),
        val day: Int?,
    ) {

        override fun toString(): String = "$year - Day $day"

        companion object {
            private const val COMMAND_LINE_SEPARATOR = " "
            private const val PACKAGE_CLASS_SEPARATOR = "."
            private const val MAX_DAY = 25

            fun fromActionEvent(path: String): YearDay? {
                val fileName = path.substringAfterLast('/')
                val maybeYearPath = path.substringBeforeLast('/').substringAfterLast('/')

                return extractInt(fileName)?.let { day ->
                    YearDay(extractInt(maybeYearPath) ?: CalendarDataProvider.adventYear(), day)
                }
            }

            /**
             * Derives the year and day from a fully qualified main class such as `aoc.y2024.Day05Kt`:
             * the day comes from the class name, the year from the nearest package segment holding a plausible year,
             * defaulting to the current event year (e.g. `Day05` alone; see [CalendarDataProvider.adventYear]).
             */
            fun fromMainClass(mainClass: String): YearDay? {
                val segments = mainClass.split(PACKAGE_CLASS_SEPARATOR)
                val day = extractInt(segments.last())?.takeIf { it in 1..MAX_DAY } ?: return null
                val year = segments.dropLast(1)
                    .asReversed()
                    .firstNotNullOfOrNull { segment -> extractInt(segment)?.takeIf { it >= Aoc.FIRST_YEAR } }

                return YearDay(year ?: CalendarDataProvider.adventYear(), day)
            }

            fun fromCommandLine(commandLine: String): YearDay {
                val maybePackageAndClass = commandLine
                    .substringAfterLast(COMMAND_LINE_SEPARATOR)
                    .split(PACKAGE_CLASS_SEPARATOR)

                return when (maybePackageAndClass.size) {
                    // no package, we assume it's the current event year
                    1 -> YearDay(CalendarDataProvider.adventYear(), extractInt(maybePackageAndClass[0]))
                    // both year and day are provided
                    else -> YearDay(extractInt(maybePackageAndClass[0]), extractInt(maybePackageAndClass[1]))
                }
            }

            private fun extractInt(value: String): Int? {
                val regex = Regex("""\d+""")
                val matchResult = regex.find(value)

                return matchResult?.value?.toInt()
            }

        }

    }

    enum class Level(val level: String) {
        PART_1("1"),
        PART_2("2"),
    }

    class Feedback(
        val message: String,
    ) {
        companion object {
            private const val INCORRECT_ANSWER_PATTERN = "That's not the right answer"
            private const val THROTTLED_PATTERN = "You gave an answer too recently"
            private const val CORRECT_ANSWER_PATTERN = "That's the right answer"
        }

        /** Whether Advent of Code accepted the answer, i.e. a star was earned. */
        val isCorrect: Boolean
            get() = message.contains(CORRECT_ANSWER_PATTERN)

        fun getNotificationType() =
            if (message.contains(INCORRECT_ANSWER_PATTERN)) NotificationType.ERROR
            else if (message.contains(THROTTLED_PATTERN)) NotificationType.WARNING
            else NotificationType.INFORMATION
    }

}
