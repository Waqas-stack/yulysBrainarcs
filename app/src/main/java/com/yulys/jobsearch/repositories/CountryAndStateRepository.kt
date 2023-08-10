package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

@ActivityRetainedScoped
class CountryAndStateRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun getCountries(token: String) = apiInterface.getCountries(token)

    suspend fun getStates(token: String, countryCode: String) = apiInterface.getStates(token, countryCode)

    suspend fun getCity(token: String, countryCode: String, stateCode: String) = apiInterface.getCity(token, countryCode, stateCode)
}