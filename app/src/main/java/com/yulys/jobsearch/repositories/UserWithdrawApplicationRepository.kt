package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

@ActivityRetainedScoped
class UserWithdrawApplicationRepository @Inject constructor(private val apiInterface: ApiInterface) {
    suspend fun withdrawApplication(token: String, id: Int) = apiInterface.withdrawApplication(token, id)
}