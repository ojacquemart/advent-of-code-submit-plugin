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

        fun getInstance(project: Project): AocTasks = project.service()

        /** User-facing explanation of a failed request to Advent of Code. */
        fun describeFailure(error: Throwable): String = when (error) {
            is HttpRequests.HttpStatusException -> when (error.statusCode) {
                HttpURLConnection.HTTP_BAD_REQUEST,
                HttpURLConnection.HTTP_UNAUTHORIZED,
                HttpURLConnection.HTTP_FORBIDDEN ->
                    Messages.message("http.error.session", error.statusCode.toString())

                HttpURLConnection.HTTP_NOT_FOUND -> Messages.message("http.error.not.found")

                else -> Messages.message("http.error.status", error.statusCode.toString())
            }

            is IOException -> Messages.message("http.error.network", error.message ?: error.javaClass.simpleName)
            else -> Messages.message("http.error.unexpected", error.message ?: error.javaClass.simpleName)
        }
    }

    fun submit(answer: Answer) {
        cs.launch {
            withBackgroundProgress(project, Messages.message("submit.progress", answer.yearDay.toString())) {
                reportingFailures(Messages.message("submit.notification.title.day", answer.yearDay.toString())) {
                    ProcessOutputSubmitter(project).submit(answer)
                }
            }
        }
    }

    /**
     * Downloads the inputs one after another, to keep the load on adventofcode.com low.
     * Stops at the first failure: an expired session would otherwise report the same error for every day.
     */
    fun downloadInputs(inputs: List<Pair<Answer.YearDay, File>>) {
        cs.launch {
            for ((yearDay, inputFile) in inputs) {
                val downloaded = withBackgroundProgress(project, Messages.message("download.progress", yearDay.toString())) {
                    reportingFailures(Messages.message("download.notification.title.day", yearDay.toString())) {
                        // Download first: a failed request must not leave an error page in the input file
                        val input = AocDownloadInput.download(yearDay)

                        inputFile.parentFile.mkdirs()
                        inputFile.writeText(input)

                        // Make the new file visible to the IDE without a manual refresh
                        LocalFileSystem.getInstance().refreshAndFindFileByIoFile(inputFile)
                    }
                }
                if (!downloaded) break
            }
        }
    }

    /** Returns whether [block] succeeded; a failure is reported as a notification. */
    private suspend fun reportingFailures(title: String, block: () -> Unit): Boolean =
        try {
            withContext(Dispatchers.IO) { block() }

            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            LOGGER.warn("$title failed", e)

            NotificationGroupManager.getInstance()
                .getNotificationGroup(Aoc.ID)
                .createNotification(title, describeFailure(e), NotificationType.ERROR)
                .notify(project)

            false
        }

}
