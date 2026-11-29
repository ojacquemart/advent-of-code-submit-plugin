package com.github.ojacquemart.adventofcode.plugin.tree

import com.github.ojacquemart.adventofcode.plugin.http.CredentialsManager
import com.github.ojacquemart.adventofcode.plugin.stars.StarsService
import com.intellij.ui.ColoredTreeCellRenderer
import com.intellij.ui.JBColor
import com.intellij.ui.SimpleTextAttributes
import java.awt.Color
import javax.swing.JTree

class AocTreeCellRenderer : ColoredTreeCellRenderer() {

    companion object {
        private const val STAR = "★"

        // Advent of Code colours; the light theme gets darker shades to stay readable on white
        private val GOLD = JBColor(Color(0xB8, 0x86, 0x0B), Color(0xFF, 0xFF, 0x66))
        private val SILVER = JBColor(Color(0x60, 0x60, 0x90), Color(0x99, 0x99, 0xCC))

        private val GOLD_STARS = SimpleTextAttributes(SimpleTextAttributes.STYLE_PLAIN, GOLD)
        private val SILVER_STAR = SimpleTextAttributes(SimpleTextAttributes.STYLE_PLAIN, SILVER)
    }

    override fun customizeCellRenderer(
        tree: JTree,
        value: Any?,
        selected: Boolean,
        expanded: Boolean,
        leaf: Boolean,
        row: Int,
        hasFocus: Boolean,
    ) {
        // Logged out, the tree looks as it always did
        val stars = StarsService.instance.takeIf { CredentialsManager.instance.isLoggedIn }

        when (value) {
            is Day -> {
                append(value.day.toString(), SimpleTextAttributes(SimpleTextAttributes.STYLE_PLAIN, value.color))

                val year = value.yearDay.year ?: return
                when (stars?.dayStars(year, value.day)) {
                    2 -> append(" $STAR$STAR", GOLD_STARS)
                    1 -> append(" $STAR", SILVER_STAR)
                }
            }

            is Year -> {
                append(value.toString(), SimpleTextAttributes(SimpleTextAttributes.STYLE_PLAIN, Year.GREEN))

                stars?.yearTotal(value.name.toInt())?.let { total ->
                    append(" ($total", SimpleTextAttributes.GRAYED_ATTRIBUTES)
                    append(STAR, GOLD_STARS)
                    append(")", SimpleTextAttributes.GRAYED_ATTRIBUTES)
                }
            }
        }

    }

}
