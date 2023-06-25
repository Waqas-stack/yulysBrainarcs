package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class Industries(
    @SerializedName("industries") var title: String ? = null
)