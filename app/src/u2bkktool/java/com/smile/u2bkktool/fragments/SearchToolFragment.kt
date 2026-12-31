package com.smile.u2bkktool.fragments

import android.app.Dialog
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.graphics.drawable.toDrawable
import androidx.core.view.isNotEmpty
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.smile.karaoke.R
import com.smile.karaoke.models.SongInfo
import com.smile.karaoke.utilities.LogUtil
import com.smile.smilelibraries.utilities.ScreenUtil
import com.smile.u2bkaraoke.model.Song
import com.smile.u2bkaraoke.u2bkaok_constants.U2bKKConstants
import com.smile.karaoke.utilities.FragmentUtil
import com.smile.u2bkktool.adapters.SearchToolAdapter
import com.smile.u2bkktool.utilities.U2bKkToUtil
import com.smile.u2bplayer.fragments.SearchYTFragment
import com.smile.u2bplayer.models.U2bSingleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SearchToolFragment : SearchYTFragment() {

    companion object {
        private const val TAG : String = "SearchToolFragment"
    }

    private var dataSong: Song? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        LogUtil.d(TAG, "onCreate")
        super.onCreate(savedInstanceState)
        arguments?.let { args ->
            dataSong = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                args.getParcelable(U2bKKConstants.SEARCHED_SONG, Song::class.java)
            } else args.getParcelable(U2bKKConstants.SEARCHED_SONG)
            LogUtil.d(TAG, "onCreate.dataSong = $dataSong")
        }
    }

    override fun getMyViewAdapter() {
        myViewAdapter = SearchToolAdapter(this,
            U2bSingleton.videos, textFontSize)
    }

    override fun onItemClick(v: View?, position: Int) {
        LogUtil.d(TAG, "onItemClick.position = $position")
        /*
        if (position < 0) return
        val act = activity ?: return
        val songDesc = U2bSingleton.videos[position]
        songDesc.apply {
            ScreenUtil.showToast(act, song.songName,
                textFontSize,Toast.LENGTH_SHORT)
            // remove all selected songs because we just need one
            selectedSongs.clear()
            if (song.included == "1") {
                song.included = "0"
            } else {
                for (i in 0 until U2bSingleton.videos.size) {
                    val song = U2bSingleton.videos[i].song
                    if (song.included == "1") {
                        song.included = "0"
                        myRecyclerViewAdapter?.myNotifyItemChanged(i)
                    }
                }
                song.included = "1"
                selectedSongs.add(song)
            }
            myRecyclerViewAdapter?.myNotifyItemChanged(position)
        }
        */
    }

    override fun onItemLongClick(v: View?, position: Int): Boolean {
        val act = activity ?: return false
        if (position !in U2bSingleton.videos.indices) return false
        val songDesc = U2bSingleton.videos[position]
        selectedSongs.clear()
        selectedSongs.add(songDesc.song)

        val dialog = Dialog(act)
        val buttonPadding = (16 * resources.displayMetrics.density).toInt()
        val buttonSpacing = (8 * resources.displayMetrics.density).toInt()
        val buttons = LinearLayout(act).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(buttonSpacing, buttonSpacing, buttonSpacing, buttonSpacing)
            setBackgroundColor(Color.WHITE)
        }

        fun addActionButton(label: Int, action: () -> Unit) {
            val button = Button(act).apply {
                text = getString(label)
                setTextColor(Color.BLACK)
                textSize = 20f
                minWidth = 0
                minHeight = 0
                setPadding(buttonPadding, buttonSpacing, buttonPadding, buttonSpacing)
                setOnClickListener {
                    dialog.dismiss()
                    action()
                }
            }
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            if (buttons.isNotEmpty()) params.marginStart = buttonSpacing
            buttons.addView(button, params)
        }
        addActionButton(R.string.playString) {
            playSongs?.playSongList(selectedSongs, true)
        }
        addActionButton(R.string.saveString) {
            saveYTInfoToBackend()
        }

        dialog.setContentView(buttons)
        dialog.show()
        dialog.window?.apply {
            setBackgroundDrawable(Color.WHITE.toDrawable())
            setLayout(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return true
    }

    private fun saveYTInfoToBackend() {
        val logStr = "saveYTInfoToBackend"
        LogUtil.d(TAG, logStr)
        val act = activity ?: return
        // update the song database on the cloud
        // update the vodNo with video id and pathname with snippet.thumbnails.default.url
        dataSong?.let { dSong ->
            dSong.vodNo = selectedSongs[0].filePath
            dSong.pathname = selectedSongs[0].bitmapUrl ?: ""
            lifecycleScope.launch(Dispatchers.IO) {
                val isSuccessful = U2bKkToUtil.updateOneSongToCloud(dSong)
                withContext(Dispatchers.Main) {
                    if (isSuccessful) {
                        ScreenUtil.showToast(act,
                            dSong.songNa + " " + act.getString(R.string.succeededMessage),
                            textFontSize, Toast.LENGTH_SHORT)
                    } else {
                        ScreenUtil.showToast(act,
                            dSong.songNa + " " + act.getString(R.string.failedMessage),
                            textFontSize, Toast.LENGTH_SHORT)
                    }
                }
            }
        }
    }

    override fun playSelectedSongList(songInfos: ArrayList<SongInfo>) {
        playSongs?.playSongList(songInfos, true)
    }

    override fun setClickListeners() {
        super.setClickListeners()
        selectAllButton?.isVisible = false
        selectAllButton?.isEnabled = false
        unselectButton?.isVisible = false
        unselectButton?.isEnabled = false
        playSelectedButton?.isVisible = false
        playSelectedButton?.isEnabled = false
        addToFavoriteButton?.isVisible = false
        addToFavoriteButton?.isEnabled = false
        exitImageButton?.setOnClickListener {
            LogUtil.d(TAG, "setClickListeners.setFragmentResult.SEARCH_YT_TO_SONG")
            parentFragmentManager.setFragmentResult(
                U2bKKConstants.SEARCH_YT_TO_SONG,
                Bundle.EMPTY
            )
            FragmentUtil.returnToPrevious(activity)
        }
    }
}