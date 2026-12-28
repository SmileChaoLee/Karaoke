package com.smile.karaoke

import android.app.Activity
import androidx.annotation.OptIn
import androidx.fragment.app.FragmentActivity
import androidx.media3.common.util.UnstableApi
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener
import com.smile.karaoke.constants.CommonConstants
import com.smile.karaoke.fragments.ComFavFragment
import com.smile.karaoke.fragments.OpenFileFragment
import com.smile.karaoke.fragments.SafPickerFragment
import com.smile.karaoke.utilities.FragmentUtil
import com.smile.karaoke.utilities.LogUtil
import com.smile.karaoke.utilities.PermissionUtil

@OptIn(UnstableApi::class)
abstract class UpBaseActivity: BaseActivity() {

    companion object {
        private const val TAG = "UpBaseActivity"
        private const val OPEN_FRAGMENT_TAG : String = "OPEN_FILES"
        private const val PICKER_FRAGMENT_TAG : String = "FILES_PICKER"
        private const val FAVORITE_FRAGMENT_TAG : String = "MY_FAVORITES"
    }

    abstract fun getOpenFileFragment(): OpenFileFragment
    abstract fun getFavoriteFragment(): ComFavFragment

    private val openFragment = getOpenFileFragment()
    private val safPickerFragment = SafPickerFragment()
    private val favoriteFragment = getFavoriteFragment()

    override fun onDestroy() {
        // openFragment = null
        // safPickerFragment = null
        // favoriteFragment = null
        super.onDestroy()
    }

    override fun askPermissions(activity: Activity): Boolean {
        LogUtil.d(TAG, "askPermissions")
        return PermissionUtil.askPermissions(this@UpBaseActivity,
            true)
    }

    override fun setTabs(activity: FragmentActivity?, tabLayout: TabLayout, containerId: Int) {
        val tabText = arrayOf(getString(R.string.open_files),
            getString(R.string.files_picker),
            getString(R.string.my_favorites))
        tabLayout.addOnTabSelectedListener(object : OnTabSelectedListener {
            val logStr = "OnTabSelectedListener"
            override fun onTabSelected(tab: TabLayout.Tab?) {
                val logStr2 = "onTabSelected"
                tab?.let {
                    // val curF = supportFragmentManager.findFragmentById(containerId)
                    // ✅ WORKS with show(): finds the fragment that is currently visible in containerId
                    val curF = supportFragmentManager.fragments.firstOrNull { frag ->
                        frag.id == containerId && frag.isVisible
                    }
                    LogUtil.d(TAG, "$logStr.$logStr2.curF = $curF")
                    when (it.position) {
                        0-> {
                            LogUtil.d(TAG, "$logStr.$logStr2.position.0")
                            supportFragmentManager.apply {
                                val existing = findFragmentByTag(OPEN_FRAGMENT_TAG)
                                        as? OpenFileFragment
                                LogUtil.d(TAG, "$logStr.$logStr2.position.0.existing = $existing")
                                if (existing == null) {
                                    FragmentUtil.beginTransaction(
                                        fm = this@apply,
                                        fragContainerId = containerId,
                                        nFragment = openFragment,
                                        fragmentTag = OPEN_FRAGMENT_TAG,
                                        currentFragment = curF
                                    )
                                } else {
                                    FragmentUtil.showFragment(
                                        fm = this@apply,
                                        nFragment = existing,
                                        currentFragment = curF
                                    )
                                }
                            }
                        }
                        1-> {
                            LogUtil.d(TAG, "$logStr.$logStr2.position.1")
                            supportFragmentManager.apply {
                                val existing = findFragmentByTag(PICKER_FRAGMENT_TAG)
                                        as? SafPickerFragment
                                LogUtil.d(TAG, "$logStr.$logStr2.position.1.existing = $existing")
                                if (existing == null) {
                                    FragmentUtil.beginTransaction(
                                        fm = supportFragmentManager,
                                        fragContainerId = containerId,
                                        nFragment = safPickerFragment,
                                        fragmentTag = PICKER_FRAGMENT_TAG,
                                        currentFragment = curF
                                    )
                                } else {
                                    FragmentUtil.showFragment(
                                        fm = this@apply,
                                        nFragment = existing,
                                        currentFragment = curF
                                    )
                                }
                            }
                        }
                        2-> {
                            LogUtil.d(TAG, "$logStr.$logStr2.position.2")
                            supportFragmentManager.apply {
                                val existing = findFragmentByTag(FAVORITE_FRAGMENT_TAG)
                                        as? ComFavFragment
                                LogUtil.d(TAG, "$logStr.$logStr2.position.2.existing = $existing")
                                if (existing == null) {
                                    FragmentUtil.beginTransaction(
                                        fm = this@apply,
                                        fragContainerId = containerId,
                                        nFragment = favoriteFragment,
                                        fragmentTag = FAVORITE_FRAGMENT_TAG,
                                        currentFragment = curF
                                    )
                                } else {
                                    FragmentUtil.showFragment(
                                        fm = this@apply,
                                        nFragment = existing,
                                        currentFragment = curF
                                    )
                                }
                            }
                        }
                        else->{
                            LogUtil.d(TAG, "$logStr.$logStr2.others")
                        }
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
                LogUtil.d(TAG, "$logStr.onTabUnselected")
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
                LogUtil.d(TAG, "$logStr.onTabReselected")
            }

        })

        tabLayout.let {
            val openTab = it.newTab()
            openTab.text = tabText[0]
            it.addTab(openTab, true)
            val pickerTab = it.newTab()
            pickerTab.text = tabText[1]
            it.addTab(pickerTab)
            val favoriteTab = it.newTab()
            favoriteTab.text = tabText[2]
            it.addTab(favoriteTab)
        }
    }

    override fun becomeVisible(tabLayout: TabLayout) {
        val index = tabLayout.selectedTabPosition
        LogUtil.d(TAG, "becomeVisible.index = $index")
        LogUtil.d(TAG, "becomeVisible.currentFocus = $currentFocus")
        val delayTime = CommonConstants.POST_DELAY_TIME
        val tabView = tabLayout.getTabAt(index)?.view
        tabView?.let {
            when (index) {
                1 -> {
                    it.postDelayed({
                        safPickerFragment.showVideoButton?.requestFocus()
                    }, delayTime)
                }
                2 -> {
                    it.postDelayed({
                            favoriteFragment.showVideoButton?.requestFocus()
                    }, delayTime)
                }
                else -> {
                    it.postDelayed({
                        openFragment.fileSearchEditText?.requestFocus()
                    }, delayTime)
                }
            }
        }
    }

    override fun becomeInVisible() {
        LogUtil.d(TAG, "becomeInVisible")
    }
}