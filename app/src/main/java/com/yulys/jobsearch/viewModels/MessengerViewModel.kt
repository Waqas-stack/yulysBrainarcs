package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.JobApplicantsModel
import com.yulys.jobsearch.model.apiResponse.MessengerChatModel
import com.yulys.jobsearch.model.apiResponse.SavedJobsModel
import com.yulys.jobsearch.repositories.JobApplicantsRepository
import com.yulys.jobsearch.repositories.MessengerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import javax.inject.Inject

@HiltViewModel
class MessengerViewModel @Inject constructor(private val messengerRepository: MessengerRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val messengerResponse = MutableLiveData<MessengerChatModel>()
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
                        when(response.code()){
                            500 -> onError(response.message().toString())
                            else -> {
                                val gson = Gson()
                                val message = gson.fromJson(response.errorBody()!!.charStream(), SavedJobsModel::class.java)
                                onError(message.message.toString())
                            }
                        }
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