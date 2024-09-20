package com.yulys.jobsearch.model.apiParams

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

data class ExperienceParam(
    @SerializedName("id") var id: String? = null,
    @SerializedName("company_name") var company_name: String? = null,
    @SerializedName("job_title") var job_title: String? = null,
    @SerializedName("description") var description: String? = null,
    @SerializedName("country") var country: String? = null,
    @SerializedName("state") var state: String? = null,
    @SerializedName("city") var city: String? = null,
    @SerializedName("job_type") var job_type: String? = null,
    @SerializedName("current_work") var current_work: String? = null,
    @SerializedName("starting") var starting: String? = null,
    @SerializedName("ending") var ending: String? = null,
    @SerializedName("_destroy") var _destroy: String? = null
)
