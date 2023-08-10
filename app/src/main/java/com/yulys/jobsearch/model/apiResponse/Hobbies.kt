package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Hobbies(
    @SerializedName("id") var id: Int? = null,
    @SerializedName("title") var title: String? = null
): Parcelable
