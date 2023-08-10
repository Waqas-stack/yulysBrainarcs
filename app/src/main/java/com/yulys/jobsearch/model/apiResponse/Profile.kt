package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Profile(
    @SerializedName("id") var id: Int? = null,
    @SerializedName("profile_url") var profile_url: String? = null,
    @SerializedName("_destroy") var _destroy: String? = null
): Parcelable