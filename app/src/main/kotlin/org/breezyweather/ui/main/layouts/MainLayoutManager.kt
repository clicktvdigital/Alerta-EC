/*
 * This file is part of Breezy Weather.
 *
 * Breezy Weather is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by the
 * Free Software Foundation, version 3 of the License.
 *
 * Breezy Weather is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Breezy Weather. If not, see <https://www.gnu.org/licenses/>.
 */

package org.breezyweather.ui.main.layouts

import android.content.Context
import android.view.FocusFinder
import android.view.View
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainLayoutManager(
    context: Context,
    spanCount: Int,
) : GridLayoutManager(context, spanCount, RecyclerView.VERTICAL, false) {

    private var mDataSetChanged = false
    private val childHeightMap = mutableMapOf<Int, Int>()

    init {
        recycleChildrenOnDetach = true
    }

    private var attachedRecyclerView: RecyclerView? = null

    override fun onAttachedToWindow(view: RecyclerView) {
        super.onAttachedToWindow(view)
        attachedRecyclerView = view
    }

    override fun onDetachedFromWindow(view: RecyclerView, recycler: RecyclerView.Recycler) {
        super.onDetachedFromWindow(view, recycler)
        attachedRecyclerView = null
    }

    /**
     * Remote control / D-pad: when ↓/↑ finds no further focusable view inside the list, scroll the list instead of
     * letting focus escape to the toolbar, so every block (also long text-only blocks) can be reached and read.
     */
    override fun onInterceptFocusSearch(focused: View, direction: Int): View? {
        val list = attachedRecyclerView ?: return null
        val sign = when (direction) {
            View.FOCUS_DOWN -> 1
            View.FOCUS_UP -> -1
            else -> return null
        }
        if (FocusFinder.getInstance().findNextFocus(list, focused, direction) != null) return null
        if (!list.canScrollVertically(sign)) return null
        list.smoothScrollBy(0, sign * list.height * 2 / 3)
        return focused
    }

    override fun onAdapterChanged(oldAdapter: RecyclerView.Adapter<*>?, newAdapter: RecyclerView.Adapter<*>?) {
        super.onAdapterChanged(oldAdapter, newAdapter)
        scrollToPosition(0)
        mDataSetChanged = true
    }

    override fun onItemsChanged(recyclerView: RecyclerView) {
        super.onItemsChanged(recyclerView)
        scrollToPosition(0)
        childHeightMap.clear()
        mDataSetChanged = true
    }

    override fun onLayoutChildren(recycler: RecyclerView.Recycler, state: RecyclerView.State) {
        if (mDataSetChanged) {
            removeAndRecycleAllViews(recycler)
            mDataSetChanged = false
        }
        super.onLayoutChildren(recycler, state)
    }

    /**
     * Source: https://stackoverflow.com/a/50925862
     */
    override fun onLayoutCompleted(state: RecyclerView.State?) {
        super.onLayoutCompleted(state)
        for (i in 0 until childCount) {
            getChildAt(i)?.let {
                childHeightMap[getPosition(it)] = it.height
            }
        }
    }

    override fun computeVerticalScrollOffset(state: RecyclerView.State): Int {
        if (childCount == 0) {
            return 0
        }

        return getChildAt(0)?.let { firstVisibleChild ->
            heightOfRowsBefore(getPosition(firstVisibleChild)) - firstVisibleChild.y.toInt()
        } ?: 0
    }

    /**
     * Height of every full row above [position]. Half-size cards share a row (several per row on wide
     * TV screens), so summing every item's height overestimated the offset. That made
     * canScrollVertically(1) report "end of list" too early and the remote could not reach the
     * bottom cards.
     */
    private fun heightOfRowsBefore(position: Int): Int {
        var total = 0
        var rowHeight = 0
        for (p in 0 until position) {
            if (p > 0 && spanSizeLookup.getSpanIndex(p, spanCount) == 0) {
                total += rowHeight
                rowHeight = 0
            }
            rowHeight = maxOf(rowHeight, childHeightMap[p] ?: 0)
        }
        // The row containing [position] is not above it; only count the last row if it is complete.
        val positionStartsRow = position == 0 || spanSizeLookup.getSpanIndex(position, spanCount) == 0
        return if (positionStartsRow) total + rowHeight else total
    }
}
/* ) : LinearLayoutManager(context, RecyclerView.VERTICAL, false) {
    @get:Px
    @Px
    var scrollOffset = 0
        private set

    @Px
    private var mMeasuredHeight = 0
    private var mDataSetChanged = true

    override fun onDetachedFromWindow(view: RecyclerView, recycler: Recycler) {
        super.onDetachedFromWindow(view, recycler)
        removeAndRecycleAllViews(recycler)
    }

    override fun generateDefaultLayoutParams() = RecyclerView.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.WRAP_CONTENT
    )

    override fun onAdapterChanged(oldAdapter: RecyclerView.Adapter<*>?, newAdapter: RecyclerView.Adapter<*>?) {
        super.onAdapterChanged(oldAdapter, newAdapter)
        mDataSetChanged = true
    }

    override fun onItemsChanged(recyclerView: RecyclerView) {
        super.onItemsChanged(recyclerView)
        mDataSetChanged = true
    }

    override fun onLayoutChildren(recycler: Recycler, state: RecyclerView.State) {
        if (mDataSetChanged) {
            removeAndRecycleAllViews(recycler)
        } else {
            detachAndScrapAttachedViews(recycler)
        }
        if (state.itemCount == 0 || state.isPreLayout) {
            return
        }
        if (itemCount == 0) {
            return
        }
        var y = 0
        if (!clipToPadding) {
            y += paddingTop
        }
        var childHeight: Int
        var params: MarginLayoutParams
        for (i in 0 until itemCount) {
            val child = recycler.getViewForPosition(i)
            addView(child)
            measureChildWithMargins(child, 0, 0)
            childHeight = getDecoratedMeasuredHeight(child)
            params = child.layoutParams as MarginLayoutParams
            layoutDecoratedWithMargins(
                child,
                paddingLeft,
                y,
                width - paddingRight,
                y + childHeight + params.topMargin + params.bottomMargin
            )
            y += childHeight + params.topMargin + params.bottomMargin
        }
        if (!clipToPadding) {
            y += paddingBottom
        }
        mMeasuredHeight = y
        if (mDataSetChanged) {
            scrollOffset = 0
            mDataSetChanged = false
        } else {
            val oldOffset = scrollOffset
            scrollOffset = 0
            scrollVerticallyBy(oldOffset, recycler, state)
        }
    }

    override fun canScrollVertically() = true

    override fun scrollVerticallyBy(dy: Int, recycler: Recycler, state: RecyclerView.State): Int {
        // dy : + ===> content scroll up.   / show bottom content.
        //      - ===> content scroll down. / show top content.
        if (childCount == 0 || dy == 0 || height > mMeasuredHeight) return 0
        var consumed = dy
        if (scrollOffset + consumed + height > mMeasuredHeight) {
            consumed = mMeasuredHeight - scrollOffset - height
        } else if (scrollOffset + consumed < 0) {
            consumed = -scrollOffset
        }
        scrollOffset += consumed
        offsetChildrenVertical(-consumed)
        return consumed
    }

    override fun computeVerticalScrollOffset(state: RecyclerView.State) = scrollOffset

    override fun computeVerticalScrollRange(state: RecyclerView.State) = mMeasuredHeight

    override fun computeVerticalScrollExtent(state: RecyclerView.State) = height
}*/
