package com.yulys.jobsearch.utils

object Constants {

    const val baseUrl = "https://yulys-apis-mobile-apis-wh1fktf.herokuapp.com/"
    const val apiV1 = "api/v1/"

    val roleList by lazy { listOf("employer", "job seeker") }
    val socialLoginProvider by lazy { listOf("Google", "Facebook") }
}