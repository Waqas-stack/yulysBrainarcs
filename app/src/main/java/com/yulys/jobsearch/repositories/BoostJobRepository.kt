package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import com.yulys.jobsearch.model.apiResponse.BoostJobList
import com.yulys.jobsearch.model.apiResponse.CardList
import dagger.hilt.android.scopes.ActivityRetainedScoped
import retrofit2.Response
import javax.inject.Inject

class BoostJobRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun boostJob(token: String, dateRange: String, cardId: Int, jobId: Int): Response<BoostJobList> {
        return apiInterface.boostJob(token, dateRange, cardId, jobId)
    }

    suspend fun boostJobStatus(token: String, status: String, boostId: Int): Response<BoostJobList> {
        return apiInterface.boostJobStatus(token, status, boostId)
    }
}
