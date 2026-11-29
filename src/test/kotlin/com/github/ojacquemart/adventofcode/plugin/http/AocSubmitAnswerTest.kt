package com.github.ojacquemart.adventofcode.plugin.http

import org.junit.Assert.assertEquals
import org.junit.Test

class AocSubmitAnswerTest {

    @Test
    fun `keeps plain answers unchanged`() {
        assertEquals("level=1&answer=12345", AocSubmitAnswer.formBody("1", "12345"))
    }

    @Test
    fun `encodes reserved characters in the answer`() {
        assertEquals("level=2&answer=a%26b%2Bc+d%3De", AocSubmitAnswer.formBody("2", "a&b+c d=e"))
    }

}
