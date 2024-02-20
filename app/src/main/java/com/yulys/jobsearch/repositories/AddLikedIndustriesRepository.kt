package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class AddLikedIndustriesRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun addLikedIndustries(auth: String, industries: RequestBody) = apiInterface.addLikedIndustries(auth, industries)

}