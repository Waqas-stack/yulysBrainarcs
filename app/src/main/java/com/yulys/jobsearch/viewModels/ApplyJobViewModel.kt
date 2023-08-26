package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.repositories.ApplyJobRepository
import com.yulys.jobsearch.repositories.ProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class ApplyJobViewModel @Inject constructor(private val applyJobRepository: ApplyJobRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val applyJobResponse = MutableLiveData<LoginResponse>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun applyToJobWithCV(token: String, slug: String, id: RequestBody, file_url: MultipartBody.Part?, updateResume: RequestBody) {
        loading.value = true
        job = viewModelScope.launch {
            try {
               val response = applyJobRepository.applyToJobWithCV(token, slug, id, file_url, updateResume)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        applyJobResponse.postValue(response.body())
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

    fun applyToJobWithYulysResume(token: String, slug: String, id: RequestBody, yulysResume: RequestBody) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = applyJobRepository.applyToJobWithYulysResume(token, slug, id, yulysResume)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        applyJobResponse.postValue(response.body())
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