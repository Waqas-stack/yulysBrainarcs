package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class PaymentHistory(
    @SerializedName("id") var id: Int? = null,
    @SerializedName("job_title") var jobTitle: String? = null,
    @SerializedName("card_type") var cardType: String? = null,
    @SerializedName("card_number") var cardNumber: String? = null,
    @SerializedName("boost_days") var boostDays: Int? = null,
    @SerializedName("badge_days") var badgeDays: Int? = null,
    @SerializedName("total_amount") var totalAmount: Int? = null,
    @SerializedName("refund_status") var refundStatus: String? = null,
    @SerializedName("refund_description") var refundDes: String? = null,
    @SerializedName("response_description") var responseDes: String? = null,
    @SerializedName("created_at") var timeDate: String? = null,
) : Parcelable
