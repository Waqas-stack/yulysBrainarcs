package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiParams.SignUpParams
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.model.apiResponse.SignUpResponse
import com.yulys.jobsearch.repositories.SignUpRepository
import com.yulys.jobsearch.repositories.UserDetailRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class UserDetailViewModel @Inject constructor(private val userDetailRepository: UserDetailRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val userResponse = MutableLiveData<LoginResponse>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun getUserDetail(token: String) {
        job = viewModelScope.launch {
            loading.value = true
            try {
                val response = userDetailRepository.userDetail(token)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        userResponse.postValue(response.body())
                        loading.value = false
                    } else {
                        onError(response.message())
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