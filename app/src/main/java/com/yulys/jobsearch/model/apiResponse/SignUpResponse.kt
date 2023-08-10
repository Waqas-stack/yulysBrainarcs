package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

class SignUpResponse{

    @SerializedName("message")
    @Expose
    var message: String? = null

    @SerializedName("data")
    @Expose
    var data: List<User>? = null

    @SerializedName("status")
    @Expose
    var status: Int? = 0

    @SerializedName("error")
    @Expose
    var error: String? = null

}
