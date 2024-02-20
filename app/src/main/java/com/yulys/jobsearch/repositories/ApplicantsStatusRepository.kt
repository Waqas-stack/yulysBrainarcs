package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class ApplicantsStatusRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun applicantStatus(token: String, jobID: Int, requestBody: RequestBody) = apiInterface.applicantsStatus(token, jobID, requestBody)

    suspend fun applicantDetail(token: String, jobID: Int) = apiInterface.applicantDetail(token, jobID)
    suspend fun userApplications(token: String, page: Int) = apiInterface.userApplications(token, page)

    suspend fun userAppliedJob(token: String, id: Int) = apiInterface.userAppliedJob(token, id)
}