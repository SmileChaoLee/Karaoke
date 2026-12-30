package com.smile.u2bkaraoke.model

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Language(
    @SerializedName("id")
    var id: Int = 0,
    @SerializedName("langNa")
    var langNa: String = ""): Parcelable