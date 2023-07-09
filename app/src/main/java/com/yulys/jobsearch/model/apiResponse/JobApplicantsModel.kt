package com.yulys.jobsearch.model.apiResponse

data class JobApplicantsModel(
    var message: String,
    var status: Int,
    var data: ArrayList<JobApplicantData>
)

data class JobApplicantData (
    var id: Int = 0,
    var email: String? = null,
    var first_name: String? = null,
    var last_name: String? = null,
    var bio: Any? = null,
    var role: String? = null,
    var address: String? = null,
    var created_at: String? = null,
    var updated_at: String? = null,
    var city: String? = null,
    var country: String? = null,
    var state: String? = null,
    var mobile_code: String? = null,
    var mobile_code_initial: String? = null,
    var zipcode: String? = null,
    var reference: Any? = null,
    var mobile: String? = null,
    var phone: Any? = null,
    var gender: Any? = null,
    var race: String? = null,
    var vateran_status: String? = null,
    var disability: String? = null,
    var is_verified: Boolean = false,
    var provider: Any? = null,
    var uid: Any? = null,
    var education: ArrayList<Any>? = null,
    var work_experience: ArrayList<Any>? = null,
    var certification: ArrayList<Any>? = null,
    var project: ArrayList<Any>? = null,
    var publication: ArrayList<Any>? = null,
    var userskill: ArrayList<Any>? = null,
    var language: ArrayList<Any>? = null,
    var hobby: ArrayList<Any>? = null,
    var profile: ArrayList<Any>? = null,
)
