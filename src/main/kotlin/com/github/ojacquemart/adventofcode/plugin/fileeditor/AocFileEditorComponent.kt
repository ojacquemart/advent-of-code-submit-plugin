package com.github.ojacquemart.adventofcode.plugin.fileeditor

import com.github.ojacquemart.adventofcode.plugin.tree.Day
import com.intellij.ui.jcef.JBCefBrowser
import java.awt.BorderLayout
import javax.swing.JPanel

class AocFileEditorComponent(file: Day) : JPanel(BorderLayout()) {

    val browser: JBCefBrowser = JBCefBrowser(file.puzzleUrl)

    init {
        add(browser.component, BorderLayout.CENTER)
    }

}
