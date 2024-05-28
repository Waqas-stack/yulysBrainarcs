package com.yulys.jobsearch.model.apiResponse

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    @SerializedName("address") var address: String? = null,
    @SerializedName("bio") var bio: String? = null,
    @SerializedName("certification") var certification: List<Certification>? = mutableListOf(),
    @SerializedName("city") var city: String? = null,
    @SerializedName("country") var country: String? = null,
    @SerializedName("created_at") var created_at: String? = null,
    @SerializedName("disability") var disability: String? = null,
    @SerializedName("education") var education: List<Education>? = mutableListOf(),
    @SerializedName("email") var email: String? = null,
    @SerializedName("first_name") var first_name: String? = null,
    @SerializedName("gender") var gender: String? = null,
    @SerializedName("hobby") var hobby: List<Hobbies>? = mutableListOf(),
    @SerializedName("id") var id: Int = 0,
    @SerializedName("language") var language: List<Languages>? = mutableListOf(),
    @SerializedName("last_name") var last_name: String? = null,
    @SerializedName("mobile") var mobile: String? = null,
    @SerializedName("mobile_code") var mobile_code: String? = null,
    @SerializedName("mobile_code_initial") var mobile_code_initial: String? = null,
    @SerializedName("phone") var phone: String? = null,
    @SerializedName("profile") var profile: List<Profile>? = mutableListOf(),
    @SerializedName("project") var project: List<Projects>? = mutableListOf(),
    @SerializedName("publication") var publication: List<Publications>? = mutableListOf(),
    @SerializedName("race") var race: String? = null,
    @SerializedName("reference") var reference: String? = null,
    @SerializedName("role") var role: String? = null,
    @SerializedName("role_selected") var role_selected: Boolean? = null,
    @SerializedName("state") var state: String? = null,
    @SerializedName("updated_at") var updated_at: String? = null,
    @SerializedName("userskill") var userskill: List<Skills>? = mutableListOf(),
    @SerializedName("vateran_status") var vateran_status: String? = null,
    @SerializedName("work_experience") var work_experience: List<Experience>? = mutableListOf(),
    @SerializedName("answers") var answers: List<Answers>? = mutableListOf(),
    @SerializedName("zipcode") var zipcode: String? = null,
    @SerializedName("is_verified") var is_verified: Boolean? = false,
    @SerializedName("is_verified_profile") var is_verified_profile: Boolean = false,
    @SerializedName("is_completed") var is_completed: Boolean? = false,
    @SerializedName("provider") var provider: String? = null,
    @SerializedName("uid") var uid: String? = null,
    @SerializedName("file_url") var file_url: String? = null,
    @SerializedName("document_url") var document_url: String? = null,
    @SerializedName("matching_skills") var matching_skills: String? = null,
    @SerializedName("yulys_resume") var yulys_resume: String? = null
): Parcelable
