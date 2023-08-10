package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class JobApplicantsRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun jobApplicants(token: String, jobID: Int, page: Int) = apiInterface.jobApplicants(token, jobID, page)
}