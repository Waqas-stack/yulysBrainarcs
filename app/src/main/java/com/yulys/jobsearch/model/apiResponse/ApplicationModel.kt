package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class ApplicationModel(
    @SerializedName("message") var message:String? = null,
    @SerializedName("status") var status: Int? = null,
    @SerializedName("data") var data : ArrayList<ApplicationData> = arrayListOf(),
    @SerializedName("pages") var pages: Pagination? = Pagination()
): Parcelable

@Parcelize
data class ApplicationData(
    @SerializedName("id") var id:Int? = 0,
    @SerializedName("status") var status: String? = null,
    @SerializedName("jobs") var jobs : JobData? = JobData()
): Parcelable
