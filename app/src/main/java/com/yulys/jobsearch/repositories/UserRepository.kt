package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

@ActivityRetainedScoped
class UserRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun userDetail(token: String) = apiInterface.userDetail(token)
    suspend fun deleteUser(token: String, userId: String) = apiInterface.deleteUserAccount(token, userId)
}