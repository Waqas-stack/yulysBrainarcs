package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Card(
    @SerializedName("id") var id: Int? = null,
    @SerializedName("user_id") var user_id: Int? = null,
    @SerializedName("stripe_payment_method") var stripe_payment_method: String? = null,
    @SerializedName("last_4") var last_4: String? = null,
    @SerializedName("card_type") var card_type: String? = null,
    @SerializedName("exp_month") var exp_month: String? = null,
    @SerializedName("exp_year") var exp_year: String? = null,
    @SerializedName("stripe_customer") var stripe_customer: String? = null,
) : Parcelable
