package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class Skills (
    @SerializedName("id") var id: Int? = null,
    @SerializedName("title") var title: String? = null
)
