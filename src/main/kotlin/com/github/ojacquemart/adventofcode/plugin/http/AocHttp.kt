package com.github.ojacquemart.adventofcode.plugin.http

import com.github.ojacquemart.adventofcode.plugin.Aoc
import com.intellij.util.io.HttpRequests
import com.intellij.util.io.RequestBuilder

/**
 * Blocking HTTP access to adventofcode.com, built on the platform [HttpRequests]:
 * it honours the IDE proxy settings and needs no extra HTTP library.
 *
 * Must be called off the EDT. Non-2xx responses throw [HttpRequests.HttpStatusException].
 */
object AocHttp {

    /** Advent of Code asks automated tools to identify themselves with a way to reach the author. */
    private const val USER_AGENT = "advent-of-code-submit-plugin (+https://github.com/ojacquemart/advent-of-code-submit-plugin)"

    private const val COOKIE_HEADER = "Cookie"
    const val SESSION_COOKIE = "session"
    private const val FORM_CONTENT_TYPE = "application/x-www-form-urlencoded"
    private const val TIMEOUT_MS = 15_000

    fun get(path: String): String =
        HttpRequests.request(url(path))
            .configure()
            .readString()

    fun postForm(path: String, body: String): String =
        HttpRequests.post(url(path), FORM_CONTENT_TYPE)
            .configure()
            .connect { request ->
                request.write(body)
                request.readString()
            }

    private fun url(path: String) = "${Aoc.URL}/$path"

    private fun RequestBuilder.configure(): RequestBuilder {
        val session = CredentialsManager.instance.getCredentials()?.getPasswordAsString()

        return userAgent(USER_AGENT)
            .connectTimeout(TIMEOUT_MS)
            .readTimeout(TIMEOUT_MS)
            .throwStatusCodeException(true)
            .tuner { connection ->
                // Never send `session=null` when logged out
                session?.let { connection.setRequestProperty(COOKIE_HEADER, "$SESSION_COOKIE=$it") }
            }
    }

}
