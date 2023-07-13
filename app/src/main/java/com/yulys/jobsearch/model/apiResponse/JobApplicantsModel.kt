package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class JobApplicantsModel(
    @SerializedName("message") var message: String,
    @SerializedName("status") var status: Int,
    @SerializedName("data") var data: ArrayList<User>,
    @SerializedName("pages") var pages: Pagination? = Pagination()
)
