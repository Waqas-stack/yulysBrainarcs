package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class BoostJobList(
    @SerializedName("message") var message:String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("data") var data : ArrayList<BoostJob> = arrayListOf()
)