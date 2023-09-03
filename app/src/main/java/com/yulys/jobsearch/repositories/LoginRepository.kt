package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import javax.inject.Inject
@ActivityRetainedScoped
class LoginRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun loginUser(loginParams: RequestBody) = apiInterface.login(loginParams)
    suspend fun selectRole(token: String, loginParams: RequestBody) = apiInterface.selectRole(token, loginParams)
}