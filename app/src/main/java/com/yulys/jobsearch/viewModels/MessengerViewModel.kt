package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.ConversationModel
import com.yulys.jobsearch.model.apiResponse.CreateConversationResponse
import com.yulys.jobsearch.model.apiResponse.JobApplicantsModel
import com.yulys.jobsearch.model.apiResponse.MessageSendModel
import com.yulys.jobsearch.model.apiResponse.MessengerChatModel
import com.yulys.jobsearch.model.apiResponse.SavedJobsModel
import com.yulys.jobsearch.repositories.JobApplicantsRepository
import com.yulys.jobsearch.repositories.MessengerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class MessengerViewModel @Inject constructor(private val messengerRepository: MessengerRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val messengerResponse = MutableLiveData<MessengerChatModel>()
    val createChatResponse = MutableLiveData<CreateConversationResponse>()
    val conversationResponse = MutableLiveData<ConversationModel>()
    val messageSendResponse = MutableLiveData<MessageSendModel>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun getMessengerChat(token: String, page: Int) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = messengerRepository.messengerChat(token, page)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        messengerResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        onError(response.message().toString())
                    }
                }
            }catch (e: Exception){
                onError("Exception handled: ${e.message}")
            }
        }

    }

    fun createConversation(token: String, param: RequestBody) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = messengerRepository.createConversation(token, param)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        createChatResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        onError(response.message().toString())
                    }
                }
            }catch (e: Exception){
                onError("Exception handled: ${e.message}")
            }
        }

    }

    fun showConversation(token: String, conversationId: Int, page: Int) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = messengerRepository.showConversation(token, conversationId, page)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        conversationResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        onError(response.message().toString())
                    }
                }
            }catch (e: Exception){
                onError("Exception handled: ${e.message}")
            }
        }

    }

    fun sendMessage(token: String, message: RequestBody, conversationID: RequestBody, pdfUrl: MultipartBody.Part? = null) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                var response = if (pdfUrl != null){
                    messengerRepository.sendMessageWithPdf(token, message, conversationID, pdfUrl)
                }else {
                    messengerRepository.sendMessage(token, message, conversationID)
                }
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        messageSendResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        onError(response.message().toString())
                    }
                }
            }catch (e: Exception){
                onError("Exception handled: ${e.message}")
            }
        }

    }
    private fun onError(message: String) {
        errorMessage.value = message
        loading.value = false
    }

    override fun onCleared() {
        super.onCleared()
        job?.cancel()
    }

}