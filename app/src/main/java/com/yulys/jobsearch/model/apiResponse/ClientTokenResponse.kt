package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class ClientTokenResponse(
    @SerializedName("message") var message:String? = null,
    @SerializedName("token") var clientTok:String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("data") var data : ArrayList<Card> = arrayListOf()
)