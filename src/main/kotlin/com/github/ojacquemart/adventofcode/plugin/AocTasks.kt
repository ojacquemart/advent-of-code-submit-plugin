package com.github.ojacquemart.adventofcode.plugin

import com.github.ojacquemart.adventofcode.plugin.execution.ProcessOutputSubmitter
import com.github.ojacquemart.adventofcode.plugin.http.AocDownloadInput
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.platform.ide.progress.withBackgroundProgress
import com.intellij.util.io.HttpRequests
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import kotlin.coroutines.cancellation.CancellationException

/**
 * Runs the network work of the plugin in the project coroutine scope, off the EDT and off the process threads,
 * with a background progress indicator. The scope is cancelled when the project closes.
 * Network failures are reported as notifications instead of IDE errors.
 */
@Service(Service.Level.PROJECT)
class AocTasks(
    private val project: Project,
    private val cs: CoroutineScope,
) {

    companion object {
        private val LOGGER = logger<AocTasks>()

        private const val SUBMIT_TITLE = "AOC Submit"
        private const val DOWNLOAD_TITLE = "Download Input"

        fun getInstance(project: Project): AocTasks = project.service()

        /** User-facing explanation of a failed request to Advent of Code. */
        fun describeFailure(error: Throwable): String = when (error) {
            is HttpRequests.HttpStatusException -> when (error.statusCode) {
                HttpURLConnection.HTTP_BAD_REQUEST,
                HttpURLConnection.HTTP_UNAUTHORIZED,
                HttpURLConnection.HTTP_FORBIDDEN ->
                    "Advent of Code rejected the request (HTTP ${error.statusCode}). " +
                        "Your session may have expired: log in again from the AOC tool window."

                HttpURLConnection.HTTP_NOT_FOUND ->
                    "This puzzle is not available on Advent of Code (HTTP 404). It may not be unlocked yet."

                else -> "Advent of Code responded with HTTP ${error.statusCode}."
            }

            is IOException -> "Could not reach Advent of Code: ${error.message ?: error.javaClass.simpleName}"
            else -> "Unexpected error: ${error.message ?: error.javaClass.simpleName}"
        }
    }

    fun submit(answer: Answer) {
        cs.launch {
            withBackgroundProgress(project, "Submitting answer for ${answer.yearDay}") {
                reportingFailures("$SUBMIT_TITLE - ${answer.yearDay}") {
                    ProcessOutputSubmitter(project).submit(answer)
                }
            }
        }
    }

    fun downloadInput(yearDay: Answer.YearDay, inputFile: File) {
        cs.launch {
            withBackgroundProgress(project, "Downloading input for $yearDay") {
                reportingFailures("$DOWNLOAD_TITLE - $yearDay") {
                    // Download first: a failed request must not leave an error page in the input file
                    val input = AocDownloadInput.download(yearDay)

                    inputFile.parentFile.mkdirs()
                    inputFile.writeText(input)

                    // Make the new file visible to the IDE without a manual refresh
                    LocalFileSystem.getInstance().refreshAndFindFileByIoFile(inputFile)
                }
            }
        }
    }

    private suspend fun reportingFailures(title: String, block: () -> Unit) {
        try {
            withContext(Dispatchers.IO) { block() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LOGGER.warn("$title failed", e)

            NotificationGroupManager.getInstance()
                .getNotificationGroup(Aoc.ID)
                .createNotification(title, describeFailure(e), NotificationType.ERROR)
                .notify(project)
        }
    }

}
