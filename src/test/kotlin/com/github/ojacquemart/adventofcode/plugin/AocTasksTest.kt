package com.github.ojacquemart.adventofcode.plugin

import com.github.ojacquemart.adventofcode.plugin.AocTasks.Companion.describeFailure
import com.intellij.util.io.HttpRequests
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.UnknownHostException

class AocTasksTest {

    private fun httpError(status: Int) = HttpRequests.HttpStatusException("failed", status, "https://adventofcode.com")

    @Test
    fun `explains an expired session`() {
        listOf(400, 401, 403).forEach { status ->
            assertTrue(describeFailure(httpError(status)).contains("log in again"))
        }
    }

    @Test
    fun `explains a puzzle that is not unlocked yet`() {
        assertTrue(describeFailure(httpError(404)).contains("not be unlocked yet"))
    }

    @Test
    fun `reports other status codes`() {
        assertTrue(describeFailure(httpError(500)).contains("HTTP 500"))
    }

    @Test
    fun `explains a network failure`() {
        assertTrue(describeFailure(UnknownHostException("adventofcode.com")).startsWith("Could not reach Advent of Code"))
    }

}
