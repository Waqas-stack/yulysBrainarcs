package com.yulys.jobsearch.repositories

import com.yulys.jobsearch.interfaces.ApiInterface
import dagger.hilt.android.scopes.ActivityRetainedScoped
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

@ActivityRetainedScoped
class MessengerRepository @Inject constructor(private val apiInterface: ApiInterface) {

    suspend fun messengerChat(token: String, page: Int) = apiInterface.messengerChat(token, page)

    suspend fun createConversation(token: String, param: RequestBody) = apiInterface.createConversation(token, param)

    suspend fun showConversation(token: String, conversationID: Int, page: Int) = apiInterface.showConversation(token, conversationID, page)

    suspend fun sendMessage(token: String, message: RequestBody, conversationID: RequestBody) = apiInterface.sendMessage(token, message, conversationID)
    suspend fun sendMessageWithPdf(token: String, message: RequestBody, conversationID: RequestBody, pdfUrl: MultipartBody.Part) = apiInterface.sendMessageWithPdf(token, message, conversationID, pdfUrl)

}
