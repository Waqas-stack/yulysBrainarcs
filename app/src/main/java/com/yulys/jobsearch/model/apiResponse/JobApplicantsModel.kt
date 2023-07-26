package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

data class JobApplicantsModel(
    @SerializedName("message") var message: String,
    @SerializedName("status") var status: Int,
    @SerializedName("data") var data: ArrayList<JobApplicantsData>,
    @SerializedName("pages") var pages: Pagination? = Pagination()
)
data class JobApplicantsResponse(
    @SerializedName("message") var message: String,
    @SerializedName("status") var status: Int,
    @SerializedName("data") var data: JobApplicantsData,
    @SerializedName("pages") var pages: Pagination? = Pagination()
)

@Parcelize
data class JobApplicantsData(
    @SerializedName("id") var id: Int,
    @SerializedName("status") var status: String? = null,
    @SerializedName("resume") var resume: String? = null,
    @SerializedName("cv_url") var cv_url: String? = null,
    @SerializedName("users") var users: User? = null,
): Parcelable
