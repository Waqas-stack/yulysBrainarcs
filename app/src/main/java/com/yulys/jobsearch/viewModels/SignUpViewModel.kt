package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiParams.SignUpParams
import com.yulys.jobsearch.model.apiResponse.SignUpResponse
import com.yulys.jobsearch.repositories.SignUpRepository
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(private val mainRepository: SignUpRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val signUpResponse = MutableLiveData<SignUpResponse>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun signUpUser(signUpParams: SignUpParams) {
        job = viewModelScope.launch {
            loading.value = true
            try {
                val response = mainRepository.signUpUser(signUpParams)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        val list = response.headers()
                        if (list.size > 0){ // getting token
                            val bToken = list["Authorization"].toString()
                            token.value = bToken
                        }
                        signUpResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        val gson = Gson()
                        val message = gson.fromJson(response.errorBody()!!.charStream(),
                            SignUpResponse::class.java)
                        when(message.status){
                            500 -> onError(message.error.toString())
                            else -> onError(message.message.toString())
                        }
                    }
                }
            }catch (e:Exception){
                onError("${e.message}")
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