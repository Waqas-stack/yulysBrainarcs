package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Pagination(
    @SerializedName("previous_page") var previousPage: String? = null,
    @SerializedName("current_page") var currentPage: Int? = 1,
    @SerializedName("total_pages") var totalPages: Int? = 1,
    @SerializedName("next_page") var nextPage: String? = null,
    @SerializedName("total_jobs") var totaljobs: String? = null

): Parcelable
