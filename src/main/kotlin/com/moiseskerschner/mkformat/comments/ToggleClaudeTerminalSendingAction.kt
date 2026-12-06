package com.moiseskerschner.mkformat.comments

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.ToggleAction

class ToggleClaudeTerminalSendingAction : ToggleAction() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun isSelected(event: AnActionEvent): Boolean =
        MkCommentSettings.getInstance().sendsCommentsToClaudeTerminal

    override fun setSelected(event: AnActionEvent, enabled: Boolean) {
        MkCommentSettings.getInstance().sendsCommentsToClaudeTerminal = enabled
    }

}
