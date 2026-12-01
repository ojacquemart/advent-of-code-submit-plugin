package com.github.ojacquemart.adventofcode.plugin.fileeditor

import com.intellij.ui.jcef.JBCefApp

object Jcef {

    /**
     * Whether puzzles can be shown in the embedded browser.
     *
     * Since 2026.3, JCEF is the separate "Web Browser (JCEF)" plugin: when it is disabled,
     * its classes are not visible and [JBCefApp] cannot even be loaded.
     */
    val isSupported: Boolean by lazy {
        try {
            JBCefApp.isSupported()
        } catch (_: LinkageError) {
            false
        }
    }

}
