package com.smile.u2bplayer.fragments

import android.graphics.Bitmap
import android.os.Bundle
import android.view.View
import com.smile.karaoke.fragments.ComFavFragment
import com.smile.karaoke.models.SongInfo
import com.smile.karaoke.utilities.ImageUtil
import com.smile.karaoke.utilities.LogUtil
import com.smile.u2bkaraoke.u2bkaok_constants.U2bKKConstants
import com.smile.u2bplayer.utilities.U2bPlayerUtil

class U2bPlayFavFragment : ComFavFragment() {

    companion object {
        private const val TAG: String = "U2bPFFragment"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        LogUtil.d(TAG, "onCreate")
        super.onCreate(savedInstanceState)
        parentFragmentManager.setFragmentResultListener(
            U2bKKConstants.RETURN_FROM_FRAGMENT,
            this
        ) { _, _ ->
            // do nothing for now
        }
    }

    // overriding the methods of ComFavFragment
    override fun decoderButtonVisibility(): Int {
        return View.GONE
    }

    override suspend fun getVideoThumbNail(song: SongInfo): Bitmap? {
        val act = activity ?: return null
        var bm: Bitmap? = null
        try {
            bm = ImageUtil.getBitmapFromUri(act, song.bitmapUrl)
        } catch (ex: Exception) {
            LogUtil.e(TAG, "getVideoThumbNail.setDataSource.Exception:", ex)
        }
        return bm
    }

    override fun getFavDatabaseName(): String {
        return U2bPlayerUtil.getFavDatabaseName()
    }
    // end of overriding the methods of ComFavFragment

    // overriding the methods of ItemsBaseFragment
    override fun gridSpanCount(): Int {
        val act = activity ?: return 1
        return U2bPlayerUtil.gridSpanCount(act)
    }
    // end of overriding the methods of ItemsBaseFragment
}