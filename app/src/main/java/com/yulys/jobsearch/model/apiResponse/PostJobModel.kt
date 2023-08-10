package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class PostJobModel(
    @SerializedName("message") var message:String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("data") var data : ArrayList<JobData> = arrayListOf(),
    @SerializedName("pages") var pages: Pagination? = Pagination()
): java.io.Serializable