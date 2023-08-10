package com.yulys.jobsearch.model

data class ChatModel(
    var id: Int = 0,
    var from: Int = 0,
    var message: String? = null,
    var messageType: Int = 0
)
