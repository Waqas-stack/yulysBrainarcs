package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import com.yulys.jobsearch.model.apiResponse.RefundPayment
import dagger.hilt.android.scopes.ActivityRetainedScoped
import retrofit2.Response
import javax.inject.Inject

@ActivityRetainedScoped
class PaymentHistoryRepository @Inject constructor(
    private val apiInterface: ApiInterface
) {
    suspend fun getPaymentHistory(token: String, q: String?, page: Int) =
        apiInterface.getPaymentHistory(token, q, page)

    suspend fun refundRequest(
        token: String,
        paymentHistoryId: String,
        refundReason: String
    ): Response<RefundPayment> = apiInterface.refundRequest(token, paymentHistoryId, refundReason)
}
