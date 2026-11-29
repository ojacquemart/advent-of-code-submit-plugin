package com.github.ojacquemart.adventofcode.plugin.stars

import org.jsoup.Jsoup

/**
 * Reads the logged-in user's stars from adventofcode.com pages.
 *
 * - Calendar (`/<year>`): each day is `a.calendar-dayN[href=/<year>/day/N]`; class `calendar-complete` means one star,
 *   `calendar-verycomplete` two, and `pre.calendar.calendar-perfect` means every star of the year.
 * - Events (`/events`): each year is a `div.eventlist-event` linking to `/<year>` (the current event links to `/`),
 *   with the year total in `span.star-count` such as `34*`.
 */
object StarsParser {

    private val DAY_HREF = Regex("""/\d+/day/(\d+)$""")
    private val YEAR_HREF = Regex("""^/(\d{4})$""")
    private val DIGITS = Regex("""\d+""")

    /** Stars per day (0, 1 or 2) for every day shown on a year calendar page. */
    fun parseCalendar(html: String): Map<Int, Int> {
        val calendar = Jsoup.parse(html).selectFirst("pre.calendar") ?: return emptyMap()
        val perfect = calendar.hasClass("calendar-perfect")

        return calendar.select("a[href]")
            .mapNotNull { link ->
                val day = DAY_HREF.find(link.attr("href"))?.groupValues?.get(1)?.toInt() ?: return@mapNotNull null
                val stars = when {
                    perfect || link.hasClass("calendar-verycomplete") -> 2
                    link.hasClass("calendar-complete") -> 1
                    else -> 0
                }

                day to stars
            }
            .toMap()
    }

    /** Star total per year on the events page; years without a star count are left out. */
    fun parseEvents(html: String, currentYear: Int): Map<Int, Int> =
        Jsoup.parse(html).select("div.eventlist-event")
            .mapNotNull { event ->
                val href = event.selectFirst("a[href]")?.attr("href") ?: return@mapNotNull null
                val year = if (href == "/") currentYear else YEAR_HREF.find(href)?.groupValues?.get(1)?.toInt()
                val stars = event.selectFirst("span.star-count")?.text()?.let { DIGITS.find(it)?.value?.toInt() }

                if (year == null || stars == null) null else year to stars
            }
            .toMap()

}
