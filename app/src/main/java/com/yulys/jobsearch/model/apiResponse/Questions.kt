package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Questions (
    @SerializedName("id") var id: Int? = null,
    @SerializedName("slug") var slug: String? = null,
    @SerializedName("title") var title: String? = null,
    @SerializedName("work_technology") var workTechnology: String? = null,
    @SerializedName("work_experience") var workExperience: String? = null,
    @SerializedName("qualification") var qualification: String?= null,
    @SerializedName("user_id") var userId: Int? = null,
    @SerializedName("created_at") var createdAt: String? = null,
    @SerializedName("updated_at") var updatedAt: String? = null

): Parcelable