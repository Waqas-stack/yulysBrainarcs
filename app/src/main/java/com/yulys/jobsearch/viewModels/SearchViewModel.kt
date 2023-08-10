package com.yulys.jobsearch.viewModels

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.yulys.jobsearch.model.apiResponse.JobData
import com.yulys.jobsearch.model.apiResponse.LoginResponse
import com.yulys.jobsearch.model.apiResponse.SearchJobModel
import com.yulys.jobsearch.repositories.LoginRepository
import com.yulys.jobsearch.repositories.SearchRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import okhttp3.RequestBody
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(private val searchRepository: SearchRepository) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val searchResponse = MutableLiveData<SearchJobModel>()
    var job: Job? = null
    val loading = MutableLiveData<Boolean>()

    fun search(token: String, queryParam: Map<String, String>) {
        loading.value = true
        job = viewModelScope.launch {
            try {
                val response = searchRepository.search(token, queryParam)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        searchResponse.postValue(response.body())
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