package com.example.yulys.repositories

import com.example.yulys.interfaces.ApiInterface
import com.example.yulys.model.apiParams.SignUpParams
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

@ActivityRetainedScoped
class SignUpRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun signUpUser(signUpParams: SignUpParams) = apiInterface.signUp(signUpParams)
}