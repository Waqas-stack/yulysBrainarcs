package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.repositories.LoginRepository
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(private val loginRepository: LoginRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val loginResponse = MutableLiveData<LoginResponse>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun loginUser(loginParam: RequestBody) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = loginRepository.loginUser(loginParam)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val list = response.headers()
                        if (list.size > 0){ // getting token
                            val bToken = list["Authorization"].toString()
                            token.value = bToken
                        }
                        loginResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        val gson = Gson()
                        val message = gson.fromJson(response.errorBody()!!.charStream(), LoginResponse::class.java)
                        onError(message.error.toString())
                    }
                }
            }catch (e: Exception){
                onError("Exception handled: ${e.message}")
            }
        }

    }

    fun selectRole(token: String, loginParam: RequestBody) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = loginRepository.selectRole(token, loginParam)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        loginResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        val gson = Gson()
                        val message = gson.fromJson(response.errorBody()!!.charStream(), LoginResponse::class.java)
                        if (message.status == 400){
                            onError(message.message.toString())
                        }else {
                            onError(message.error.toString())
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