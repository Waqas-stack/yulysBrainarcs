package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class IndustriesFull(
    @SerializedName("id") var id: Int? = 0,
    @SerializedName("title") var title: String ? = null,
    @SerializedName("created_at") var created_at: String ? = null,
    @SerializedName("updated_at") var updated_at: String ? = null,
    @SerializedName("slug") var slug: String ? = null
)