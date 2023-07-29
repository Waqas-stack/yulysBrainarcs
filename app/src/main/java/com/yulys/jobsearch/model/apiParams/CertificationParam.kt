package com.yulys.jobsearch.model.apiParams

import com.google.gson.annotations.SerializedName

data class CertificationParam(
    @SerializedName("id") var id: String? = null,
    @SerializedName("institute") var institute: String? = null,
    @SerializedName("certificate_name") var certificate_name: String? = null,
    @SerializedName("continue") var continueP: String? = null,
    @SerializedName("start_date") var start_date: String? = null,
    @SerializedName("expiry_date") var expiry_date: String? = null,
    @SerializedName("description") var description: String? = null,
    @SerializedName("certificate_url") var certificate_url: String? = null,
    @SerializedName("_destroy") var _destroy: String? = null
)