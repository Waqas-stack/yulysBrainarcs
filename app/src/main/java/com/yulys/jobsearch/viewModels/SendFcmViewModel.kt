package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.repositories.ApplyJobRepository
import com.yulys.jobsearch.repositories.SendFcmRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class SendFcmViewModel @Inject constructor(private val sendFcmRepository: SendFcmRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val sendFcmResponse = MutableLiveData<LoginResponse>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun sendFcmToken(token: String, param: RequestBody) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = sendFcmRepository.sendFcmToken(token, param)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        sendFcmResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        onError(response.message())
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