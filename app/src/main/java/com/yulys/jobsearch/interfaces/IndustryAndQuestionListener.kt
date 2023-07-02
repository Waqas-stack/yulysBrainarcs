package com.yulys.jobsearch.interfaces

import com.yulys.jobsearch.model.apiResponse.IndustriesFull
import com.yulys.jobsearch.model.apiResponse.Questions

interface IndustryAndQuestionListener {
    fun onStatus(industryList: MutableList<IndustriesFull>, questionList: MutableList<Questions>)
}