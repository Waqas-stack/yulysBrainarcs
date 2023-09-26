package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
@Parcelize
data class Answers (
    @SerializedName("id") var id: Int? = null,
    @SerializedName("question") var question: String? = null,
    @SerializedName("user_id") var user_id: Int? = null,
    @SerializedName("job_id") var job_id: Int? = null,
    @SerializedName("body") var body: String? = null

): Parcelable