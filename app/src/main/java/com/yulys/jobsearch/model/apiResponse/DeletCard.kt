package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class DeleteCardResponse(
    @SerializedName("message") var message: String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("data") var data: ArrayList<Any> = arrayListOf()
)
