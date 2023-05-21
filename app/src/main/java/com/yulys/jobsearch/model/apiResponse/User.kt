package com.yulys.jobsearch.model.apiResponse

import com.google.gson.annotations.SerializedName

class User{
    @SerializedName("address")
    var address: Any? = null

    @SerializedName("bio")
    var bio: Any? = null

    @SerializedName("certification")
    var certification: List<Any>? = null

    @SerializedName("city")
    var city: Any? = null

    @SerializedName("country")
    var country: Any? = null

    @SerializedName("created_at")
    var created_at: String? = null

    @SerializedName("disability")
    var disability: Any? = null

    @SerializedName("education")
    var education: List<Any>? = null

    @SerializedName("email")
    var email: String? = null

    @SerializedName("first_name")
    var first_name: String? = null

    @SerializedName("gender")
    var gender: Any? = null

    @SerializedName("hobby")
    var hobby: List<Any>? = null

    @SerializedName("id")
    var id: Int = 0

    @SerializedName("language")
    var language: List<Any>? = null

    @SerializedName("last_name")
    var last_name: String? = null

    @SerializedName("mobile")
    var mobile: Any? = null

    @SerializedName("mobile_code")
    var mobile_code: Any? = null

    @SerializedName("mobile_code_initial")
    var mobile_code_initial: Any? = null

    @SerializedName("phone")
    var phone: Any? = null

    @SerializedName("profile")
    var profile: List<Any>? = null

    @SerializedName("project")
    var project: List<Any>? = null

    @SerializedName("publication")
    var publication: List<Any>? = null

    @SerializedName("race")
    var race: Any? = null

    @SerializedName("reference")
    var reference: Any? = null

    @SerializedName("role")
    var role: String? = null

    @SerializedName("state")
    var state: Any? = null

    @SerializedName("updated_at")
    var updated_at: String? = null

    @SerializedName("userskill")
    var userskill: List<Any>? = null

    @SerializedName("vateran_status")
    var vateran_status: Any? = null

    @SerializedName("work_experience")
    var work_experience: List<Any>? = null

    @SerializedName("zipcode")
    var zipcode: Any? = null

    @SerializedName("is_verified")
    var is_verified: Boolean? = false
}
