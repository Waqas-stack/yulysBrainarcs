package com.yulys.jobsearch.interfaces

import com.yulys.jobsearch.model.RecommendedJobModel

interface JobItemListener {
    fun onUpdate(position: Int, model: RecommendedJobModel)
}