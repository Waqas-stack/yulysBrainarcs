package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class SavedJobRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun savedJobs(token: String, page: Int) = apiInterface.savedJobs(token, page)
}