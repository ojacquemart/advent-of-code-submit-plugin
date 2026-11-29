package com.github.ojacquemart.adventofcode.plugin.stars

import com.github.ojacquemart.adventofcode.plugin.Answer
import com.github.ojacquemart.adventofcode.plugin.Aoc
import com.github.ojacquemart.adventofcode.plugin.Messages
import com.github.ojacquemart.adventofcode.plugin.calendar.CalendarDataProvider
import com.github.ojacquemart.adventofcode.plugin.http.AocHttp
import com.github.ojacquemart.adventofcode.plugin.http.CredentialsManager
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.project.Project
import com.intellij.platform.ide.progress.withBackgroundProgress
import com.intellij.util.messages.Topic
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Duration
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.cancellation.CancellationException

/**
 * The user's stars, kept in memory for the IDE session.
 *
 * Pages are only fetched on an explicit user action and each page at most once per [THROTTLE_INTERVAL],
 * as Advent of Code asks of automated tools. Accepted answers update the cache without any request.
 * Fetch failures are logged only: stars are decorative.
 */
@Service(Service.Level.APP)
class StarsService(private val cs: CoroutineScope) {

    fun interface StarsListener {
        fun starsChanged()
    }

    companion object {
        private val LOGGER = logger<StarsService>()

        val THROTTLE_INTERVAL: Duration = Duration.ofMinutes(15)

        @Topic.AppLevel
        val TOPIC: Topic<StarsListener> = Topic.create("Advent of Code stars", StarsListener::class.java)

        val instance: StarsService
            get() = service()

        private const val EVENTS_PAGE = "events"
    }

    private val throttle = RequestThrottle(THROTTLE_INTERVAL)

    /** Year → star total from the events page. */
    private val eventTotals = ConcurrentHashMap<Int, Int>()

    /** Year → (day → stars) from the year calendar pages. */
    private val calendars = ConcurrentHashMap<Int, Map<Int, Int>>()

    fun dayStars(year: Int, day: Int): Int? = calendars[year]?.get(day)

    /** Sum of the day stars when the calendar is known (most accurate), otherwise the events page total. */
    fun yearTotal(year: Int): Int? = calendars[year]?.values?.sum() ?: eventTotals[year]

    /** Toolbar refresh: totals of every year plus the day stars of the current event. */
    fun refresh(project: Project) =
        fetch(project, listOf(EVENTS_PAGE, CalendarDataProvider.adventYear().toString()))

    /** Day stars of one year, from the tree context menu. */
    fun refreshYear(project: Project, year: Int) = fetch(project, listOf(year.toString()))

    /** An accepted answer for [level] earns that star: update the cache locally, no request needed. */
    fun recordAcceptedAnswer(yearDay: Answer.YearDay, level: String?) {
        val year = yearDay.year ?: return
        val day = yearDay.day ?: return
        val stars = level?.toIntOrNull() ?: return

        val calendar = calendars[year]
        when {
            calendar != null -> calendars[year] = calendar + (day to maxOf(stars, calendar[day] ?: 0))
            eventTotals.containsKey(year) -> eventTotals.merge(year, 1, Int::plus)
            else -> return
        }
        publish()
    }

    private fun fetch(project: Project, pages: List<String>) {
        if (!CredentialsManager.instance.isLoggedIn) return notify(project, "stars.not.logged.in")

        val allowed = pages.filter { throttle.tryAcquire(it) }
        if (allowed.isEmpty()) return notify(project, "stars.throttled")

        cs.launch {
            withBackgroundProgress(project, Messages.message("stars.progress")) {
                allowed.forEach { page -> load(page) }
            }
            publish()
        }
    }

    private suspend fun load(page: String) {
        try {
            val html = withContext(Dispatchers.IO) { AocHttp.get(page) }

            if (page == EVENTS_PAGE) {
                eventTotals.putAll(StarsParser.parseEvents(html, CalendarDataProvider.adventYear()))
            } else {
                StarsParser.parseCalendar(html).takeIf { it.isNotEmpty() }?.let { calendars[page.toInt()] = it }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LOGGER.warn("Could not load the Advent of Code stars from /$page", e)
        }
    }

    private fun publish() {
        ApplicationManager.getApplication().messageBus.syncPublisher(TOPIC).starsChanged()
    }

    private fun notify(project: Project, key: String) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup(Aoc.ID)
            .createNotification(Messages.message("stars.notification.title"), Messages.message(key), NotificationType.INFORMATION)
            .notify(project)
    }

}
