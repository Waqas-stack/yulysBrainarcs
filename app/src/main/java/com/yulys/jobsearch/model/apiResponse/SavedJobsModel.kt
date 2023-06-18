package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class SavedJobsModel(
    @SerializedName("message") var message:String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("pagination") var pagination: Pagination? = Pagination(),
    @SerializedName("pages") var pages: Pagination? = Pagination(),
    @SerializedName("data") var data : ArrayList<SavedJobData> = arrayListOf()
)

data class SavedJobData(
    @SerializedName("id") var id:Int? = 0,
    @SerializedName("job_id") var job_id: Int? = 0,
    @SerializedName("user_id") var user_id: Int? = 0,
    @SerializedName("jobs") var jobs : JobData = JobData()
)
