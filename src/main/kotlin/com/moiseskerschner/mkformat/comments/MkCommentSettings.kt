package com.moiseskerschner.mkformat.comments

import com.intellij.openapi.components.BaseState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.SimplePersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service

@Service(Service.Level.APP)
@State(name = "MkFormatCommentSettings", storages = [Storage("mk-format.xml")])
class MkCommentSettings : SimplePersistentStateComponent<MkCommentSettings.SettingsState>(SettingsState()) {

    var sendsCommentsToClaudeTerminal: Boolean
        get() = state.sendsCommentsToClaudeTerminal
        set(enabled) {
            state.sendsCommentsToClaudeTerminal = enabled
        }

    class SettingsState : BaseState() {

        var sendsCommentsToClaudeTerminal by property(false)

    }

    companion object {

        fun getInstance(): MkCommentSettings = service()

    }

}
