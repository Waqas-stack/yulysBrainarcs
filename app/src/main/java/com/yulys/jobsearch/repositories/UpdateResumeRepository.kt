package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class UpdateResumeRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun updateResumeEducation(token: String, userID: Int, educationParam: RequestBody) = apiInterface.updateResumeEducation(token, userID, educationParam)
}