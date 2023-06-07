package com.yulys.jobsearch.model

data class MessengerModel(
    var id: Int? = 0,
    var name: String? = "",
    var lastMessage: String? = "",
    var messageCount: Int? = 0,
    var time: String? = ""
)
