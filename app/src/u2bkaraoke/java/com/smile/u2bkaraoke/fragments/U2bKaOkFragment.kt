package com.smile.u2bkaraoke.fragments

import android.content.res.Configuration
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.view.isVisible
import com.smile.karaoke.R
import com.smile.karaoke.constants.CommonConstants
import com.smile.karaoke.utilities.LogUtil
import com.smile.smilelibraries.utilities.ScreenUtil
import com.smile.u2bkaraoke.interfaces.U2bKkFunc
import com.smile.u2bkaraoke.u2bkaok_constants.U2bKKConstants
import com.smile.karaoke.utilities.FragmentUtil

class U2bKaOkFragment: U2bKKBaseFragment() {

    companion object {
        private const val TAG = "U2bKaOkFragment"
    }

    var allSongOrderButton: Button? = null
    var singerOrderButton: Button? = null
    var newSongOrderButton: Button? = null
    var hotSongOrderButton: Button? = null
    var personalizedButton: Button? = null
    private var mU2bKkFunc: U2bKkFunc? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        LogUtil.d(TAG, "onCreate")
        super.onCreate(savedInstanceState)
        parentFragmentManager.setFragmentResultListener(
            CommonConstants.BACK_FROM_FAVORITES,
            this
        ) { _, _ ->
            // Re-fetches using the existing pageNo, filterString, and spinner selections
            LogUtil.d(TAG, "onCreate.setFragmentResultListener.BACK_FROM_FAVORITES")
        }
        activity?.let {
            if (it is U2bKkFunc) mU2bKkFunc = it
            LogUtil.d(TAG, "onCreate.u2bKkFunc = $mU2bKkFunc")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?): View? {
        LogUtil.d(TAG, "onCreateView")
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_u2bkaok,
            container, false)

        // commented out because moving to onViewCreated()
        // Make the root view focusable
        // Allows it to receive focus when touched
        // view.isFocusableInTouchMode = true
        // view.isFocusable = true
        // view.requestFocus()
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        LogUtil.d(TAG, "onViewCreated")
        // val fragContainerId = this.id   // container id of the fragment
        // val fragManager = activity?.supportFragmentManager
        view.apply {
            allSongOrderButton = findViewById(R.id.allSongOrderButton)
            ScreenUtil.resizeTextSize(allSongOrderButton, textFontSize)
            singerOrderButton = findViewById(R.id.singerOrderButton)
            ScreenUtil.resizeTextSize(singerOrderButton, textFontSize)
            newSongOrderButton = findViewById(R.id.newSongOrderButton)
            ScreenUtil.resizeTextSize(newSongOrderButton, textFontSize)
            hotSongOrderButton = findViewById(R.id.hotSongOrderButton)
            ScreenUtil.resizeTextSize(hotSongOrderButton, textFontSize)
            personalizedButton = findViewById(R.id.personalizedButton)
            ScreenUtil.resizeTextSize(personalizedButton, textFontSize)
            personalizedButton?.isVisible = false    // not used for now
        }

        super.onViewCreated(view, savedInstanceState)
        exitImageButton?.nextFocusUpId = R.id.personalizedButton
        showVideoButton?.nextFocusUpId = R.id.personalizedButton
        allSongOrderButton?.nextFocusUpId = selectTab?.view?.id ?: R.id.allSongOrderButton
        selectTab?.view?.nextFocusDownId = R.id.singerOrderButton
        favoriteTab?.view?.nextFocusDownId = R.id.singerOrderButton
    }

    override fun onResume() {
        super.onResume()
        LogUtil.d(TAG, "onResume")
        allSongOrderButton?.postDelayed({
            allSongOrderButton?.requestFocus()
        }, 1000)
    }

    override fun onPause() {
        LogUtil.d(TAG, "onPause")
        super.onPause()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        LogUtil.d(TAG, "onConfigurationChanged")
        super.onConfigurationChanged(newConfig)
    }

    override fun onDestroy() {
        LogUtil.d(TAG, "onDestroy")
        super.onDestroy()
    }

    override fun setClickListeners() {
        super.setClickListeners()
        val act = activity ?: return
        val kkFunc = mU2bKkFunc ?: return
        allSongOrderButton?.setOnClickListener {
            mFragManager?.let { fm ->
                val nFragment = kkFunc.getSongListFragment().apply {
                    arguments = Bundle().apply {
                        putInt(U2bKKConstants.ORDERED_FROM, U2bKKConstants.ALL_SONG_ORDER)
                    }
                }
                FragmentUtil.beginTransaction(
                    fm = fm,
                    fragContainerId = fragContainerId,
                    nFragment = nFragment,
                    currentFragment = this@U2bKaOkFragment
                )
            }
        }
        singerOrderButton?.setOnClickListener {
            mFragManager?.let { fm ->
                val nFragment = SingerListFragment()
                FragmentUtil.beginTransaction(
                    fm = fm,
                    fragContainerId = fragContainerId,
                    nFragment = nFragment,
                    currentFragment = this@U2bKaOkFragment
                )
            }
        }
        newSongOrderButton?.setOnClickListener {
            mFragManager?.let { fm ->
                val nFragment = kkFunc.getSongListFragment().apply {
                    arguments = Bundle().apply {
                        putInt(U2bKKConstants.ORDERED_FROM, U2bKKConstants.NEW_SONG_ORDER)
                        val listTitle = act.getString(R.string.newString)
                        putString(U2bKKConstants.SONG_LIST_TITLE, listTitle)
                    }
                }
                FragmentUtil.beginTransaction(
                    fm = fm,
                    fragContainerId = fragContainerId,
                    nFragment = nFragment,
                    currentFragment = this@U2bKaOkFragment
                )
            }
        }
        hotSongOrderButton?.setOnClickListener {
            mFragManager?.let { fm ->
                val nFragment = kkFunc.getSongListFragment().apply {
                    arguments = Bundle().apply {
                        putInt(U2bKKConstants.ORDERED_FROM, U2bKKConstants.HOT_SONG_ORDER)
                        val listTitle = act.getString(R.string.hotString)
                        putString(U2bKKConstants.SONG_LIST_TITLE, listTitle)
                    }
                }
                FragmentUtil.beginTransaction(
                    fm = fm,
                    fragContainerId = fragContainerId,
                    nFragment = nFragment,
                    currentFragment = this@U2bKaOkFragment
                )
            }
        }
        personalizedButton?.setOnClickListener {
            mFragManager?.let { fm ->
                // val nFragment = LangListFragment()
                // U2bKaOkUtil.beginTransaction(fm, fragContainerId, nFragment)
            }
        }
        exitImageButton?.setOnClickListener {
            activity?.finish()
        }
    }
}