package com.yulys.jobsearch.interfaces

import com.yulys.jobsearch.model.CountryCodeModel

interface CountryCodeListener {
    fun onCountrySelect(valueModel: CountryCodeModel?)
}