package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class IndustryAndQuestion(
    @SerializedName("data") var data: IndustryAndQuestionData,
    @SerializedName("message") var message: String,
    @SerializedName("status") var status: Int
)

data class IndustryAndQuestionData(
    @SerializedName("industry") var industry: ArrayList<IndustriesFull>,
    @SerializedName("question") var question: ArrayList<Questions>
)