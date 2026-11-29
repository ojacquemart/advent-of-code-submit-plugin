package com.github.ojacquemart.adventofcode.plugin.http

import com.github.ojacquemart.adventofcode.plugin.Answer
import com.intellij.openapi.diagnostic.logger

object AocGetLevel {

    private const val DONE_PATTERN = "They provide two gold stars"
    private const val PART_1_PATTERN = "It provides one gold star"

    private val LOGGER = logger<AocGetLevel>()

    fun getLevel(yearDay: Answer.YearDay): Answer.Level? {
        LOGGER.debug("Getting level for $yearDay")

        return resolveLevel(AocHttp.get("${yearDay.year}/day/${yearDay.day}"))
    }

    internal fun resolveLevel(body: String) =
        if (body.contains(DONE_PATTERN)) null
        else if (body.contains(PART_1_PATTERN)) Answer.Level.PART_2
        else Answer.Level.PART_1
}
