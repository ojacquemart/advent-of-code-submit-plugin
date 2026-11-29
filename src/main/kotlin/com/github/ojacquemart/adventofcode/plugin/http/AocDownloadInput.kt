package com.github.ojacquemart.adventofcode.plugin.http

import com.github.ojacquemart.adventofcode.plugin.Answer
import com.intellij.openapi.diagnostic.logger

object AocDownloadInput {

    private val LOGGER = logger<AocDownloadInput>()

    fun download(yearDay: Answer.YearDay): String {
        LOGGER.debug("Downloading input for $yearDay")

        return AocHttp.get("${yearDay.year}/day/${yearDay.day}/input")
    }

}
