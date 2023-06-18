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
    val savedJobsData = MutableLiveData<MutableList<SavedJobData>>()
    val token = MutableLiveData<String>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        onError("Exception handled: ${throwable.localizedMessage}")
    }

    fun savedJobs(token: String) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = savedJobRepository.savedJobs(token)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        if(response.body()?.status == 200){
                            savedJobsData.value = response.body()!!.data
                        }
//                        savedJobsResponse.postValue(response.body())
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
    fun removeItemFromList(id: Int) {
        val currentList = savedJobsData.value

// Check if the list is not null
        currentList?.let { list ->
            // Remove the desired data from the list
            list.removeAll { savedJobData ->
                // Replace this condition with your own logic to determine which data to remove
                // For example, remove the data with a specific ID
                savedJobData.id == id
            }
            // Update the savedJobsData with the modified list
            savedJobsData.value = list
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