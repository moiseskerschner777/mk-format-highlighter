package com.moiseskerschner.mkformat.help

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent

class ShowMkCapabilitiesAction : AnAction() {

    override fun actionPerformed(event: AnActionEvent) {
        MkCapabilitiesDialog(event.project).show()
    }

}
