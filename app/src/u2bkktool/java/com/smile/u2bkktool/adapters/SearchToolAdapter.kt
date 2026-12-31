package com.smile.u2bkktool.adapters

import android.view.View
import com.smile.karaoke.interfaces.RecyclerItemListener
import com.smile.karaoke.models.SongDescription
import com.smile.karaoke.utilities.LogUtil
import com.smile.u2bplayer.adapters.U2bRecyclerAdapter

class SearchToolAdapter(
    private val itemListener: RecyclerItemListener,
    mList: ArrayList<SongDescription>,
    textFontSize: Float
) : U2bRecyclerAdapter(itemListener, mList, textFontSize) {

    companion object {
        private const val TAG = "SearchToolAdapter"
    }

    override fun onBindViewHolder(holder: MyViewHolder, position: Int) {
        super.onBindViewHolder(holder, position)
        LogUtil.d(TAG, "onBindViewHolder")
        holder.itemView.setOnLongClickListener { view: View ->
            itemListener.onItemLongClick(view, holder.bindingAdapterPosition)
        }
    }
}