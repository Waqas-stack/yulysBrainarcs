package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class PostJobRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun postJob(token: String, queryMap: RequestBody) = apiInterface.postJob(token, queryMap)

    suspend fun postedJob(token: String, page: Int, job_type: String) = apiInterface.postedJobs(token, page, job_type)

    suspend fun updateJob(token: String, queryMap: RequestBody, slug: String) = apiInterface.updateJob(token, queryMap, slug)

    suspend fun deletePostedJob(token: String, slug: String) = apiInterface.deletePostedJobs(token, slug)
}