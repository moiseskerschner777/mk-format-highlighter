package com.moiseskerschner.mkformat.comments

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer
import com.intellij.psi.PsiDocumentManager
import com.intellij.ui.EditorNotifications
import com.intellij.ui.JBColor
import com.intellij.ui.components.JBTextArea
import com.intellij.util.ui.JBUI
import com.moiseskerschner.mkformat.MkFileType
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.KeyboardFocusManager
import java.awt.KeyEventDispatcher
import java.awt.datatransfer.StringSelection
import java.awt.event.KeyEvent
import javax.swing.JPanel
import javax.swing.JScrollPane

class AddCommentInlineAction : AnAction() {

    private val logger = Logger.getInstance(AddCommentInlineAction::class.java)
    private var activeDispatcher: KeyEventDispatcher? = null

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.EDT

    override fun update(e: AnActionEvent) {
        val editor = e.getData(CommonDataKeys.EDITOR)
        val vFile = e.getData(CommonDataKeys.VIRTUAL_FILE)
        e.presentation.isEnabledAndVisible = editor != null
                && vFile?.fileType is MkFileType
                && editor.selectionModel.hasSelection()
    }

    override fun actionPerformed(e: AnActionEvent) {
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val vFile = e.getData(CommonDataKeys.VIRTUAL_FILE)
        val kfm = KeyboardFocusManager.getCurrentKeyboardFocusManager()

        activeDispatcher?.let { kfm.removeKeyEventDispatcher(it) }

        val textArea = JBTextArea()
        textArea.rows = 3
        textArea.columns = 40
        textArea.lineWrap = true
        textArea.wrapStyleWord = true

        val scrollPane = JScrollPane(textArea)
        scrollPane.preferredSize = Dimension(350, 60)
        scrollPane.border = JBUI.Borders.compound(
            JBUI.Borders.customLine(JBColor.border(), 1),
            JBUI.Borders.empty(2)
        )

        val resizeGrip = MkResizeGrip()
        val content = buildPopupContent(scrollPane, resizeGrip)

        val popup = JBPopupFactory.getInstance()
            .createComponentPopupBuilder(content, textArea)
            .setRequestFocus(true)
            .setCancelKeyEnabled(false)
            .setCancelOnWindowDeactivation(false)
            .setCancelOnClickOutside(false)
            .setResizable(true)
            .createPopup()
        resizeGrip.attachTo(popup)

        val dispatcher = KeyEventDispatcher { event ->
            if (event.id != KeyEvent.KEY_PRESSED) return@KeyEventDispatcher false
            if (!popup.isVisible) {
                cleanupDispatcher()
                return@KeyEventDispatcher false
            }
            when (event.keyCode) {
                KeyEvent.VK_TAB -> {
                    if (event.isShiftDown) {
                        val pos = textArea.caretPosition
                        val lineStart = textArea.text.lastIndexOf('\n', pos - 1) + 1
                        val prefix = textArea.text.substring(lineStart, pos)
                        val remove = minOf(prefix.count { it == ' ' }, 4)
                        if (remove > 0) {
                            textArea.select(lineStart, lineStart + remove)
                            textArea.replaceSelection("")
                        }
                    } else {
                        textArea.replaceSelection("    ")
                    }
                    return@KeyEventDispatcher true
                }
                KeyEvent.VK_ENTER -> {
                    if (event.isShiftDown) {
                        textArea.replaceSelection("\n")
                        return@KeyEventDispatcher true
                    }
                    val request = textArea.text
                    if (request.isNotBlank()) {
                        ApplicationManager.getApplication().runReadAction {
                            val manager = MkCommentManager.getInstance(editor.document)
                            val comment = manager.addComment(editor, request)
                            logger.info("line ${comment.lineNumber}: \"${comment.snippet}\" — ${comment.request}")
                            if (vFile != null) {
                                val displayPath = MkCommentFormatter.getRelativePath(editor.project!!, vFile)
val formatted = MkCommentFormatter.format(displayPath, vFile.name, manager.getComments())
                                CopyPasteManager.getInstance().setContents(StringSelection(formatted))
                                if (sendToClaudeSession(editor, formatted)) {
                                    manager.clearAll()
                                }
                            }
                            val project = editor.project
                            if (project != null) {
                                val psiFile = PsiDocumentManager.getInstance(project).getPsiFile(editor.document)
                                if (psiFile != null) {
                                    DaemonCodeAnalyzer.getInstance(project).restart(psiFile)
                                }
                                EditorNotifications.getInstance(project).updateAllNotifications()
                            }
                        }
                    }
                    popup.cancel()
                    cleanupDispatcher()
                    return@KeyEventDispatcher true
                }
                KeyEvent.VK_ESCAPE -> {
                    popup.cancel()
                    cleanupDispatcher()
                    return@KeyEventDispatcher true
                }
            }
            false
        }

        activeDispatcher = dispatcher
        kfm.addKeyEventDispatcher(dispatcher)

        val savedOffset = editor.caretModel.offset
        val selectionStart = editor.selectionModel.selectionStart
        editor.caretModel.moveToOffset(selectionStart)
        popup.showInBestPositionFor(editor)
        editor.caretModel.moveToOffset(savedOffset)
    }

    private fun buildPopupContent(scrollPane: JScrollPane, resizeGrip: MkResizeGrip): JPanel {
        val gripRow = JPanel(FlowLayout(FlowLayout.RIGHT, 0, 0))
        gripRow.isOpaque = false
        gripRow.add(resizeGrip)
        val content = JPanel(BorderLayout())
        content.add(scrollPane, BorderLayout.CENTER)
        content.add(gripRow, BorderLayout.SOUTH)
        return content
    }

    private fun sendToClaudeSession(editor: Editor, formatted: String): Boolean {
        if (!MkCommentSettings.getInstance().sendsCommentsToClaudeTerminal) return false
        val project = editor.project ?: return false
        val terminalTabName = MkSessionHeader.terminalTabName(editor.document.text)
            ?: MkClaudeTerminalSender.CLAUDE_TAB_NAME
        return MkClaudeTerminalSender.send(project, terminalTabName, formatted)
    }

    private fun cleanupDispatcher() {
        activeDispatcher?.let {
            KeyboardFocusManager.getCurrentKeyboardFocusManager().removeKeyEventDispatcher(it)
        }
        activeDispatcher = null
    }
}
