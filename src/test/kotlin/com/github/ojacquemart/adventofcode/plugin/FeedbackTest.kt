package com.github.ojacquemart.adventofcode.plugin

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FeedbackTest {

    @Test
    fun `recognises an accepted answer`() {
        assertTrue(Answer.Feedback("That's the right answer! You are one gold star closer to finding the chief.").isCorrect)
    }

    @Test
    fun `wrong or throttled answers earn nothing`() {
        assertFalse(Answer.Feedback("That's not the right answer; your answer is too low.").isCorrect)
        assertFalse(Answer.Feedback("You gave an answer too recently; you have to wait after submitting.").isCorrect)
    }

}
