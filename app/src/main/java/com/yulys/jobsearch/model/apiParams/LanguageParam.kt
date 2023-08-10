package com.yulys.jobsearch.model.apiParams

import com.google.gson.annotations.SerializedName

data class LanguageParam (
    @SerializedName("id") var id: String? = null,
    @SerializedName("name") var name: String? = null,
    @SerializedName("_destroy") var _destroy: String? = null
)