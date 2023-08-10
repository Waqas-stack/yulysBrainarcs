package com.yulys.jobsearch.model.apiParams

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

data class ProjectParam(
    @SerializedName("id") var id: String? = null,
    @SerializedName("project_name") var project_name: String? = null,
    @SerializedName("project_url") var project_url: String? = null,
    @SerializedName("currently_ongoing") var currently_ongoing: String? = null,
    @SerializedName("start_date") var start_date: String? = null,
    @SerializedName("end_date") var end_date: String? = null,
    @SerializedName("description") var description: String? = null,
    @SerializedName("_destroy") var _destroy: String? = null
)
