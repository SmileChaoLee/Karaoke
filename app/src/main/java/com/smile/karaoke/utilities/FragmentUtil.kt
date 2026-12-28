package com.smile.karaoke.utilities

import android.os.Handler
import android.os.Looper
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager

object FragmentUtil {

    private const val TAG = "FragmentUtil"
    const val FRAGMENT_TAG = "UtilFragmentTag"

    fun returnToPrevious(activity: FragmentActivity?) {
        activity?.supportFragmentManager?.popBackStack()
    }

    fun beginTransaction(fm: FragmentManager,
                         fragContainerId: Int,
                         nFragment: Fragment,
                         fragmentTag: String? = null,
                         currentFragment: Fragment? = null
    ) {
        LogUtil.d(TAG, "beginTransaction.fm.isStateSaved = ${fm.isStateSaved}")
        Handler(Looper.getMainLooper()).post {
            val fTag = fragmentTag ?: FRAGMENT_TAG
            val curF = currentFragment ?: fm.findFragmentById(fragContainerId)
            fm.beginTransaction().apply {
                if (curF != null) {
                    hide(curF)
                    add(fragContainerId, nFragment, fTag)
                } else {
                    replace(fragContainerId, nFragment, fTag)
                }
                addToBackStack(null)
                commit()
            }
            fm.executePendingTransactions()
        }
    }

    fun showFragment(fm: FragmentManager,
                     nFragment: Fragment,
                     currentFragment: Fragment? = null
    ) {
        fm.beginTransaction().apply {
            if (currentFragment != null) {
                hide(currentFragment)
            }
            show(nFragment)
            commit()
        }
        fm.executePendingTransactions()
    }
}