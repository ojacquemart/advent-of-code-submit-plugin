package com.github.ojacquemart.adventofcode.plugin.input

import com.github.ojacquemart.adventofcode.plugin.Answer
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.vfs.VirtualFile

/** "Download Input" on a Java/Kotlin solution file: the year and day come from its path (e.g. `y2024/Day05.kt`). */
class DownloadInputAction : AnAction() {

    companion object {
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

    override fun actionPerformed(event: AnActionEvent) {
        val project = event.getData(CommonDataKeys.PROJECT) ?: return
        val filePath = event.getData(CommonDataKeys.VIRTUAL_FILE)?.canonicalPath ?: return
        val yearDay = Answer.YearDay.fromActionEvent(filePath) ?: return

        InputDownloader.download(project, yearDay)
    }

}
