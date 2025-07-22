package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Card(
    @SerializedName("id") var id: Int? = null,
    @SerializedName("user_id") var userId: Int? = null,
    @SerializedName("stripe_payment_method") var stripePaymentMethod: String? = null,
    @SerializedName("last_4") var last4: String? = null,
    @SerializedName("card_type") var cardType: String? = null,
    @SerializedName("paypal_type") var paypalType: String? = null,
    @SerializedName("exp_month") var expMonth: String? = null,
    @SerializedName("exp_year") var expYear: String? = null,
    @SerializedName("stripe_customer") var stripeCustomer: String? = null,
    @SerializedName("paypal_email") var paypalEmail: String? = null,
    @SerializedName("boost_job") var boostJob: Boolean? = false,
    @SerializedName("created_at") var createdAt: String? = null
) : Parcelable
