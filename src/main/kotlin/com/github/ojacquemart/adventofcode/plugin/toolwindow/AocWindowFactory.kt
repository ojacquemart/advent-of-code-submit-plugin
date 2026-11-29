package com.github.ojacquemart.adventofcode.plugin.toolwindow

import com.github.ojacquemart.adventofcode.plugin.Messages
import com.github.ojacquemart.adventofcode.plugin.stars.StarsService
import com.intellij.icons.AllIcons
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory

class AocWindowFactory : ToolWindowFactory {

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val viewCreator = AocViewCreator(project, toolWindow.disposable)
        val content = ContentFactory.getInstance().createContent(viewCreator.create(), null, false)

        toolWindow.contentManager.addContent(content)
        toolWindow.setTitleActions(listOf(RefreshStarsAction(project)))
    }

    override fun shouldBeAvailable(project: Project) = true

    /** Tool window title button: loads the year totals and the current event's day stars. */
    private class RefreshStarsAction(private val project: Project) : DumbAwareAction(
        Messages.message("stars.refresh.text"),
        Messages.message("stars.refresh.description"),
        AllIcons.Actions.Refresh,
    ) {
        override fun actionPerformed(event: AnActionEvent) {
            StarsService.instance.refresh(project)
        }
    }

}
