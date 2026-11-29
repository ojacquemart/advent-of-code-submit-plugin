package com.github.ojacquemart.adventofcode.plugin.input

import com.github.ojacquemart.adventofcode.plugin.Answer
import com.github.ojacquemart.adventofcode.plugin.Aoc
import com.github.ojacquemart.adventofcode.plugin.AocTasks
import com.github.ojacquemart.adventofcode.plugin.Messages
import com.github.ojacquemart.adventofcode.plugin.http.CredentialsManager
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.vfs.VirtualFile
import java.io.File

class DownloadInputAction : AnAction() {

    companion object {
        private const val INPUT_DIRECTORY = ".aoc"

        private val SUPPORTED_FILE_TYPES = setOf(
            "kt",
            "java",
        )
    }

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(event: AnActionEvent) {
        event.presentation.isVisible = isActionApplicable(event)
    }

    private fun isActionApplicable(e: AnActionEvent): Boolean {
        val file = e.dataContext.getData(CommonDataKeys.VIRTUAL_FILE)

        return file?.let { isSupportedFileType(it) } ?: false
    }

    private fun isSupportedFileType(file: VirtualFile): Boolean =
        SUPPORTED_FILE_TYPES.contains(file.fileType.defaultExtension)

    override fun actionPerformed(event: AnActionEvent) =
        if (!CredentialsManager.instance.isLoggedIn) notifyNoSession() else performAction(event)

    private fun performAction(event: AnActionEvent) {
        val file = event.getData(CommonDataKeys.VIRTUAL_FILE) ?: return
        val filePath = file.canonicalPath ?: return

        val yearDay = Answer.YearDay.fromActionEvent(filePath) ?: return

        val project = event.getData(CommonDataKeys.PROJECT) ?: return

        val inputFile = File("${project.basePath}/$INPUT_DIRECTORY/${yearDay.year}/${yearDay.day}")
        if (inputFile.exists()) {
            notifyExistingFile(yearDay)

            return
        }

        // Download and write in the background: actionPerformed runs on the EDT
        AocTasks.getInstance(project).downloadInput(yearDay, inputFile)
    }

    private fun notifyNoSession() {
        NotificationGroupManager.getInstance()
            .getNotificationGroup(Aoc.ID)
            .createNotification(
                Messages.message("download.notification.title"),
                Messages.message("download.not.logged.in"),
                NotificationType.INFORMATION
            )
            .notify(null)
    }

    private fun notifyExistingFile(yearDay: Answer.YearDay) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup(Aoc.ID)
            .createNotification(
                Messages.message("download.notification.title.day", yearDay.toString()),
                Messages.message("download.already.downloaded"),
                NotificationType.INFORMATION
            )
            .notify(null)
    }

}
