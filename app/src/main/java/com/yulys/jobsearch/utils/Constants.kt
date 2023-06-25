package com.yulys.jobsearch.utils

object Constants {

    const val baseUrl = "https://yulys-apis-mobile-apis-wh1fktf.herokuapp.com/"
    const val apiV1 = "api/v1/"

    val roleList by lazy { listOf("employer", "job seeker") }
    val workPlaceTypes by lazy { listOf("On Site", "Remote","Hybrid") }
    val employmentTypes by lazy { listOf("Full Time","Part Time", "Contract", "Temporary", "Internship", "Fresher") }
    val industryTypes by lazy { listOf("IT") }
    val country by lazy { listOf("Pakistan") }
    val states by lazy { listOf("Lahore, Punjab") }
    val socialLoginProvider by lazy { listOf("Google", "Facebook") }
}