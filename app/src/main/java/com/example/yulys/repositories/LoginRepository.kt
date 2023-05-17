package com.example.yulys.repositories

import com.example.yulys.interfaces.ApiInterface
import com.example.yulys.model.apiParams.SignUpParams
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import javax.inject.Inject
@ActivityRetainedScoped
class LoginRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun loginUser(loginParams: RequestBody) = apiInterface.login(loginParams)
}