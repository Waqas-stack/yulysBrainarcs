package com.yulys.jobsearch.interfaces

import com.yulys.jobsearch.model.apiResponse.CountryData
import com.yulys.jobsearch.model.apiResponse.IndustriesFull
import com.yulys.jobsearch.model.apiResponse.Questions


interface CountryListener {
    fun onStatus(status: String)
    fun onLoading(isLoading: Boolean)
}