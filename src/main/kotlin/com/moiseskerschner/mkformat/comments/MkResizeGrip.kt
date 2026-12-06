package com.moiseskerschner.mkformat.comments

import com.intellij.openapi.ui.popup.JBPopup
import com.intellij.ui.JBColor
import com.intellij.util.ui.JBUI
import java.awt.Cursor
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.Point
import java.awt.RenderingHints
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import javax.swing.JComponent

class MkResizeGrip : JComponent() {

    private var popup: JBPopup? = null
    private var dragStartOnScreen: Point? = null
    private var sizeAtDragStart: Dimension? = null

    init {
        cursor = Cursor.getPredefinedCursor(Cursor.SE_RESIZE_CURSOR)
        preferredSize = Dimension(JBUI.scale(GRIP_SIZE), JBUI.scale(GRIP_SIZE))
        toolTipText = "Drag to resize"
        val dragHandler = createDragHandler()
        addMouseListener(dragHandler)
        addMouseMotionListener(dragHandler)
    }

    fun attachTo(popup: JBPopup) {
        this.popup = popup
    }

    private fun createDragHandler(): MouseAdapter = object : MouseAdapter() {
        override fun mousePressed(event: MouseEvent) {
            dragStartOnScreen = event.locationOnScreen
            sizeAtDragStart = popup?.content?.size
        }

        override fun mouseDragged(event: MouseEvent) {
            val start = dragStartOnScreen ?: return
            val startSize = sizeAtDragStart ?: return
            val target = popup ?: return
            val newWidth = startSize.width + event.locationOnScreen.x - start.x
            val newHeight = startSize.height + event.locationOnScreen.y - start.y
            target.size = Dimension(
                maxOf(newWidth, JBUI.scale(MIN_POPUP_WIDTH)),
                maxOf(newHeight, JBUI.scale(MIN_POPUP_HEIGHT))
            )
        }
    }

    override fun paintComponent(graphics: Graphics) {
        val g = graphics as Graphics2D
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g.color = JBColor.GRAY
        val margin = JBUI.scale(GRIP_MARGIN)
        val step = JBUI.scale(GRIP_LINE_STEP)
        val right = width - margin
        val bottom = height - margin
        for (lineIndex in 1..GRIP_LINE_COUNT) {
            val offset = lineIndex * step
            g.drawLine(right - offset, bottom, right, bottom - offset)
        }
    }

    companion object {

        private const val GRIP_SIZE = 14
        private const val GRIP_MARGIN = 2
        private const val GRIP_LINE_STEP = 4
        private const val GRIP_LINE_COUNT = 3
        private const val MIN_POPUP_WIDTH = 200
        private const val MIN_POPUP_HEIGHT = 60

    }

}
