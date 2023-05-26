package com.yulys.jobsearch.utils

object Constants {

    const val baseUrl = "https://yulys-apis-mobile-apis-wh1fktf.herokuapp.com/"

    val roleList by lazy { listOf("employer", "job seeker") }
    val socialLoginProvider by lazy { listOf("Google", "Facebook") }
}