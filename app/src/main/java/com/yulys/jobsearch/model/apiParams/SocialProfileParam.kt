package com.yulys.jobsearch.model.apiParams

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

data class SocialProfileParam(
    @SerializedName("id") var id: String? = null,
    @SerializedName("profile_name") var profile_name: String? = null,
    @SerializedName("profile_url") var profile_url: String? = null,
    @SerializedName("_destroy") var _destroy: String? = null
)
