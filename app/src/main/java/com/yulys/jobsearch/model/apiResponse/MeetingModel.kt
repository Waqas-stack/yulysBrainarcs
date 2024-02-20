package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class MeetingModel(
    @SerializedName("message") var message:String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("pages") var pages: Pagination? = Pagination(),
    @SerializedName("data") var data : ArrayList<MeetingData> = arrayListOf()
): Parcelable

@Parcelize
data class MeetingData(
    @SerializedName("id") var id:Int? = 0,
//    @SerializedName("user") var user: User? = User(),
//    @SerializedName("employer") var employer: User? = User(),
    @SerializedName("employer_name") var employer_name: String? = "",
    @SerializedName("job_name") var job_name: String? = "",
    @SerializedName("jobseeker_name") var jobseeker_name: String? = "",
    @SerializedName("duration") var duration: String? = "",
    @SerializedName("date") var date: String? = "",
    @SerializedName("meet_link") var meet_link: String? = "",
    @SerializedName("start_time") var start_time: String? = "",
    @SerializedName("end_time") var end_time: String? = "",
    @SerializedName("status") var status: String? = "",
    @SerializedName("zone") var zone: String? = "",
    @SerializedName("user_zone") var user_zone: String? = "",
): Parcelable