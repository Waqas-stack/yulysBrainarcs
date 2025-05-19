package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class PaymentHistoryRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun getPaymentHistory(token: String, q: String?, page: Int) = apiInterface.getPaymentHistory(token, q, page)
}