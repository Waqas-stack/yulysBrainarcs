package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Education(
    @SerializedName("id") var id: Int? = null,
    @SerializedName("institution") var institution: String? = null,
    @SerializedName("degree") var degree: String? = null,
    @SerializedName("degree_type") var degree_type: String? = null,
    @SerializedName("decision") var decision: String? = null,
    @SerializedName("submitted_for_verification") var submitted_for_verification: Boolean = false,
    @SerializedName("continue") var continues: Boolean? = false,
    @SerializedName("is_verified") var is_verified: Boolean = false,
    @SerializedName("study_from") var study_from: String? = null,
    @SerializedName("study_to") var study_to: String? = null,
    @SerializedName("major") var major: String? = null,
    @SerializedName("_destroy") var _destroy: String? = null
): Parcelable
