package com.smile.u2bplayer

import android.app.Activity
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.fragment.app.FragmentActivity
import androidx.media3.common.util.UnstableApi
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.smile.karaoke.BaseActivity
import com.smile.karaoke.R
import com.smile.karaoke.constants.CommonConstants
import com.smile.karaoke.utilities.LogUtil
import com.smile.karaoke.utilities.PermissionUtil
import com.smile.u2bkaraoke.utilities.U2bKaOkUtil
import com.smile.u2bplayer.fragments.SearchYTFragment
import com.smile.u2bplayer.fragments.U2bPlayFavFragment
import com.smile.u2bplayer.fragments.U2bPlayFragment
import com.smile.u2bplayer.models.U2bSingleton

@OptIn(UnstableApi::class)
abstract class U2bBaseActivity : BaseActivity() {

    companion object {
        private var TAG : String = "U2bBaseActivity"
        private const val SEARCH_FRAGMENT_TAG : String = "SearchVideos"
        private const val U2B_FAV_FRAGMENT_TAG : String = "U2bSearchFavorites"
    }
    abstract fun getSearchFragment(): SearchYTFragment

    private var tab0Fragment: androidx.fragment.app.Fragment? = null
    private lateinit var searchFragment: SearchYTFragment
    private val u2bPFFragment = U2bPlayFavFragment()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LogUtil.d(TAG, "onCreate")
        U2bSingleton.videos.clear() // moved from SearchVideosFragment
        searchFragment = getSearchFragment()
    }
    override fun onDestroy() {
        LogUtil.d(TAG, "onDestroy")
        U2bSingleton.videos.clear() // moved from SearchVideosFragment
        super.onDestroy()
    }

    // implement abstract methods of BackActivity
    override fun getFragment(): U2bPlayFragment {
        LogUtil.d(TAG, "getFragment")
        return U2bPlayFragment()
    }

    override fun askPermissions(activity: Activity): Boolean {
        LogUtil.d(TAG, "askPermissions")
        return PermissionUtil.askPermissions(this@U2bBaseActivity,
            false)
    }
    // End of implementing abstract methods of BackActivity

    override fun setTabs(activity: FragmentActivity?, tabLayout: TabLayout, containerId: Int) {
        val tabText = arrayOf(getString(R.string.search_videos), getString(R.string.my_favorites))
        tabLayout.addOnTabSelectedListener(object : OnTabSelectedListener {
            val logStr = "OnTabSelectedListener"
            override fun onTabSelected(tab: TabLayout.Tab?) {
                val logStr2 = "onTabSelected"
                tab?.let {
                    when (it.position) {
                        0-> {
                            LogUtil.d(TAG, "$logStr.$logStr2.position = 0")
                            supportFragmentManager.apply {
                                val curF = findFragmentById(containerId)
                                LogUtil.d(TAG, "$logStr.$logStr2.position = 0.curF = $curF")
                                if (curF == null) {
                                    U2bKaOkUtil.beginTransaction(
                                        fm = this@apply,
                                        fragContainerId = containerId,
                                        nFragment = searchFragment,
                                        fragmentTag = SEARCH_FRAGMENT_TAG
                                    )
                                } else {
                                    val favF = findFragmentByTag(U2B_FAV_FRAGMENT_TAG)
                                    if (favF != null && favF.isVisible) {
                                        LogUtil.d(TAG, "$logStr.$logStr2.position 0.setFragmentResult.BACK_FROM_FAVORITES")
                                        setFragmentResult(
                                            CommonConstants.BACK_FROM_FAVORITES,
                                            Bundle.EMPTY
                                        )
                                        beginTransaction().apply {
                                            hide(favF)
                                            val showF = tab0Fragment ?: searchFragment
                                            show(showF)
                                            commit()
                                        }
                                        executePendingTransactions()
                                    }
                                }
                            }
                        }
                        1-> {
                            LogUtil.d(TAG, "$logStr.$logStr2.position = 1")
                            val existing = supportFragmentManager
                                .findFragmentByTag(U2B_FAV_FRAGMENT_TAG) as? U2bPlayFavFragment
                            LogUtil.d(TAG, "$logStr.$logStr2.position 1.existing = $existing")
                            val curF = supportFragmentManager.findFragmentById(containerId)
                            LogUtil.d(TAG, "$logStr.$logStr2.position 1.curF = $curF")
                            if (curF != null && curF !is U2bPlayFavFragment) {
                                tab0Fragment = curF
                            }
                            supportFragmentManager.let { fm ->
                                fm.beginTransaction().apply {
                                    if (curF != null && curF !is U2bPlayFavFragment) {
                                        hide(curF)
                                    }
                                    if (existing != null) {
                                        LogUtil.d(TAG, "$logStr.$logStr2.position 1.setFragmentResult.SELECT_TO_FAVORITES")
                                        fm.setFragmentResult(
                                            CommonConstants.SELECT_TO_FAVORITES,
                                            Bundle.EMPTY
                                        )
                                        show(existing)
                                    } else {
                                        add(containerId, u2bPFFragment, U2B_FAV_FRAGMENT_TAG)
                                    }
                                    commit()
                                }
                                fm.executePendingTransactions()
                            }
                        }
                        else->{
                            LogUtil.d(TAG, "$logStr.$logStr2.others")
                        }
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
                LogUtil.d(TAG, "OnTabSelectedListener.onTabUnselected")
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
                LogUtil.d(TAG, "OnTabSelectedListener.onTabReselected")
            }

        })

        tabLayout.let {
            val searchTab = it.newTab()
            searchTab.text = tabText[0]
            it.addTab(searchTab, true)
            val favoriteTab = it.newTab()
            favoriteTab.text = tabText[1]
            it.addTab(favoriteTab)
        }
    }

    override fun becomeVisible(tabLayout: TabLayout) {
        val logStr = "becomeVisible"
        val index = tabLayout.selectedTabPosition
        LogUtil.d(TAG, "$logStr.index = $index")
        LogUtil.d(TAG, "$logStr.currentFocus = $currentFocus")
        val delayTime = 600L
        val tabView = tabLayout.getTabAt(index)?.view
        tabView?.let { tab ->
            when (index) {
                0 -> {
                    LogUtil.d(TAG, "$logStr.index.0")
                    tab.postDelayed({
                        searchFragment.showVideoButton?.requestFocus()
                    }, delayTime)
                }
                1 -> {
                    LogUtil.d(TAG, "$logStr.index.1")
                    tab.postDelayed( {
                        u2bPFFragment.showVideoButton?.requestFocus()
                    }, delayTime)
                }
            }
        }
    }

    override fun becomeInVisible() {
        LogUtil.d(TAG, "becomeInVisible")
    }
}