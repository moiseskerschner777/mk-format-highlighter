package com.moiseskerschner.mkformat.help

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBScrollPane
import com.intellij.util.ui.HTMLEditorKitBuilder
import com.intellij.util.ui.JBUI
import javax.swing.Action
import javax.swing.JComponent
import javax.swing.JEditorPane

class MkCapabilitiesDialog(project: Project?) : DialogWrapper(project) {

    init {
        title = DIALOG_TITLE
        init()
    }

    override fun createCenterPanel(): JComponent {
        val guidePane = JEditorPane()
        guidePane.editorKit = HTMLEditorKitBuilder.simple()
        guidePane.isEditable = false
        guidePane.border = JBUI.Borders.empty(GUIDE_PADDING)
        guidePane.text = MkCapabilitiesGuide.html()
        guidePane.caretPosition = 0
        val scrollPane = JBScrollPane(guidePane)
        scrollPane.preferredSize = JBUI.size(DIALOG_WIDTH, DIALOG_HEIGHT)
        return scrollPane
    }

    override fun createActions(): Array<Action> = arrayOf(okAction)

    private companion object {

        const val DIALOG_TITLE = "mk-format Editor Capabilities"
        const val DIALOG_WIDTH = 680
        const val DIALOG_HEIGHT = 560
        const val GUIDE_PADDING = 12

    }

}
