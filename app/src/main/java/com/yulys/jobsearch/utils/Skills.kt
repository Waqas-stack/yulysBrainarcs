package com.yulys.jobsearch.utils

import com.yulys.jobsearch.model.apiResponse.Skill2


object Skills {
    var skillsList: MutableList<Skill2>? = null
    init {
        skillsList = mutableListOf()
    }
}