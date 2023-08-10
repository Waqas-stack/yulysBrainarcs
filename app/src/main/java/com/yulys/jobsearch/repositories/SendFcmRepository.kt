package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject
@ActivityRetainedScoped
class SendFcmRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun sendFcmToken(token: String, param: RequestBody) = apiInterface.sendFcmToken(token, param)
}