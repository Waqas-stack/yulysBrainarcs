package com.yulys.jobsearch.model.apiParams

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

data class PublicationParam(
    @SerializedName("id") var id: String? = null,
    @SerializedName("title") var title: String? = null,
    @SerializedName("link") var link: String? = null,
    @SerializedName("month") var month: String? = null,
    @SerializedName("description") var description: String? = null,
    @SerializedName("_destroy") var _destroy: String? = null
)