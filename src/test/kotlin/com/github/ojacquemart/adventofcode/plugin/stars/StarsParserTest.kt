package com.github.ojacquemart.adventofcode.plugin.stars

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Markup reduced from adventofcode.com: the calendar art is omitted, the structure and classes are kept. */
class StarsParserTest {

    private fun day(year: Int, day: Int, extraClass: String = "") =
        """<a aria-label="Day $day" href="/$year/day/$day" class="calendar-day$day $extraClass">""" +
            """<span class="calendar-day">$day</span> <span class="calendar-mark-complete">*</span>""" +
            """<span class="calendar-mark-verycomplete">*</span></a>"""

    private fun calendar(preClass: String, vararg days: String) =
        """<html><body><main><pre class="$preClass">${days.joinToString("\n")}</pre></main></body></html>"""

    @Test
    fun `reads zero, one and two stars per day`() {
        val html = calendar(
            "calendar",
            day(2024, 1, "calendar-verycomplete"),
            day(2024, 2, "calendar-complete"),
            day(2024, 3),
        )

        assertEquals(mapOf(1 to 2, 2 to 1, 3 to 0), StarsParser.parseCalendar(html))
    }

    @Test
    fun `a perfect calendar has two stars on every day`() {
        val html = calendar("calendar calendar-perfect", day(2023, 1), day(2023, 2))

        assertEquals(mapOf(1 to 2, 2 to 2), StarsParser.parseCalendar(html))
    }

    @Test
    fun `a logged-out calendar shows no stars`() {
        val html = calendar("calendar calendar-beckon", day(2025, 1), day(2025, 12))

        assertEquals(mapOf(1 to 0, 12 to 0), StarsParser.parseCalendar(html))
    }

    @Test
    fun `a page without calendar yields nothing`() {
        assertTrue(StarsParser.parseCalendar("<html><body>Please log in</body></html>").isEmpty())
    }

    @Test
    fun `reads year totals and maps the current event link`() {
        val html = """
            <main>
            <div class="eventlist-event"><a href="/">[2025]</a> <span class="star-count">12*</span></div>
            <div class="eventlist-event"><a href="/2024">[2024]</a> <span class="star-count">34*</span></div>
            <div class="eventlist-event"><a href="/2015">[2015]</a>          </div>
            </main>
        """.trimIndent()

        assertEquals(mapOf(2025 to 12, 2024 to 34), StarsParser.parseEvents(html, currentYear = 2025))
    }

}
