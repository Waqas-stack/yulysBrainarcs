package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class Pagination(
    @SerializedName("previous_page") var previousPage: String? = null,
    @SerializedName("current_page") var currentPage: Int? = 1,
    @SerializedName("total_pages") var totalPages: Int? = 1,
    @SerializedName("next_page") var nextPage: String? = null

)
