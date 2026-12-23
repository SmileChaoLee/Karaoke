package com.smile.u2bkaraoke2

import android.app.Activity
import android.widget.FrameLayout
import android.widget.LinearLayout
import com.google.android.ads.nativetemplates.TemplateView
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.initialization.InitializationStatus
import com.smile.karaoke.SmileAppBase
import com.smile.karaoke.utilities.LogUtil
import com.smile.nativetemplates_models.GoogleAdMobNativeTemplate
import com.smile.smilelibraries.google_ads_util.AdMobInterstitial
import com.smile.smilelibraries.show_banner_ads.SetBannerAdView
import com.smile.u2bkaraoke.dagger.interfaces.DaggerU2bKaOkComponent

class U2bKaraokeApp2 : SmileAppBase() {
    companion object {
        private const val TAG = "U2bKaraokeApp"
        val appCompBuilder = DaggerU2bKaOkComponent.builder()!!
        val appComponent = appCompBuilder.build()
    }

    override fun onCreate() {
        LogUtil.d(TAG, "onCreate")
        super.onCreate()
    }

    override fun initAds() {
        LogUtil.d(TAG, "initAds.return null")
    }

    override fun showBannerAd(activity: Activity?, bannerLayout: LinearLayout?): SetBannerAdView? {
        LogUtil.d(TAG, "showBannerAd.return null")
        return null
    }

    override fun getInterstitial(): AdMobInterstitial? {
        LogUtil.d(TAG, "getInterstitial.return null")
        return null
    }

    override fun getNativeTemplate(activity: Activity?, nativeLayout: FrameLayout?,
                                  nativeAdView: TemplateView?)
            : GoogleAdMobNativeTemplate? {
        LogUtil.d(TAG, "getNativeTemplate.return null")
        return null
    }
}