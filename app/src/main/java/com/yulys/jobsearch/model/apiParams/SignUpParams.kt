package com.yulys.jobsearch.model.apiParams

import com.google.gson.annotations.SerializedName

class SignUpParams {
    @SerializedName("user")
    var user: User? = null
}

class User {
    @SerializedName("first_name")
    var first_name: String? = null

    @SerializedName("last_name")
    var last_name: String? = null

    @SerializedName("email")
    var email: String? = null

    @SerializedName("role")
    var role: String? = null

    @SerializedName("password")
    var password: String? = null

    @SerializedName("password_confirmation")
    var password_confirmation: String? = null
}