package com.yulys.jobsearch.model

data class GeneralNotificationModel(
    var id: Int? = 0,
    var image: String? = "",
    var name: String? = "",
    var desc: String? = "",
    var date: String? = "",
    var isNew: Boolean? = false,
)