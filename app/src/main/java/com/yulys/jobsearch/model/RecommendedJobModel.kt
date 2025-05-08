package com.yulys.jobsearch.model

import com.google.gson.annotations.SerializedName
import com.yulys.jobsearch.model.apiResponse.BoostJob

class RecommendedJobModel {

    var jobId = 0
    var positionTitle: String? = ""
    var companyName: String? = ""
    var city: String? = ""
    var country: String? = ""
    var salary: String? = ""
    var bookMark: Boolean? = false
    @SerializedName("boost_job")
    var boostJob: BoostJob? = null
}