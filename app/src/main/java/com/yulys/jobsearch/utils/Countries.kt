package com.yulys.jobsearch.utils

import com.yulys.jobsearch.model.apiResponse.CountryData

object Countries {

    var countriesList: MutableList<CountryData>? = null
    var statesList: MutableList<CountryData>? = null
    var cityList: MutableList<CountryData>? = null

    init {
        countriesList = mutableListOf()
        statesList = mutableListOf()
        cityList = mutableListOf()
    }
}