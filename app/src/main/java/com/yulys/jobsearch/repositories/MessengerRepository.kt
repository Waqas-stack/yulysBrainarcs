package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import javax.inject.Inject

@ActivityRetainedScoped
class MessengerRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun messengerChat(token: String, page: Int) = apiInterface.messengerChat(token, page)
}
