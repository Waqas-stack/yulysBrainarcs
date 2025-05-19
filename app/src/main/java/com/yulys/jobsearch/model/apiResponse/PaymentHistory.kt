package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class PaymentHistory(
    @SerializedName("id") var id: Int? = null,
//    @SerializedName("job_id") var jobId: Int? = null,
//    @SerializedName("card_id") var cardId: Int? = null,
    @SerializedName("job_title") var jobTitle: String? = null,
    @SerializedName("card_type") var cardType: String? = null,
    @SerializedName("card_number") var cardNumber: String? = null,
    @SerializedName("boost_days") var boostDays: Int? = null,
    @SerializedName("badge_days") var badgeDays: Int? = null,
    @SerializedName("total_amount") var totalAmount: Int? = null,
) : Parcelable
