package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class IndustrySearchRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun industrySearch(auth: String, query: String) = apiInterface.industrySearch(auth, query)
    suspend fun userLikedIndustriesJobs(auth: String, page: Int, industryId: Int?) = apiInterface.userLikedIndustriesJobs(auth, page, industryId)
    suspend fun jobShow(auth: String, id: String) = apiInterface.jobShow(auth, id)

}