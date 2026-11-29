package com.github.ojacquemart.adventofcode.plugin.input

import com.github.ojacquemart.adventofcode.plugin.Answer
import com.github.ojacquemart.adventofcode.plugin.Aoc
import com.github.ojacquemart.adventofcode.plugin.AocTasks
import com.github.ojacquemart.adventofcode.plugin.Messages
import com.github.ojacquemart.adventofcode.plugin.http.CredentialsManager
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.project.Project
import java.io.File

/**
 * Downloads a puzzle input into `.aoc/<year>/<day>` at the project root.
 * Shared by the editor/project view action and the AOC tree context menu.
 */
object InputDownloader {

    private const val INPUT_DIRECTORY = ".aoc"

    fun download(project: Project, yearDay: Answer.YearDay) {
        if (!CredentialsManager.instance.isLoggedIn) return notifyNoSession(project)

        val inputFile = inputFile(project, yearDay)
        if (inputFile.exists()) return notifyExistingFile(project, yearDay)

        // Download and write in the background: actions run on the EDT
        AocTasks.getInstance(project).downloadInputs(listOf(yearDay to inputFile))
    }

    /** Downloads every input of [yearDays] not downloaded yet, e.g. all unlocked days of a year. */
    fun downloadAll(project: Project, year: String, yearDays: List<Answer.YearDay>) {
        if (!CredentialsManager.instance.isLoggedIn) return notifyNoSession(project)

        val missing = yearDays
            .map { it to inputFile(project, it) }
            .filterNot { (_, file) -> file.exists() }
        if (missing.isEmpty()) return notifyAllExisting(project, year)

        AocTasks.getInstance(project).downloadInputs(missing)
    }

    private fun inputFile(project: Project, yearDay: Answer.YearDay) =
        File("${project.basePath}/$INPUT_DIRECTORY/${yearDay.year}/${yearDay.day}")

    private fun notifyAllExisting(project: Project, year: String) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup(Aoc.ID)
            .createNotification(
                Messages.message("download.notification.title.year", year),
                Messages.message("download.all.already.downloaded"),
                NotificationType.INFORMATION
            )
            .notify(project)
    }

    private fun notifyNoSession(project: Project) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup(Aoc.ID)
            .createNotification(
                Messages.message("download.notification.title"),
                Messages.message("download.not.logged.in"),
                NotificationType.INFORMATION
            )
            .notify(project)
    }

    private fun notifyExistingFile(project: Project, yearDay: Answer.YearDay) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup(Aoc.ID)
            .createNotification(
                Messages.message("download.notification.title.day", yearDay.toString()),
                Messages.message("download.already.downloaded"),
                NotificationType.INFORMATION
            )
            .notify(project)
    }

}
