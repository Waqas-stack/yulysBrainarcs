package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class ReportJobdata(
    @SerializedName("comments") var comments: String? = null,
    @SerializedName("report_type") var report_type: String? = null,
    @SerializedName("mail") var mail: String? = null,
    @SerializedName("user_id") var user_id: Int = 0,
    @SerializedName("job_id") var job_id: Int = 0
): Parcelable