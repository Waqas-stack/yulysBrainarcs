package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Certification(
    @SerializedName("id") var id: Int? = null,
    @SerializedName("institute") var institute: String? = null,
    @SerializedName("certificate_name") var certificate_name: String? = null,
    @SerializedName("continue") var continueP: Boolean? = false,
    @SerializedName("start_date") var start_date: String? = null,
    @SerializedName("expiry_date") var expiry_date: String? = null,
    @SerializedName("description") var description: String? = null,
    @SerializedName("certificate_url") var certificate_url: String? = null,
    @SerializedName("_destroy") var _destroy: String? = null
): Parcelable