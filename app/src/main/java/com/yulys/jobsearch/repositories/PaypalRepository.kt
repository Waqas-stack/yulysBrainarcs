package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import javax.inject.Inject

class PaypalRepository @Inject constructor (private val apiInterface: ApiInterface) {

    suspend fun createPaypal(token: String, nonce: String, payerId: String) = apiInterface.createPaypal(token, nonce, payerId)
}

