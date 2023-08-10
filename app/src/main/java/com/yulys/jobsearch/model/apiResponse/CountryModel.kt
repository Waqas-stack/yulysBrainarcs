package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class CountryModel(
    @SerializedName("data") var data: ArrayList<CountryData>,
    @SerializedName("message") var message: String,
    @SerializedName("status") var status: Int
)

data class CountryData(
    @SerializedName("code") var code: String,
    @SerializedName("name") var name: String
)