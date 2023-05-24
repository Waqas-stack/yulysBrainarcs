package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.repositories.ResendOtpRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import javax.inject.Inject

@HiltViewModel
class ResendOtpViewModel @Inject constructor(private val resendOtpRepository: ResendOtpRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val resendOtpResponse = MutableLiveData<LoginResponse>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        onError("Exception handled: ${throwable.localizedMessage}")
    }

    fun resendOtp(token: String) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = resendOtpRepository.resendOtp(token)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        resendOtpResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        if (response.code() == 500){
                            onError(response.message())
                        }else {
                            val gson = Gson()
                            val message = gson.fromJson(
                                response.errorBody()!!.charStream(),
                                LoginResponse::class.java
                            )
                            when (message.status) {
                                500 -> onError(message.error.toString())
                                else -> onError(message.message.toString())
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