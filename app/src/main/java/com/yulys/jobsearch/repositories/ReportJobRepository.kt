package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class ReportJobRepository @Inject constructor(private val apiInterface: ApiInterface) {
    suspend fun reportJob(token: String, requestBody: RequestBody) = apiInterface.reportJob(token, requestBody)
}