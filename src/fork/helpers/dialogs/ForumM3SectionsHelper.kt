package desu.inugram.helpers.dialogs

import android.content.res.ColorStateList
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.InsetDrawable
import android.graphics.drawable.RippleDrawable
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import desu.inugram.InuConfig
import org.telegram.messenger.AndroidUtilities
import org.telegram.tgnet.TLRPC
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Cells.DialogCell

object ForumM3SectionsHelper {

    private const val SIDE_MARGIN_DP = 8f
    private const val OUTER_DP = 20f
    private const val INNER_DP = 4f
    private const val GAP_DP = 1f

    private val applied = java.util.WeakHashMap<View, Int>()

    @JvmStatic
    fun isEnabled(): Boolean = InuConfig.FORUM_M3_SECTIONS.value

    private fun sectionOf(topic: TLRPC.TL_forumTopic?): Int = when {
        topic == null -> -1
        topic.pinned -> 1
        else -> 0
    }

    private fun cardBackground(first: Boolean, last: Boolean): InsetDrawable {
        val gap = AndroidUtilities.dp(GAP_DP)
        val top = AndroidUtilities.dp(if (first) OUTER_DP else INNER_DP).toFloat()
        val bottom = AndroidUtilities.dp(if (last) OUTER_DP else INNER_DP).toFloat()
        val bgColor = Theme.getColor(Theme.key_windowBackgroundWhite)
        val selectorColor = Theme.getColor(Theme.key_listSelector)
        fun layer(color: Int) = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(color)
            cornerRadii = floatArrayOf(top, top, top, top, bottom, bottom, bottom, bottom)
        }
        val ripple = RippleDrawable(ColorStateList.valueOf(selectorColor), layer(bgColor), layer(-1))
        return InsetDrawable(ripple, 0, if (first) gap * 3 else gap, 0, if (last) gap * 3 else 0)
    }

    private fun appearanceKey(first: Boolean, last: Boolean): Int {
        val shape = (if (first) 1 else 0) or (if (last) 2 else 0)
        val bgColor = Theme.getColor(Theme.key_windowBackgroundWhite)
        val selectorColor = Theme.getColor(Theme.key_listSelector)
        return 31 * (31 * shape + bgColor) + selectorColor
    }

    @JvmStatic
    fun style(view: View, prev: TLRPC.TL_forumTopic?, topic: TLRPC.TL_forumTopic?, next: TLRPC.TL_forumTopic?) {
        if (view !is DialogCell) return
        if (!isEnabled()) {
            if (view.background is InsetDrawable) view.background = null
            return
        }
        val sec = sectionOf(topic)
        val first = sectionOf(prev) != sec
        val last = sectionOf(next) != sec
        val code = appearanceKey(first, last)
        if (applied[view] != code || view.background !is InsetDrawable) {
            applied[view] = code
            view.background = cardBackground(first, last)
        }
    }

    @JvmStatic
    fun attach(listView: RecyclerView) {
        listView.addItemDecoration(object : RecyclerView.ItemDecoration() {
            override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                if (!isEnabled() || view !is DialogCell) {
                    outRect.set(0, 0, 0, 0)
                    return
                }
                val m = AndroidUtilities.dp(SIDE_MARGIN_DP)
                outRect.set(m, 0, m, 0)
            }

            override fun onDraw(c: Canvas, parent: RecyclerView, state: RecyclerView.State) {
                if (isEnabled()) c.drawColor(Theme.getColor(Theme.key_windowBackgroundGray))
            }
        })
    }
}
