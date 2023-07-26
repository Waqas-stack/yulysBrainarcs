package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.repositories.LoginRepository
import com.yulys.jobsearch.repositories.UpdateResumeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class UpdateResumeViewModel @Inject constructor(private val updateResumeRepository: UpdateResumeRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val updateResResponse = MutableLiveData<LoginResponse>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun updateResumeEducation(token: String, userID: Int, educationParam: RequestBody) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = updateResumeRepository.updateResumeEducation(token, userID, educationParam)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        updateResResponse.postValue(response.body())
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