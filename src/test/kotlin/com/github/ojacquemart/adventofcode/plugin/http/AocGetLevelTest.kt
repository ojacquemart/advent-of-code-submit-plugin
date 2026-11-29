package com.github.ojacquemart.adventofcode.plugin.http

import com.github.ojacquemart.adventofcode.plugin.Answer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AocGetLevelTest {

    @Test
    fun `starts with part one`() {
        assertEquals(Answer.Level.PART_1, AocGetLevel.resolveLevel("<article>--- Day 5 ---</article>"))
    }

    @Test
    fun `moves to part two once one star is earned`() {
        assertEquals(Answer.Level.PART_2, AocGetLevel.resolveLevel("... It provides one gold star: * ..."))
    }

    @Test
    fun `has nothing left to submit once both stars are earned`() {
        assertNull(AocGetLevel.resolveLevel("... They provide two gold stars: ** ..."))
    }

}
