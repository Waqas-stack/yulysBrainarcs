package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class MessengerChatModel(
    @SerializedName("message") var message: String,
    @SerializedName("status") var status: Int,
    @SerializedName("data") var data: ArrayList<MessengerData>,
    @SerializedName("pages") var pages: Pagination? = Pagination()
)

data class MessengerData(
    @SerializedName("id") var id: Int? = 0,
    @SerializedName("name") var name: String? = null,
    @SerializedName("employer_name") var employer_name: String? = null,
    @SerializedName("employer_id") var employer_id: String? = null,
    @SerializedName("last_message") var last_message: String? = null,
    @SerializedName("count") var count: Int? = 0,
    @SerializedName("user_id") var user_id: Int? = 0,
    @SerializedName("job_id") var job_id: Int? = 0,
    @SerializedName("online") var online: Boolean? = false,
    @SerializedName("created_at") var created_at: String? = null,
    @SerializedName("updated_at") var updated_at: String? = null
)