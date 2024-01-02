package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class SkillsSearch (
    @SerializedName("message")
    @Expose
    var message: String,

    @SerializedName("status")
    @Expose
    var status: Int,

    @SerializedName("data")
    @Expose
    var data: ArrayList<Skill2>
)

data class Skill2(
    @SerializedName("id") var id: String? = null,
    @SerializedName("title") var title: String? = null
)
