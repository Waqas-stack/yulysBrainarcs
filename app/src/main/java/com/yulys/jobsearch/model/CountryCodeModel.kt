package com.yulys.jobsearch.model

import com.google.gson.annotations.SerializedName

data class CountryCodeModel(
    @SerializedName("name") var name: String? = null,
    @SerializedName("flag") var flag: String? = null,
    @SerializedName("code") var code: String? = null,
    @SerializedName("dial_code") var dialCode: String? = null
)
