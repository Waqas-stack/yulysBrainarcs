package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.model.apiResponse.PostJobModel
import com.yulys.jobsearch.model.apiResponse.SearchJobModel
import com.yulys.jobsearch.repositories.PostJobRepository
import com.yulys.jobsearch.repositories.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class PostJobViewModel @Inject constructor(private val postJobRepository: PostJobRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val postJobResponse = MutableLiveData<PostJobModel>()
    val deletePostedJobResponse = MutableLiveData<PostJobModel>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun postJob(token: String, queryParam: RequestBody) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = postJobRepository.postJob(token, queryParam)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        postJobResponse.postValue(response.body())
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

    fun postedJobs(token: String, page: Int, job_type: String) {
//        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = postJobRepository.postedJob(token, page, job_type)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        postJobResponse.postValue(response.body())
//                        loading.value = false
                    } else {
                        onError(response.message())
                    }
                }
            }catch (e: Exception){
                onError("Exception handled: ${e.message}")
            }
        }

    }

    fun updateJob(token: String, queryParam: RequestBody, slug: String) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = postJobRepository.updateJob(token, queryParam, slug)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        postJobResponse.postValue(response.body())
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

    fun deletePostedJobs(token: String, slug: String) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = postJobRepository.deletePostedJob(token, slug)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        deletePostedJobResponse.postValue(response.body())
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