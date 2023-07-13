package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.model.apiResponse.SavedJobData
import com.yulys.jobsearch.model.apiResponse.SavedJobsModel
import com.yulys.jobsearch.repositories.LoginRepository
import com.yulys.jobsearch.repositories.SavedJobRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class SavedJobsViewModel @Inject constructor(private val savedJobRepository: SavedJobRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val savedJobsResponse = MutableLiveData<SavedJobsModel>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        onError("Exception handled: ${throwable.localizedMessage}")
    }

    fun savedJobs(token: String, page: Int) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = savedJobRepository.savedJobs(token, page)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        savedJobsResponse.postValue(response.body())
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