package com.github.ojacquemart.adventofcode.plugin.toolwindow

import com.github.ojacquemart.adventofcode.plugin.Aoc
import com.github.ojacquemart.adventofcode.plugin.Messages
import com.github.ojacquemart.adventofcode.plugin.fileeditor.Jcef
import com.github.ojacquemart.adventofcode.plugin.input.InputDownloader
import com.github.ojacquemart.adventofcode.plugin.stars.StarsService
import com.github.ojacquemart.adventofcode.plugin.tree.AocTreeCellRenderer
import com.github.ojacquemart.adventofcode.plugin.tree.AocVirtualFileSystem
import com.github.ojacquemart.adventofcode.plugin.tree.Day
import com.github.ojacquemart.adventofcode.plugin.tree.Year
import com.intellij.icons.AllIcons
import com.intellij.ide.BrowserUtil
import com.intellij.openapi.Disposable
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.thisLogger
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.fileEditor.OpenFileDescriptor
import com.intellij.openapi.project.DumbAwareAction
import com.intellij.openapi.project.Project
import com.intellij.ui.PopupHandler
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.treeStructure.Tree
import java.awt.BorderLayout
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.SwingUtilities

class AocViewCreator(
    private val project: Project,
    private val parentDisposable: Disposable,
) {

    companion object {
        private const val POPUP_PLACE = "AocTreePopup"
    }

    fun create(): JComponent {
        val tree = Tree(AocVirtualFileSystem())
        tree.isRootVisible = false
        tree.cellRenderer = AocTreeCellRenderer()
        tree.addMouseListener(object : MouseAdapter() {
            override fun mousePressed(mouseEvent: MouseEvent) {
                // Right-click acts on the day under the cursor, as in the project view
                if (SwingUtilities.isRightMouseButton(mouseEvent)) {
                    tree.getPathForLocation(mouseEvent.x, mouseEvent.y)?.let { tree.selectionPath = it }
                }
            }

            override fun mouseClicked(mouseEvent: MouseEvent) {
                if (SwingUtilities.isLeftMouseButton(mouseEvent)) {
                    tree.selectedDay?.let(::openDay)
                }
            }
        })
        PopupHandler.installPopupMenu(
            tree,
            DefaultActionGroup(DownloadInputFromTreeAction(tree), RefreshYearStarsAction(tree)),
            POPUP_PLACE,
        )

        // Repaint when stars are loaded or an answer is accepted, for as long as the tool window exists
        ApplicationManager.getApplication().messageBus.connect(parentDisposable)
            .subscribe(StarsService.TOPIC, StarsService.StarsListener {
                ApplicationManager.getApplication().invokeLater { tree.repaint() }
            })

        val panel = JPanel(BorderLayout())
        panel.add(JBScrollPane(tree), BorderLayout.CENTER)

        return panel
    }

    private fun openDay(day: Day) {
        thisLogger().debug("Selected day ${day.day} of year ${day.year}")

        if (Jcef.isSupported) {
            FileEditorManager.getInstance(project).openFileEditor(OpenFileDescriptor(project, day), true)
        } else {
            // No embedded browser on this IDE runtime: show the puzzle in the system browser
            BrowserUtil.browse(day.puzzleUrl)
        }
    }

    /**
     * Tree context menu: "Download Input" on an unlocked day,
     * "Download All Inputs" on a year (every unlocked day not downloaded yet).
     */
    private inner class DownloadInputFromTreeAction(private val tree: Tree) :
        DumbAwareAction(Messages.message("action.AocDownloadInputAction.text"), null, Aoc.ICON) {

        // Reads the Swing tree selection
        override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.EDT

        override fun update(event: AnActionEvent) {
            val year = tree.selectedYear

            event.presentation.text = Messages.message(
                if (year != null) "tree.download.all.inputs" else "action.AocDownloadInputAction.text"
            )
            event.presentation.isEnabled = tree.selectedDay != null || year?.unlockedDays()?.isNotEmpty() == true
        }

        override fun actionPerformed(event: AnActionEvent) {
            tree.selectedDay?.let { return InputDownloader.download(project, it.yearDay) }
            tree.selectedYear?.let { year ->
                InputDownloader.downloadAll(project, year.name, year.unlockedDays().map { it.yearDay })
            }
        }
    }

    /** Tree context menu on a year: loads that year's day stars. */
    private inner class RefreshYearStarsAction(private val tree: Tree) :
        DumbAwareAction(Messages.message("stars.refresh.text"), null, AllIcons.Actions.Refresh) {

        // Reads the Swing tree selection
        override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.EDT

        override fun update(event: AnActionEvent) {
            event.presentation.isEnabledAndVisible = tree.selectedYear != null
        }

        override fun actionPerformed(event: AnActionEvent) {
            tree.selectedYear?.let { StarsService.instance.refreshYear(project, it.name.toInt()) }
        }
    }

    val Tree.selectedDay: Day?
        get() =
            (this.selectionPath?.lastPathComponent as? Day)
                ?.takeIf { day -> day.canBeSelected() }

    val Tree.selectedYear: Year?
        get() = this.selectionPath?.lastPathComponent as? Year

}
