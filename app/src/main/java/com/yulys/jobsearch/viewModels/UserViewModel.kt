package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.repositories.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class UserViewModel @Inject constructor(private val userRepository: UserRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val userResponse = MutableLiveData<LoginResponse>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun getUserDetail(token: String) {
        job = viewModelScope.launch {
            loading.value = true
            try {
                val response = userRepository.userDetail(token)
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

    fun deleteUserAccount(token: String, userId: String) {
        job = viewModelScope.launch {
            loading.value = true
            try {
                val response = userRepository.deleteUser(token, userId)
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