package com.yulys.jobsearch.interfaces

import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.utils.JobItemClickType

interface JobItemListener {
    fun onItemClick(position: Int, model: JobData, type: JobItemClickType)
}