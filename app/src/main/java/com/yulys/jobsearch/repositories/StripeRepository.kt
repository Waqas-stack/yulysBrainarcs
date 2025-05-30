package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import com.yulys.jobsearch.model.apiResponse.CardList
import dagger.hilt.android.scopes.ActivityRetainedScoped
import retrofit2.Response
import javax.inject.Inject

class StripeRepository @Inject constructor (private val apiInterface: ApiInterface) {

    suspend fun createCard(token: String, paymentMethodId: String, jobId: Int?,  dateRange: String?) = apiInterface.createCard(token, paymentMethodId, jobId, dateRange )
}

