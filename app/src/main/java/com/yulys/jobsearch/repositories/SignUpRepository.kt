package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import com.yulys.jobsearch.model.apiParams.SignUpParams
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

@ActivityRetainedScoped
class SignUpRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun signUpUser(signUpParams: SignUpParams) = apiInterface.signUp(signUpParams)
}