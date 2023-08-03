package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

data class CreateConversationResponse(
    @SerializedName("message") var message: String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("data") var data: CreateConversationData? = CreateConversationData()
)

data class CreateConversationData (

    @SerializedName("id") var id: Int? = null,
    @SerializedName("name") var name: String? = null,
    @SerializedName("employer_name") var employerName: String? = null,
    @SerializedName("employer_id") var employerId: String? = null,
    @SerializedName("user_id") var userId: Int? = null,
    @SerializedName("job_id") var jobId: Int? = null,
    @SerializedName("created_at") var createdAt: String? = null,
    @SerializedName("updated_at") var updatedAt: String? = null

)
