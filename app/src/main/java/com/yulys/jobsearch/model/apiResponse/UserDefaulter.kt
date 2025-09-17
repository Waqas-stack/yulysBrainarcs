package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class UserDefaulter(
    @SerializedName("message") var message:String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("is_defaulter") var isDefaulter: Boolean? = null,
    @SerializedName("too_many_spam") var spam: Boolean? = null,
)