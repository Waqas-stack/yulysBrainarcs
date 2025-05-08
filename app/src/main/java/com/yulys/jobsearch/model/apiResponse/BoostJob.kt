package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class BoostJob(
    @SerializedName("id") var id: Int? = null,
    @SerializedName("job_id") var jobId: Int? = null,
    @SerializedName("card_id") var cardId: Int? = null,
    @SerializedName("pause_date") var pauseDate: String? = null,
    @SerializedName("start_date") var startDate: String? = null,
    @SerializedName("end_date") var endDate: String? = null,
    @SerializedName("badge_start_date") var badgeStartDate: String? = null,
    @SerializedName("boost_days") var boostDays: Int? = null,
    @SerializedName("badge_days") var badgeDays: Int? = null,
    @SerializedName("status") var status: String? = null,
    @SerializedName("payment_status") var paymentStatus: Boolean? = null,
    @SerializedName("badge_status") var badgeStatus: Boolean? = null,
    @SerializedName("inc_date") var incDate: String? = null,
    @SerializedName("created_at") var createdAt: String? = null
) : Parcelable
