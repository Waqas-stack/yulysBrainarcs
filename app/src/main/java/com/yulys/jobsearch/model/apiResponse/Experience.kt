package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Experience(
    @SerializedName("id") var id: Int? = null,
    @SerializedName("company_name") var company_name: String? = null,
    @SerializedName("job_title") var job_title: String? = null,
    @SerializedName("description") var description: String? = null,
    @SerializedName("country") var country: String? = null,
    @SerializedName("state") var state: String? = null,
    @SerializedName("decision") var decision: String? = null,
    @SerializedName("submitted_for_verification") var submitted_for_verification: Boolean = false,
    @SerializedName("continue") var continues: Boolean? = false,
    @SerializedName("is_verified") var is_verified: Boolean = false,
    @SerializedName("city") var city: String? = null,
    @SerializedName("job_type") var job_type: String? = null,
    @SerializedName("current_work") var current_work: Boolean? = false,
    @SerializedName("starting") var starting: String? = null,
    @SerializedName("ending") var ending: String? = null,
    @SerializedName("_destroy") var _destroy: String? = null
): Parcelable