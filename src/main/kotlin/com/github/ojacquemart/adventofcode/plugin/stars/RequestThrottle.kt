package com.github.ojacquemart.adventofcode.plugin.stars

import java.time.Duration
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap

/**
 * Allows one request per key (e.g. a page) within [minInterval].
 * Advent of Code asks automated tools to limit their requests; a failed request still uses its slot.
 */
class RequestThrottle(
    private val minInterval: Duration,
    private val clock: () -> Instant = Instant::now,
) {

    private val lastRequests = ConcurrentHashMap<String, Instant>()

    /** Returns whether a request for [key] may be sent now, and if so records it. */
    fun tryAcquire(key: String): Boolean {
        val now = clock()
        var acquired = false

        lastRequests.compute(key) { _, previous ->
            if (previous == null || Duration.between(previous, now) >= minInterval) {
                acquired = true
                now
            } else {
                previous
            }
        }

        return acquired
    }

}
