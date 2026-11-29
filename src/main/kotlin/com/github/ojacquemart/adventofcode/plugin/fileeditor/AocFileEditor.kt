package com.github.ojacquemart.adventofcode.plugin.fileeditor

import com.github.ojacquemart.adventofcode.plugin.Aoc
import com.github.ojacquemart.adventofcode.plugin.http.CredentialsManager
import com.github.ojacquemart.adventofcode.plugin.http.AocHttp.SESSION_COOKIE
import com.github.ojacquemart.adventofcode.plugin.tree.Day
import com.intellij.ide.util.PropertiesComponent
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.fileEditor.FileEditor
import com.intellij.openapi.fileEditor.FileEditorLocation
import com.intellij.openapi.fileEditor.FileEditorState
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.util.UserDataHolderBase
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.ui.jcef.JBCefBrowser
import org.cef.browser.CefBrowser
import org.cef.browser.CefFrame
import org.cef.handler.CefLoadHandlerAdapter
import org.cef.network.CefRequest.TransitionType
import org.jetbrains.annotations.Nls
import java.beans.PropertyChangeListener
import java.net.HttpURLConnection
import java.net.URI
import java.util.concurrent.TimeUnit
import javax.swing.JComponent

class AocFileEditor(private val file: Day) : UserDataHolderBase(), FileEditor, DumbAware {

    companion object {
        private val LOGGER = logger<AocFileEditor>()

        private const val COOKIES_TIMEOUT_SECONDS = 5L
    }

    private val component: AocFileEditorComponent = AocFileEditorComponent(file)

    init {
        val browser: JBCefBrowser = component.browser
        browser.jbCefClient.addLoadHandler(object : CefLoadHandlerAdapter() {
            override fun onLoadEnd(browser: CefBrowser?, frame: CefFrame?, httpStatusCode: Int) {
                super.onLoadEnd(browser, frame, httpStatusCode)

                // Sub-frames, failed loads and third-party login pages say nothing about the AoC session
                if (frame?.isMain == true && httpStatusCode == HttpURLConnection.HTTP_OK && isAocPage(frame.url)) {
                    syncSession()
                }
            }

            override fun onLoadStart(cefBrowser: CefBrowser, frame: CefFrame, transitionType: TransitionType) {
                val properties = PropertiesComponent.getInstance()
                val zoom = properties.getFloat("zoom", 0.0f)
                cefBrowser.zoomLevel = zoom.toDouble()
            }
        }, browser.cefBrowser)
    }

    private fun isAocPage(url: String?): Boolean =
        runCatching { URI(url.orEmpty()).host == Aoc.DOMAIN }.getOrDefault(false)

    /** Mirrors the browser session cookie into the password safe; a missing cookie means the user logged out. */
    private fun syncSession() {
        val cookies = component.browser.jbCefCookieManager.getCookies(Aoc.URL, true)

        // The future is blocking: wait for it on a pooled thread, never on the CEF callback thread
        ApplicationManager.getApplication().executeOnPooledThread {
            runCatching { cookies.get(COOKIES_TIMEOUT_SECONDS, TimeUnit.SECONDS) }
                .onSuccess { list ->
                    val session = list.firstOrNull { it.name == SESSION_COOKIE }?.value

                    CredentialsManager.instance.syncSession(session)
                }
                .onFailure { LOGGER.warn("Could not read the Advent of Code session cookie", it) }
        }
    }

    override fun getComponent(): JComponent = component

    override fun getPreferredFocusedComponent(): JComponent? = null

    @Nls(capitalization = Nls.Capitalization.Title)
    override fun getName(): String = "???"

    override fun setState(state: FileEditorState) {}

    override fun isModified(): Boolean = false

    override fun isValid(): Boolean = true

    override fun addPropertyChangeListener(listener: PropertyChangeListener) {
    }

    override fun removePropertyChangeListener(listener: PropertyChangeListener) {
    }

    override fun getCurrentLocation(): FileEditorLocation? = null

    /** Releases the native Chromium instance when the editor tab is closed. */
    override fun dispose() {
        Disposer.dispose(component.browser)
    }

    override fun getFile(): VirtualFile = file

}
