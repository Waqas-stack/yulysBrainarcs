package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class SearchJobModel(
    @SerializedName("message") var message:String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("pagination") var pagination: Pagination? = Pagination(),
    @SerializedName("data") var data : ArrayList<JobData> = arrayListOf()
)