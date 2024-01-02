package com.yulys.jobsearch.viewModels

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.ForgotPasswordResponse
import com.yulys.jobsearch.repositories.ForgotPasswordRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(private val forgotPasswordRepository: ForgotPasswordRepository): ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val forgotPasswordResponse = MutableLiveData<ForgotPasswordResponse>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun forgotpassword(forgotPasswordParam: RequestBody) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = forgotPasswordRepository.forgotpassword(forgotPasswordParam)
                withContext(Dispatchers.Main){
                    if (response.isSuccessful){
                        forgotPasswordResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        val gson = Gson()
                        val message = gson.fromJson(response.errorBody()!!.charStream(), ForgotPasswordResponse::class.java)
                        onError(message.message.toString())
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