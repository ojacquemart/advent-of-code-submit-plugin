package com.github.ojacquemart.adventofcode.plugin.execution

import com.github.ojacquemart.adventofcode.plugin.Aoc
import com.github.ojacquemart.adventofcode.plugin.Messages
import com.intellij.execution.Executor
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindowId
import javax.swing.Icon

class AocExecutor : Executor() {

    companion object {
        const val ID = Aoc.ID
        const val ACTION_ID = "AocExecutor"
    }

    override fun getStartActionText(): String = actionName

    override fun getStartActionText(configurationName: String): String = Messages.message("executor.start.action.text", configurationName)

    override fun getToolWindowId(): String = ToolWindowId.RUN

    override fun getToolWindowIcon(): Icon = Aoc.ICON

    override fun getIcon(): Icon = Aoc.ICON

    override fun getDisabledIcon(): Icon? = null

    override fun isSupportedOnTarget(): Boolean = true

    override fun isApplicable(project: Project): Boolean = true

    override fun getDescription(): String = Messages.message("executor.description")

    override fun getActionName(): String = Messages.message("executor.name")

    override fun getId(): String = ID

    override fun getContextActionId(): String = ACTION_ID

    override fun getHelpId(): String? = null

}
