package com.github.ojacquemart.adventofcode.plugin.http

import com.github.ojacquemart.adventofcode.plugin.Answer
import com.intellij.openapi.diagnostic.logger
import org.jsoup.Jsoup
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object AocSubmitAnswer {

    private const val MESSAGE_SELECTOR = "main article p"
    private const val STRIP_RETURN_PART = "["

    private val LOGGER = logger<AocSubmitAnswer>()

    fun submit(answer: Answer): Answer.Feedback {
        LOGGER.debug("Submitting answer ${answer.yearDay} - level ${answer.level}")

        val body = AocHttp.postForm(
            "${answer.yearDay.year}/day/${answer.yearDay.day}/answer",
            formBody(answer.level, answer.answer),
        )

        return createFeedback(body)
    }

    /** Answers may contain characters such as `&`, `+` or spaces, which must be encoded in a form body. */
    internal fun formBody(level: String?, answer: String): String =
        "level=${encode(level.orEmpty())}&answer=${encode(answer)}"

    private fun encode(value: String): String = URLEncoder.encode(value, StandardCharsets.UTF_8)

    internal fun createFeedback(body: String): Answer.Feedback {
        val message = Jsoup.parse(body)
            .select(MESSAGE_SELECTOR).text()
            .substringBefore(STRIP_RETURN_PART).trim()

        return Answer.Feedback(message)
    }

}
