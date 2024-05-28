package com.yulys.jobsearch.model.apiParams

import com.google.gson.annotations.SerializedName

data class EducationParam(
    @SerializedName("id") var id: String? = null,
    @SerializedName("institution") var institution: String? = null,
    @SerializedName("degree") var degree: String? = null,
    @SerializedName("degree_type") var degree_type: String? = null,
    @SerializedName("continue") var continues: String? = null,
    @SerializedName("study_from") var study_from: String? = null,
    @SerializedName("study_to") var study_to: String? = null,
    @SerializedName("major") var major: String? = null,
    @SerializedName("_destroy") var _destroy: String? = null
)