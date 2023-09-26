package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.repositories.LoginRepository
import com.yulys.jobsearch.repositories.LogoutRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class LogoutViewModel @Inject constructor(private val logoutRepository: LogoutRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val logoutResponse = MutableLiveData<LoginResponse>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        onError("Exception handled: ${throwable.localizedMessage}")
    }

    fun logoutUser(token: String, deviceID: RequestBody) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = logoutRepository.logoutUser(token, deviceID)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        logoutResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        val gson = Gson()
                        val message = gson.fromJson(response.errorBody()!!.charStream(), LoginResponse::class.java)
                        when(message.status){
                            500 -> onError(message.error.toString())
                            else -> onError(message.message.toString())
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