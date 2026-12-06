package com.moiseskerschner.mkformat.comments

import com.intellij.ide.plugins.PluginManagerCore
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.extensions.PluginId
import com.intellij.openapi.project.Project
import com.intellij.openapi.wm.ToolWindowManager

object MkClaudeTerminalSender {

    private const val NOTIFICATION_GROUP_ID = "mk-format"
    private const val TERMINAL_PLUGIN_ID = "org.jetbrains.plugins.terminal"
    private const val TERMINAL_TOOL_WINDOW_ID = "Terminal"
    private const val SHELL_PROMPT_LEADING_CHARACTERS = "$#>~/[(\"'."

    const val CLAUDE_TAB_NAME = "claude"

    private val logger = Logger.getInstance(MkClaudeTerminalSender::class.java)

    fun send(project: Project, terminalTabName: String, message: String): Boolean {
        if (!isTerminalPluginInstalled()) return false
        val sendToTab = findSender(project, terminalTabName)
        if (sendToTab == null) {
            logger.warn("No terminal tab matching \"$terminalTabName\" found; tabs seen: ${terminalTabTitles(project)}")
            notifyTabNotFound(project, terminalTabName)
            return false
        }
        sendToTab(message)
        logger.info("Sent ${message.length} characters to the terminal tab matching \"$terminalTabName\"")
        return true
    }

    private fun terminalTabTitles(project: Project): List<String> {
        val toolWindow = ToolWindowManager.getInstance(project)
            .getToolWindow(TERMINAL_TOOL_WINDOW_ID) ?: return emptyList()
        return toolWindow.contentManager.contents.map { "\"${it.displayName}\"" }
    }

    private fun isTerminalPluginInstalled(): Boolean {
        return PluginManagerCore.isPluginInstalled(PluginId.getId(TERMINAL_PLUGIN_ID))
    }

    private fun findSender(project: Project, terminalTabName: String): ((String) -> Unit)? {
        val toolWindow = ToolWindowManager.getInstance(project)
            .getToolWindow(TERMINAL_TOOL_WINDOW_ID) ?: return null
        val contents = toolWindow.contentManager.contents.toList()
        val matches = { tabTitle: String? -> tabTitleMatches(tabTitle, terminalTabName) }
        return MkClassicTerminalAccess.findSender(contents, matches)
            ?: MkNewTerminalAccess.findSender(project, matches, contents)
    }

    private fun tabTitleMatches(tabTitle: String?, terminalTabName: String): Boolean {
        if (tabTitle == null) return false
        if (tabTitle.contains(terminalTabName, ignoreCase = true)) return true
        return terminalTabName == CLAUDE_TAB_NAME && startsWithClaudeStatusGlyph(tabTitle)
    }

    private fun startsWithClaudeStatusGlyph(tabTitle: String): Boolean {
        val firstCharacter = tabTitle.trimStart().firstOrNull() ?: return false
        return !firstCharacter.isLetterOrDigit() && firstCharacter !in SHELL_PROMPT_LEADING_CHARACTERS
    }

    private fun notifyTabNotFound(project: Project, terminalTabName: String) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup(NOTIFICATION_GROUP_ID)
            .createNotification(
                "Terminal tab \"$terminalTabName\" not found. Comments were only copied to the clipboard.",
                NotificationType.WARNING
            )
            .notify(project)
    }

}
