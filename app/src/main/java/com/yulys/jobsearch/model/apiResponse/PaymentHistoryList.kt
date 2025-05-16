package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class PaymentHistoryList(
    @SerializedName("message") var message:String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("pages") var pages: Pagination? = Pagination(),
    @SerializedName("data") var data : ArrayList<PaymentHistory> = arrayListOf()
)