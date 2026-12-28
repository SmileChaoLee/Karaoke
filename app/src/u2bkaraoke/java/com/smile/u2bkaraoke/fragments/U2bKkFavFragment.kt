package com.smile.u2bkaraoke.fragments

import android.view.View
import com.smile.u2bplayer.fragments.U2bFavFragment

class U2bKkFavFragment : U2bFavFragment() {
    // overriding the methods of ComFavFragment
    override fun setClickListeners() {
        exitImageButton?.apply {
            visibility = View.INVISIBLE
            isEnabled = false
        }
    }
}