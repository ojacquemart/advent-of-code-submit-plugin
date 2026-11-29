package com.github.ojacquemart.adventofcode.plugin.stars

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.Instant

class RequestThrottleTest {

    private var now = Instant.parse("2026-12-01T05:00:00Z")
    private val throttle = RequestThrottle(Duration.ofMinutes(15)) { now }

    @Test
    fun `allows the first request and blocks repeats within the interval`() {
        assertTrue(throttle.tryAcquire("2026"))

        now = now.plus(Duration.ofMinutes(14))
        assertFalse(throttle.tryAcquire("2026"))
    }

    @Test
    fun `allows a request again once the interval has passed`() {
        assertTrue(throttle.tryAcquire("2026"))

        now = now.plus(Duration.ofMinutes(15))
        assertTrue(throttle.tryAcquire("2026"))
    }

    @Test
    fun `throttles each key independently`() {
        assertTrue(throttle.tryAcquire("events"))
        assertTrue(throttle.tryAcquire("2026"))
        assertFalse(throttle.tryAcquire("events"))
    }

}
