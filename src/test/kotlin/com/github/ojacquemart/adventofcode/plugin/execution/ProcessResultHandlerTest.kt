package com.github.ojacquemart.adventofcode.plugin.execution

import com.github.ojacquemart.adventofcode.plugin.Answer
import com.github.ojacquemart.adventofcode.plugin.Answer.YearDay
import com.github.ojacquemart.adventofcode.plugin.execution.ProcessResultHandler.Companion.decide
import com.github.ojacquemart.adventofcode.plugin.execution.ProcessResultHandler.Companion.extractAnswer
import com.github.ojacquemart.adventofcode.plugin.execution.ProcessResultHandler.Outcome
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProcessResultHandlerTest {

    @Test
    fun `takes the last non-blank line`() {
        assertEquals("42", extractAnswer("parsing input\nsolving...\n42\n\n"))
    }

    @Test
    fun `strips windows line endings and surrounding spaces`() {
        assertEquals("1234", extractAnswer("debug\r\n  1234 \r\n"))
    }

    @Test
    fun `rebuilds lines split across output chunks`() {
        val chunks = listOf("deb", "ug\n12", "34\n")

        assertEquals("1234", extractAnswer(chunks.joinToString("")))
    }

    @Test
    fun `returns null when nothing was printed`() {
        assertNull(extractAnswer(""))
        assertNull(extractAnswer(" \n\r\n"))
    }

    @Test
    fun `submits the answer of a successful run`() {
        val outcome = decide(exitCode = 0, stdout = "42\n", yearDay = YearDay(2024, 5))

        assertEquals(Outcome.Submit(Answer(YearDay(2024, 5), "42")), outcome)
    }

    @Test
    fun `skips a run that failed`() {
        assertTrue(decide(exitCode = 1, stdout = "42\n", yearDay = YearDay(2024, 5)) is Outcome.Skip)
    }

    @Test
    fun `skips a run that printed nothing`() {
        assertTrue(decide(exitCode = 0, stdout = "\n", yearDay = YearDay(2024, 5)) is Outcome.Skip)
    }

    @Test
    fun `skips a run whose year or day is unknown`() {
        assertTrue(decide(exitCode = 0, stdout = "42", yearDay = null) is Outcome.Skip)
        assertTrue(decide(exitCode = 0, stdout = "42", yearDay = YearDay(null, 5)) is Outcome.Skip)
        assertTrue(decide(exitCode = 0, stdout = "42", yearDay = YearDay(2024, null)) is Outcome.Skip)
    }

}
